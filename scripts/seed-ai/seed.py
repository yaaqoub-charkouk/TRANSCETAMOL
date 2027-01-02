#!/usr/bin/env python3
"""Local synthetic evaluation fixtures. Standard library only; see README.md."""
import argparse
import base64
import datetime as dt
import json
import os
from pathlib import Path
import re
import shlex
import subprocess
import sys
import urllib.error
import urllib.parse
import urllib.request
import uuid
import textwrap
from admin_data import APPLICANTS, VERIFICATION_STATUSES, seed_application, seed_family
from clinical_data import DOCTOR_PRACTICES, PROFILES, build_dataset, report_lines

NAMESPACE = uuid.UUID('28e5b207-07bd-48be-8103-94675c36c962')
ROLES = {
    'doctor': 'DOCTOR',
    'patient': 'PATIENT',
    'admin': 'ADMIN',
}

ACCOUNTS = [
    (label, ROLES[label.split('_')[0]], profile[1])
    for label, profile in PROFILES.items()
]


class SeedError(Exception):
    pass


class HttpError(SeedError):
    def __init__(self, status, path):
        self.status = status
        super().__init__(f'HTTP {status} at {path}; inspect service logs (response bodies omitted to protect credentials).')


def request(url, method='GET', data=None, token=None, content_type='application/json'):
    headers = {'Accept': 'application/json'}
    if token:
        headers['Authorization'] = 'Bearer ' + token
    if token and '/api/doctor-verifications/' in url and '/admin/' not in url:
        identity = claims(token)
        if 'DOCTOR_APPLICANT' not in identity['realm_access']['roles']:
            raise SeedError('Expected an authenticated doctor applicant.')
        headers['X-User-Id'] = identity['sub']
        headers['X-User-Role'] = 'DOCTOR_APPLICANT'
    if data is not None:
        headers['Content-Type'] = content_type
        if not isinstance(data, bytes):
            data = json.dumps(data).encode()
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=45) as response:
            body = response.read()
            return json.loads(body) if body else None
    except urllib.error.HTTPError as error:
        raise HttpError(error.code, urllib.parse.urlsplit(url).path) from None
    except urllib.error.URLError:
        raise SeedError(f'Cannot connect to {urllib.parse.urlsplit(url).netloc}') from None


def claims(token):
    # Decode only for seed identity checks; services perform signature validation.
    part = token.split('.')[1]
    return json.loads(base64.urlsafe_b64decode(part + '=' * (-len(part) % 4)))


def uid(key):
    return str(uuid.uuid5(NAMESPACE, key))


def literal(value):
    if value is None:
        return 'NULL'
    if isinstance(value, bool):
        return 'TRUE' if value else 'FALSE'
    if isinstance(value, int):
        return str(value)
    return "'" + str(value).replace("'", "''") + "'"


def insert(table, **values):
    return (f'INSERT INTO {table} ({", ".join(values)}) VALUES '
            f'({", ".join(map(literal, values.values()))}) ON CONFLICT (id) DO NOTHING;')


def dataset(accounts, folders, report_ids, anchor):
    return build_dataset(accounts, folders, report_ids, anchor, uid, insert)


def fixture_pdf(number):
    """Single-page fictional consultation summary, matching the medical metadata."""
    lines = [line for paragraph in report_lines(number) for line in textwrap.wrap(paragraph, 82)]
    return render_pdf(lines)


def render_pdf(lines):
    def escape(text):
        return text.replace('\\', '\\\\').replace('(', '\\(').replace(')', '\\)')
    stream = ('BT /F1 11 Tf 40 750 Td 16 TL '+
              ' T* '.join('('+escape(line)+') Tj' for line in lines)+' ET').encode('ascii')
    objects = [b'<< /Type /Catalog /Pages 2 0 R >>', b'<< /Type /Pages /Kids [3 0 R] /Count 1 >>',
               b'<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>',
               b'<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>',
               b'<< /Length '+str(len(stream)).encode()+b' >>\nstream\n'+stream+b'\nendstream']
    result = b'%PDF-1.4\n'
    offsets = [0]
    for i, obj in enumerate(objects, 1):
        offsets.append(len(result))
        result += f'{i} 0 obj\n'.encode()+obj+b'\nendobj\n'
    start = len(result)
    result += b'xref\n0 6\n0000000000 65535 f \n'
    result += b''.join(f'{offset:010} 00000 n \n'.encode() for offset in offsets[1:])
    return result + f'trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n{start}\n%%EOF\n'.encode()


def save(path, state):
    temp = path.with_suffix('.tmp')
    temp.write_text(json.dumps(state, indent=2)+'\n')
    temp.chmod(0o600)
    temp.replace(path)


def login(url, client, secret, username, password):
    fields = dict(grant_type='password', client_id=client, username=username, password=password)
    if secret:
        fields['client_secret'] = secret
    return request(url, 'POST', urllib.parse.urlencode(fields).encode(),
                   content_type='application/x-www-form-urlencoded')['access_token']


def load_seed_environment(root):
    """Read only seed settings; never execute the .env file as shell code."""
    keys = {'REGISTRATION_SERVICE_CLIENT_ID', 'REGISTRATION_SERVICE_CLIENT_SECRET',
            'REGISTRATION_SERVICE_PORT', 'USER_SERVICE_PORT', 'MEDICAL_SERVICE_PORT',
            'FILE_SERVICE_PORT', 'KEYCLOAK_SERVICE_PORT', 'GATEWAY_PORT'}
    path = root / '.env'
    if path.exists():
        for number, line in enumerate(path.read_text().splitlines(), 1):
            line = line.strip()
            if line.startswith('export '):
                line = line[7:].lstrip()
            key, sep, value = line.partition('=')
            key = key.strip()
            if not sep or (key not in keys and not key.startswith('SEED_')) or key in os.environ:
                continue
            try:
                parts = shlex.split(value, comments=True, posix=True)
            except ValueError:
                raise SeedError(f'Invalid quoting for {key} in .env line {number}') from None
            if len(parts) > 1:
                raise SeedError(f'Quote the value of {key} in .env line {number}')
            os.environ[key] = parts[0] if parts else ''
    # Explicit SEED_* values always take priority over the application's values.
    if 'SEED_CLIENT_ID' not in os.environ:
        os.environ['SEED_CLIENT_ID'] = os.environ.get('REGISTRATION_SERVICE_CLIENT_ID', '')
        os.environ.setdefault('SEED_CLIENT_SECRET', os.environ.get('REGISTRATION_SERVICE_CLIENT_SECRET', ''))
    os.environ.setdefault('SEED_PASSWORD', 'SyntheticTest2026!')
    for name, port_key, default in [
            ('REGISTRATION', 'REGISTRATION_SERVICE_PORT', '9092'),
            ('USER', 'USER_SERVICE_PORT', '8082'), ('MEDICAL', 'MEDICAL_SERVICE_PORT', '8086'),
            ('FILE', 'FILE_SERVICE_PORT', '8081'), ('TOKEN', 'KEYCLOAK_SERVICE_PORT', '9090')]:
        port = os.environ.get(port_key, default)
        suffix = '/realms/ft_transcetamol/protocol/openid-connect/token' if name == 'TOKEN' else ''
        os.environ.setdefault('SEED_'+name+'_URL', f'http://localhost:{port}{suffix}')


def complete_profile(base, label, plural, user_id, token):
    current_user = base + '/api/user/users/me'
    if request(current_user, token=token)['profileCompleted']:
        return
    _, _, _, birth_date, gender = PROFILES[label]
    fields = dict(dateOfBirth=birth_date, gender=gender)
    if plural == 'doctors':
        fields.update(licenseNumber=f'SEED-{user_id}',
                      consultationMode=DOCTOR_PRACTICES[label]['consultationMode'])
    request(base + f'/api/user/{plural}/me/complete-profile', 'PUT', fields, token)
    if request(current_user, token=token)['profileCompleted'] is not True:
        raise SeedError(f'Profile completion failed for {label}.')


def seed_doctor_practice(base, label, user_id, token):
    practice = DOCTOR_PRACTICES[label]
    specialties = request(base+'/api/user/specialties', token=token)
    specialty = next((item for item in specialties if item['name'] == practice['specialtyName']), None)
    if not specialty:
        raise SeedError(f"Missing specialty: {practice['specialtyName']}")
    fields = {k: v for k, v in practice.items() if k != 'specialtyName'}
    request(base+'/api/user/doctors/me', 'PUT', dict(fields, specialtyId=specialty['id']), token)
    public = request(base+f'/api/user/doctors/{user_id}/public')
    if any(public.get(k) != v for k, v in practice.items()):
        raise SeedError(f'Public profile did not match the fixture for {label}.')


def seed_chat_history(conversation_id, patient_id, doctor_id):
    sql = """
        WITH inserted AS (
            INSERT INTO messages (id, conversation_id, sender_id, sender_type, content, created_at)
            SELECT md5(c.id::text || ':seed-chat:' || n)::uuid, c.id,
                   CASE WHEN n % 2 = 1 THEN :'patient'::uuid ELSE :'doctor'::uuid END,
                   'USER',
                   CASE WHEN n % 2 = 1 THEN 'Appointment question ' ELSE 'Appointment reply ' END
                     || ((n + 1) / 2)::text,
                   now() - least(now() - c.created_at, interval '45 minutes') * ((45 - n) / 45.0)
            FROM conversations c CROSS JOIN generate_series(1, 45) AS series(n)
            WHERE c.id = :'conversation'::uuid
            ON CONFLICT (id) DO NOTHING
            RETURNING created_at
        )
        UPDATE conversations SET updated_at = greatest(updated_at, (SELECT max(created_at) FROM inserted))
        WHERE id = :'conversation'::uuid AND EXISTS (SELECT 1 FROM inserted);
    """
    subprocess.run(
        ['docker', 'compose', 'exec', '-T', 'communication-db', 'sh', '-c',
         'exec psql -X -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB" "$@"',
         'psql', '-v', f'conversation={uuid.UUID(conversation_id)}',
         '-v', f'patient={uuid.UUID(patient_id)}', '-v', f'doctor={uuid.UUID(doctor_id)}'],
        input=sql, text=True, cwd=Path(__file__).resolve().parents[2],
        check=True, stdout=subprocess.DEVNULL)


def seed_chat(gateway, patient_id, patient_token, doctors):
    expected = set()
    for doctor_id, doctor_token, primary in doctors:
        request(gateway + f'/api/user/doctors/me/patients/{patient_id}?primaryDoctor={primary}',
                'POST', token=doctor_token)
        conversation = request(gateway + f'/api/chat/conversations/doctor-patient/{doctor_id}',
                               'POST', token=patient_token)
        conversation_id = conversation['id']
        seed_chat_history(conversation_id, patient_id, doctor_id)
        history = request(gateway + f'/api/chat/conversations/{conversation_id}/messages?page=2&size=20',
                          token=patient_token)
        if history['totalElements'] < 45 or not history['content']:
            raise SeedError('Expected at least 45 messages and a populated third page.')
        expected.add(conversation_id)
    inbox = request(gateway + '/api/chat/conversations/doctor-patient', token=patient_token)
    conversations = inbox if isinstance(inbox, list) else inbox['conversations']
    if len(expected) != 2 or not expected.issubset({item['id'] for item in conversations}):
        raise SeedError('Both doctor conversations must appear in the patient inbox.')
    print('Verified two doctor conversations with at least 45 messages each for patient_1@gmail.com.')


class ReviewApi:
    def __init__(self, gateway):
        self.base = gateway + '/api'

    def get(self, path, token):
        return request(self.base + path, token=token)

    def post(self, path, token, data=None):
        return request(self.base + path, 'POST', data, token)

    def patch(self, path, token, data):
        return request(self.base + path, 'PATCH', data, token)

    def upload(self, token, category, filename, lines):
        boundary = 'SeedBoundary' + uuid.uuid4().hex
        pdf = render_pdf(['FICTIONAL TEST DOCUMENT - NOT VALID', ''] + lines)
        body = (f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="{filename}.pdf"\r\n'
                'Content-Type: application/pdf\r\n\r\n').encode() + pdf + f'\r\n--{boundary}--\r\n'.encode()
        uploaded = request(self.base + '/files/upload?category=' + category, 'POST', body,
                           token, 'multipart/form-data; boundary=' + boundary)
        return str(uuid.UUID(uploaded['id']))


def provision_applicant(bases, username, first, last, entry, checkpoint):
    token_url = bases['TOKEN']
    fields = urllib.parse.urlencode(dict(grant_type='client_credentials',
        client_id=os.environ['REGISTRATION_SERVICE_CLIENT_ID'],
        client_secret=os.environ['REGISTRATION_SERVICE_CLIENT_SECRET'])).encode()
    service = request(token_url, 'POST', fields,
                      content_type='application/x-www-form-urlencoded')['access_token']
    realm = token_url.split('/realms/')[0] + '/admin/realms/ft_transcetamol'
    users = realm + '/users'
    email = username + '@example.test'
    password = os.environ['SEED_PASSWORD']
    if 'id' not in entry:
        role = request(realm + '/roles/DOCTOR_APPLICANT', token=service)
        request(users, 'POST', dict(username=username, email=email, enabled=True,
            firstName=first, lastName=last, credentials=[
                dict(type='password', value=password, temporary=False)]), service)
        matches = request(users + '?exact=true&username=' + username, token=service)
        if len(matches) != 1 or matches[0]['email'] != email:
            raise SeedError('Unexpected Keycloak applicant identity.')
        entry['id'] = str(uuid.UUID(matches[0]['id']))
        checkpoint()
    user_id = entry['id']
    if not entry.get('roleAssigned'):
        role = request(realm + '/roles/DOCTOR_APPLICANT', token=service)
        request(users + '/' + user_id + '/role-mappings/realm', 'POST', [role], service)
        entry['roleAssigned'] = True
        checkpoint()
    token = login(token_url, os.environ['SEED_CLIENT_ID'], os.getenv('SEED_CLIENT_SECRET'), username, password)
    identity = claims(token)
    if identity['sub'] != user_id or 'DOCTOR_APPLICANT' not in identity['realm_access']['roles']:
        raise SeedError('Applicant identity or role mismatch.')
    if not entry.get('profile'):
        request(bases['USER'] + '/internal/users', 'POST', dict(userId=user_id, role='DOCTOR',
            firstName=first, lastName=last, email=email), service)
        entry['profile'] = True
        checkpoint()
    if not request(bases['USER'] + '/api/user/users/me', token=token)['profileCompleted']:
        request(bases['USER'] + '/api/user/doctors/me/complete-profile', 'PUT',
                dict(dateOfBirth='1987-05-21', gender='FEMALE' if APPLICANTS.index((first,last)) % 2 == 0 else 'MALE',
                     licenseNumber='SEED-' + user_id, consultationMode='BOTH'), token)
    return token


def seed_reviews(gateway, bases, state, path, tokens):
    def checkpoint():
        save(path, state)

    api = ReviewApi(gateway)
    admin = tokens['admin_main']
    seed_family(api, tokens['patient_rich'], admin, state.setdefault('familyRequests', {}), checkpoint)
    print('Family requests ready.')
    applicants = state.setdefault('applicants', {})
    for i, ((first, last), target) in enumerate(zip(APPLICANTS, VERIFICATION_STATUSES), 1):
        username = f'applicant_{i}'
        entry = applicants.setdefault(username, {})
        if entry.get('done'):
            continue
        applicant = provision_applicant(bases, username, first, last, entry, checkpoint)
        seed_application(api, applicant, admin, entry, checkpoint, target, username, first + ' ' + last)
        print(f'Ready: {username} ({target})')
    for endpoint in ('/administration/family/admin/summary', '/doctor-verifications/admin/dashboard'):
        summary = api.get(endpoint, admin)
        print({k: v for k, v in summary.items() if k.endswith('Count')})


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--apply', action='store_true', help='Create local accounts and insert fixtures')
    modes = parser.add_mutually_exclusive_group()
    modes.add_argument('--admin-data-only', action='store_true', help='Seed admin reviews for existing accounts')
    modes.add_argument('--chat-only', action='store_true', help='Seed conversations for existing test accounts only')
    parser.add_argument('--anchor-date', type=dt.date.fromisoformat, default=dt.date(2026,11,4))
    parser.add_argument('--prefix', default='seed_ai_v2')
    parser.add_argument('--state-dir', type=Path, default=Path(__file__).resolve().parent / '.state')
    args = parser.parse_args()
    if not re.fullmatch(r'[a-z][a-z0-9_]{0,15}', args.prefix):
        raise SeedError('Prefix must be 1-16 lowercase letters/digits/underscores, starting with a letter.')
    if not args.apply:
        if args.chat_only:
            print('Preview: open patient_1 conversations with doctor_1 and doctor_2 and seed 45 messages each. Use --apply to run.')
            return
        print('Admin data: 14 child requests, 3 removals and 15 doctor applications.')
        if args.admin_data_only:
            return
        print(f'Preview: 1 admin, 3 patients, {len(DOCTOR_PRACTICES)} doctors; rich + small + empty folders; 18 consultations,')
        print('Complete all patient and doctor profiles.')
        print('12 prescriptions, 7 allergies, 9 treatments, 11 vaccinations, 8 uploaded report PDFs.')
        print('No requests or database changes. Read README.md, configure environment, then use --apply.')
        return
    root = Path(__file__).resolve().parents[2]
    load_seed_environment(root)
    password = os.environ.get('SEED_PASSWORD', '')
    client = os.environ.get('SEED_CLIENT_ID', '')
    if not 8 <= len(password) <= 64 or not client:
        raise SeedError('Set SEED_PASSWORD (8-64 characters) and SEED_CLIENT_ID; see README.md.')
    bases = {name: os.environ.get('SEED_'+name+'_URL', default).rstrip('/') for name, default in [
        ('REGISTRATION','http://localhost:9092'), ('USER','http://localhost:8082'),
        ('MEDICAL','http://localhost:8086'), ('FILE','http://localhost:8081'),
        ('TOKEN','http://localhost:9090/realms/ft_transcetamol/protocol/openid-connect/token')]}
    for url in bases.values():
        parsed = urllib.parse.urlsplit(url)
        if parsed.scheme not in ('http','https') or parsed.hostname not in ('localhost','127.0.0.1','::1') or parsed.username:
            raise SeedError('This fixture script only accepts local service URLs.')
    gateway = 'http://localhost:' + str(int(os.environ.get('GATEWAY_PORT', '8080')))
    chat_labels = ('patient_rich', 'doctor_main', 'doctor_other')
    if args.chat_only:
        tokens = {label: login(bases['TOKEN'], client, os.environ.get('SEED_CLIENT_SECRET'),
                               PROFILES[label][0], password) for label in chat_labels}
        seed_chat(gateway, claims(tokens['patient_rich'])['sub'], tokens['patient_rich'],
                  [(claims(tokens[label])['sub'], tokens[label], primary)
                   for label, primary in [('doctor_main', 'true'), ('doctor_other', 'false')]])
        return
    # Verify the local database container before creating any accounts.
    db_cmd = ['docker','compose','exec','-T','medical-db','sh','-c',
              'psql -X -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"']
    subprocess.run(db_cmd, input='SELECT 1;\n', text=True, cwd=root, check=True, stdout=subprocess.DEVNULL)
    args.state_dir.mkdir(parents=True, exist_ok=True, mode=0o700)
    state_path = args.state_dir / (args.prefix+'.json')
    state = json.loads(state_path.read_text()) if state_path.exists() else {
        'accounts': {}, 'folders': {}, 'reports': {}, 'anchor': str(args.anchor_date), 'urls': bases}
    if state['anchor'] != str(args.anchor_date) or state['urls'] != bases:
        raise SeedError('State belongs to different URLs/dates. Keep the same configuration or use a new prefix.')
    tokens = {}
    for label, role, first in ACCOUNTS:
        if args.admin_data_only and label not in ('admin_main', 'patient_rich'):
            continue
        username = PROFILES[label][0]
        known = state['accounts'].get(label)
        if not known and args.admin_data_only:
            raise SeedError('Run the full seed first with this state directory.')
        if not known:
            registration_token = None
            if role == 'ADMIN':
                fields = urllib.parse.urlencode({
                    'grant_type': 'client_credentials',
                    'client_id': os.environ['REGISTRATION_SERVICE_CLIENT_ID'],
                    'client_secret': os.environ['REGISTRATION_SERVICE_CLIENT_SECRET'],
                }).encode()
                registration_token = request(
                    bases['TOKEN'], 'POST', fields,
                    content_type='application/x-www-form-urlencoded',
                )['access_token']
            response = request(bases['REGISTRATION']+'/api/registration/register', 'POST', dict(
                username=username, email=username+('@gmail.com' if role == 'PATIENT' else '@example.test'), password=password,
                firstName=first, lastName=PROFILES[label][2], role=role, termsAccepted=True),
                token=registration_token)
            known = {'id': str(uuid.UUID(response['userId'])), 'username': username, 'role': role}
            state['accounts'][label] = known
            save(state_path, state)  # Keep the ID even if login fails afterwards.
        token = login(bases['TOKEN'], client, os.environ.get('SEED_CLIENT_SECRET'), username, password)
        identity = claims(token)
        if identity['sub'] != known['id'] or role not in identity.get('realm_access',{}).get('roles',[]):
            raise SeedError(f'Unexpected identity/role for {username}; stopping.')
        tokens[label] = token
        if role == 'ADMIN':
            request(gateway + '/api/administration/family/admin/summary', token=token)
            print(f'Ready: {username} ({role})')
            continue
        if args.admin_data_only:
            continue
        # A successful login alone does not prove registration created a service profile.
        plural = 'patients' if role == 'PATIENT' else 'doctors'
        request(bases['USER']+f'/api/user/{plural}/me', token=token)
        complete_profile(bases['USER'], label, plural, known['id'], token)
        if role == 'DOCTOR':
            seed_doctor_practice(bases['USER'], label, known['id'], token)
        if role == 'PATIENT':
            folder = request(bases['MEDICAL']+'/internal/medical-folders/'+known['id'], 'POST', token=token)
            state['folders'][label] = str(uuid.UUID(folder['medicalFolderId']))
        save(state_path, state)
        print(f'Ready: {username} ({role})')
    if args.admin_data_only:
        seed_reviews(gateway, bases, state, state_path, tokens)
        return
    doctor = state['accounts']['doctor_main']['id']
    for label in ('patient_rich','patient_small','patient_empty'):
        patient = state['accounts'][label]['id']
        request(bases['USER']+f'/api/user/doctors/me/patients/{patient}?primaryDoctor=true',
                'POST', token=tokens['doctor_main'])
        if request(bases['USER']+f'/internal/doctors/{doctor}/patients/{patient}/active',
                   token=tokens['doctor_main']) is not True:
            raise SeedError('Doctor relationship is not active; refusing to insert history.')
    seed_chat(gateway, state['accounts']['patient_rich']['id'], tokens['patient_rich'],
              [(state['accounts'][label]['id'], tokens[label], primary)
               for label, primary in [('doctor_main', 'true'), ('doctor_other', 'false')]])
    # Upload actual files so medical_report.file_id never points at invented objects.
    reports = state['reports'].setdefault('patient_rich', [])
    for file_id in reports:
        request(bases['FILE']+f'/api/files/{file_id}/metadata', token=tokens['patient_rich'])
    while len(reports) < 8:
        n = len(reports)+1
        boundary = 'SeedBoundary'+uuid.uuid4().hex
        body = (f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="clinical-report-{n}.pdf"\r\n'
                'Content-Type: application/pdf\r\n\r\n').encode()+fixture_pdf(n)+f'\r\n--{boundary}--\r\n'.encode()
        uploaded = request(bases['FILE']+'/api/files/upload?category=MEDICAL_RECORD', 'POST', body,
                           tokens['patient_rich'], 'multipart/form-data; boundary='+boundary)
        reports.append(str(uuid.UUID(uploaded['id'])))
        save(state_path, state)
    sql = dataset(state['accounts'], state['folders'], state['reports'], args.anchor_date)
    (args.state_dir / (args.prefix+'.sql')).write_text(sql)
    subprocess.run(db_cmd, input=sql, text=True, cwd=root, check=True, stdout=subprocess.DEVNULL)
    state['medicalSeedComplete'] = True
    save(state_path, state)
    seed_reviews(gateway, bases, state, state_path, tokens)
    print('Medical data committed. Re-running preserves existing rows.')
    for label, account in state['accounts'].items():
        print(f'{label}: {account["username"]} | userId={account["id"]}')
    print(f'State and generated SQL: {args.state_dir}. Passwords/tokens are never written.')


if __name__ == '__main__':
    try:
        main()
    except (SeedError, subprocess.CalledProcessError, KeyError, ValueError) as error:
        print(f'Seed stopped: {error}', file=sys.stderr)
        sys.exit(1)
