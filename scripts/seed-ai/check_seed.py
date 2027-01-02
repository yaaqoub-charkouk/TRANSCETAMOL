"""Offline fixture integrity checks. No network, Docker, or application writes."""
import datetime as dt
import sqlite3
import seed

assert ('admin_main', 'ADMIN', 'Yassine') in seed.ACCOUNTS
assert sum(role == 'ADMIN' for _, role, _ in seed.ACCOUNTS) == 1

accounts = {label: {'id': seed.uid(label)} for label, _, _ in seed.ACCOUNTS}
folders = {label: seed.uid(label+'/folder') for label in accounts if label.startswith('patient')}
reports = {'patient_rich': [seed.uid('file/'+str(i)) for i in range(8)]}
sql = seed.dataset(accounts, folders, reports, dt.date(2026,11,4))
assert sql == seed.dataset(accounts, folders, reports, dt.date(2026,11,4))
# Column contracts mirror the JPA entities; FK assertions catch broken fixture links.
schema = {
 'consultation': 'medical_folder_id doctor_id status mode chief_complaint started_at closed_at created_at updated_at',
 'clinical_assessment': 'consultation_id subjective_notes objective_findings assessment_summary created_at updated_at',
 'diagnosis': 'consultation_id label description status severity is_primary created_at',
 'doctor_notes': 'consultation_id content created_at updated_at',
 'prescription': 'consultation_id doctor_id status general_instructions valid_until created_at updated_at',
 'prescription_item': 'prescription_id type label details dosage dosage_unit frequency duration route quantity instructions priority created_at',
 'allergy': 'medical_folder_id source_consultation_id recorded_by_doctor_id allergen allergy_type reaction severity clinical_status verification_status notes discovered_at created_at updated_at',
 'treatment': 'medical_folder_id originating_consultation_id title description status current_instructions start_date end_date created_at updated_at',
 'vaccination': 'medical_folder_id source_consultation_id vaccine_name dose_number administration_date next_due_date status notes created_at updated_at',
 'medical_report': 'medical_folder_id consultation_id file_id original_file_name content_type document_type title description uploaded_by_user_id created_at updated_at',
}
refs = {'medical_folder_id':'medical_folder','consultation_id':'consultation',
        'source_consultation_id':'consultation','originating_consultation_id':'consultation',
        'prescription_id':'prescription','file_id':'files'}
db = sqlite3.connect(':memory:')
db.execute('PRAGMA foreign_keys=ON')
for table, ids in [('medical_folder',folders.values()),('files',reports['patient_rich'])]:
    db.execute(f'CREATE TABLE {table} (id TEXT PRIMARY KEY)')
    db.executemany(f'INSERT INTO {table} VALUES (?)', [(x,) for x in ids])
for table, columns in schema.items():
    defs = ['id TEXT PRIMARY KEY']
    for col in columns.split():
        defs.append(col+' TEXT'+(f' REFERENCES {refs[col]}(id)' if col in refs else ''))
    if table in ('clinical_assessment','doctor_notes','prescription'):
        defs.append('UNIQUE(consultation_id)')
    db.execute(f'CREATE TABLE {table} ({", ".join(defs)})')
db.commit()
portable = '\n'.join(line for line in sql.splitlines() if not line.startswith(('SET LOCAL','SELECT pg_advisory')))
expected = dict(consultation=18,clinical_assessment=17,diagnosis=17,doctor_notes=17,
                prescription=12,prescription_item=12,allergy=7,treatment=9,vaccination=11,medical_report=8)
for _ in range(2):
    db.executescript(portable)
    for table, count in expected.items():
        assert db.execute(f'SELECT count(*) FROM {table}').fetchone()[0] == count, table
assert db.execute("SELECT count(*) FROM consultation WHERE status='OPEN'").fetchone()[0] == 2
visit = db.execute("""
    SELECT id, chief_complaint, closed_at
    FROM consultation
    WHERE medical_folder_id = ? AND status = 'OPEN'
""", (folders['patient_rich'],)).fetchone()

assert visit is not None
assert visit[1:] == (None, None)

for table in (
    'clinical_assessment',
    'diagnosis',
    'doctor_notes',
    'prescription',
):
    assert db.execute(
        f'SELECT COUNT(*) FROM {table} WHERE consultation_id = ?',
        (visit[0],)
    ).fetchone()[0] == 0
assert db.execute('SELECT count(*) FROM allergy WHERE medical_folder_id=?',
                  (folders['patient_empty'],)).fetchone()[0] == 0
assert db.execute("SELECT allergen FROM allergy WHERE medical_folder_id=? AND clinical_status='ACTIVE' ORDER BY allergen",
                  (folders['patient_rich'],)).fetchall() == [(x,) for x in ['Amoxicillin','Grass pollen','House dust mite','Nickel','Peanuts']]
assert db.execute('PRAGMA foreign_key_check').fetchall() == []
try:
    db.executescript("BEGIN; DELETE FROM allergy; INSERT INTO missing_table VALUES (1); COMMIT;")
except sqlite3.OperationalError:
    db.rollback()
assert db.execute('SELECT count(*) FROM allergy').fetchone()[0] == 7
pdf = seed.fixture_pdf(1)
start = int(pdf.split(b'startxref\n')[1].splitlines()[0])
assert pdf[start:].startswith(b'xref')
assert b'Food allergy review' in pdf
assert seed.literal("O'Brien") == "'O''Brien'"
print('PASS: FK integrity, record counts, repeat-run stability, active/empty cases, rollback and PDF structure.')

assert 'Synthetic' not in sql and 'test data' not in sql
assert db.execute("SELECT count(*) FROM prescription_item WHERE label='Cetirizine' AND dosage='10' AND dosage_unit='mg'").fetchone()[0] == 2
assert db.execute("SELECT count(*) FROM vaccination WHERE status='SCHEDULED' AND administration_date IS NOT NULL").fetchone()[0] == 0
print('PASS: clinical labels, medication fields and vaccine dates.')

# RegistrationForm allows letters/underscores only in first and last names.
import re
for profile in seed.PROFILES.values():
    username, first, last = profile[:3]
    assert re.fullmatch(r'[A-Za-z0-9_]{3,30}', username), username
    assert re.fullmatch(r'[a-zA-Z_]{1,100}', first), first
    assert re.fullmatch(r'[a-zA-Z_]{1,100}', last), last
print('PASS: all fixture names satisfy RegistrationForm validation.')

from collections import Counter
from admin_data import FAMILY_REQUESTS, VERIFICATION_STATUSES, VERIFICATION_DOCUMENTS

assert Counter(row[4] for row in FAMILY_REQUESTS) == {
    'PENDING': 8, 'APPROVED': 4, 'REJECTED': 2,
}
assert Counter(VERIFICATION_STATUSES) == {
    'SUBMITTED': 6, 'UNDER_REVIEW': 3, 'CHANGES_REQUESTED': 2,
    'APPROVED': 2, 'REJECTED': 2,
}
assert len({row[:3] for row in FAMILY_REQUESTS}) == len(FAMILY_REQUESTS)
assert dict(VERIFICATION_DOCUMENTS) == {
    'IDENTITY_DOCUMENT': 'IDENTIFICATION', 'MEDICAL_DEGREE': 'OTHER',
    'MEDICAL_LICENSE': 'OTHER',
}
print('PASS: admin review counts, distinct children and required document types.')
