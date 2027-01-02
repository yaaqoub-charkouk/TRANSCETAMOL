FAMILY_REQUESTS = [
    ('Lina', 'Mansouri', '2018-04-12', 'FATHER', 'APPROVED'),
    ('Adam', 'Mansouri', '2020-09-23', 'FATHER', 'APPROVED'),
    ('Nour', 'Amrani', '2016-01-15', 'GUARDIAN', 'APPROVED'),
    ('Yasmine', 'Mansouri', '2019-07-08', 'FATHER', 'APPROVED'),
    ('Omar', 'Mansouri', '2017-03-21', 'FATHER', 'REJECTED'),
    ('Sara', 'Benali', '2021-05-16', 'GUARDIAN', 'REJECTED'),
    ('Rayan', 'Mansouri', '2018-11-14', 'FATHER', 'PENDING'),
    ('Aya', 'Mansouri', '2020-06-10', 'FATHER', 'PENDING'),
    ('Ilyas', 'Alaoui', '2015-08-22', 'GUARDIAN', 'PENDING'),
    ('Salma', 'Mansouri', '2019-02-05', 'FATHER', 'PENDING'),
    ('Amine', 'Mansouri', '2017-10-19', 'FATHER', 'PENDING'),
    ('Malak', 'Idrissi', '2022-01-17', 'GUARDIAN', 'PENDING'),
    ('Anas', 'Mansouri', '2016-09-13', 'FATHER', 'PENDING'),
    ('Ines', 'Mansouri', '2021-12-04', 'FATHER', 'PENDING'),
]

VERIFICATION_STATUSES = (
    ['SUBMITTED'] * 6 + ['UNDER_REVIEW'] * 3 + ['CHANGES_REQUESTED'] * 2
    + ['APPROVED'] * 2 + ['REJECTED'] * 2
)

VERIFICATION_DOCUMENTS = [
    ('IDENTITY_DOCUMENT', 'IDENTIFICATION'),
    ('MEDICAL_DEGREE', 'OTHER'),
    ('MEDICAL_LICENSE', 'OTHER'),
]

APPLICANTS = [
    ('Hajar', 'Berrada'), ('Youssef', 'Elalami'), ('Sofia', 'Kettani'),
    ('Mehdi', 'Fassi'), ('Imane', 'Chraibi'), ('Reda', 'Bennis'),
    ('Hana', 'Amrani'), ('Nabil', 'Ziani'), ('Rim', 'Tahiri'),
    ('Kamal', 'Saidi'), ('Dina', 'Idrissi'), ('Jalal', 'Mernissi'),
    ('Leila', 'Lahlou'), ('Nassim', 'Belkadi'), ('Amal', 'Tazi'),
]


def seed_family(api, patient, admin, records, save):
    base = '/administration/family'
    mine = base + '/me/requests'
    history = api.get(mine, patient)
    owned = {row['id']: row for row in history}
    for index, (first, last, birth, relation, target) in enumerate(FAMILY_REQUESTS):
        key = f'{first}-{birth}'
        entry = records.setdefault(key, {})
        if entry.get('done'):
            continue
        if 'proof' not in entry:
            entry['proof'] = api.upload(patient, 'FAMILY_PROOF', key, [
                'Family link evidence', f'Child: {first} {last}', f'Birth date: {birth}',
                f'Relationship: {relation}', 'Parent or guardian: Adnane Mansouri'])
            save()
        previous = next((row for row in history if row.get('proofFileId') == entry['proof']), None)
        if 'id' not in entry:
            if previous:
                entry['id'] = previous['id']
            else:
                created = api.post(mine, patient, dict(type='ADD_CHILD', firstName=first,
                    lastName=last, dateOfBirth=birth, relationship=relation, proofFileId=entry['proof']))
                entry['id'] = created['requestId']
                owned[entry['id']] = created
            save()
        row = owned[entry['id']]
        path = base + '/admin/requests/' + entry['id']
        if target == 'APPROVED' and row['status'] in ('PENDING', 'APPROVING'):
            row = api.post(path + '/approve', admin, {'action': 'CREATE'})
        elif target == 'REJECTED' and row['status'] == 'PENDING':
            row = api.post(path + '/reject', admin, {'reason': 'The supporting document is incomplete.'})
        if index < 3 and row['status'] == 'APPROVED':
            child = row['childId']
            removal = next((r for r in history if r['type'] == 'REMOVE_LINK'
                            and r['childId'] == child), None)
            if removal:
                entry['removal'] = removal['id']
            else:
                entry['removal'] = api.post(mine, patient, dict(type='REMOVE_LINK', childId=child,
                    reason='Please review the change in caregiving arrangements.'))['requestId']
        entry['done'] = True
        save()


def seed_application(api, applicant, admin, entry, save, target, username, name):
    root = '/doctor-verifications'
    if 'application' not in entry:
        current = api.get(root + '/me', applicant)
        entry['application'] = current.get('currentApplicationId') or api.post(
            root + '/applications', applicant, dict(
                professionalCategory='GENERAL_PRACTITIONER',
                licenseIssuingAuthority='Synthetic Medical Council',
                licenseIssuingCountry='MA', licenseIssuedOn='2020-06-15',
                licenseExpiresOn='2032-06-15'))
        save()
    path = '/applications/' + entry['application']
    review = root + '/admin' + path
    case = api.get(root + path, applicant)
    status = case['summary']['status']
    documents = {d['documentType']: d for d in case['documents']}
    if status == 'DRAFT':
        files = entry.setdefault('files', {})
        for kind, category in VERIFICATION_DOCUMENTS:
            if kind in documents:
                continue
            if kind not in files:
                files[kind] = api.upload(applicant, category, username + '-' + kind, [
                    kind.replace('_', ' '), name, 'Reference: ' + username,
                    'Synthetic Medical Council', 'Issued: 2020-06-15'])
                save()
            documents[kind] = api.post(root + path + '/documents', applicant, dict(
                fileId=files[kind], documentType=kind, issuingCountry='MA',
                issuingAuthority='Synthetic Medical Council', issuedOn='2020-06-15'))
        api.post(root + path + '/submit', applicant, {'declarationAccepted': True})
        status = 'SUBMITTED'
    if status == 'SUBMITTED' and target != 'SUBMITTED':
        api.post(review + '/start-review', admin)
        status = 'UNDER_REVIEW'
    if status == 'UNDER_REVIEW' and target not in ('SUBMITTED', 'UNDER_REVIEW'):
        if target == 'APPROVED':
            for doc in documents.values():
                if doc['reviewStatus'] != 'ACCEPTED':
                    api.patch(review + '/documents/' + doc['documentId'] + '/review',
                              admin, {'status': 'ACCEPTED'})
            api.post(review + '/approve', admin, {'comment': 'All required test documents reviewed.'})
        elif target == 'REJECTED':
            api.post(review + '/reject', admin, {'reason': 'The submitted licence could not be verified.'})
        else:
            api.post(review + '/request-changes', admin, {'reason': 'Please upload a clearer copy of your degree.'})
    entry['done'] = True
    save()
