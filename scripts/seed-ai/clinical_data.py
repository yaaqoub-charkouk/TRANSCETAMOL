"""Fictional adult cases informed by sources in README; never real patient records."""
import datetime as dt

PROFILES = {
    'admin_main': ('admin_1', 'Yassine', 'Alaoui', None, None),
    'doctor_main': ('doctor_1', 'Yaaqoub', 'CHARKOUK', '1988-03-12', 'MALE'),
    'doctor_other': ('doctor_2', 'Yassine', 'Benali', '1986-07-21', 'MALE'),
    'patient_rich': ('patient_1', 'Adnane', 'Mansouri', '1994-04-18', 'MALE'),
    'patient_small': ('patient_2', 'Tahalla', 'Idrissi', '1998-09-07', 'FEMALE'),
    'patient_empty': ('patient_3', 'Adnino', 'Alaoui', '2001-02-23', 'MALE'),
}
DOCTOR_PRACTICES = {
    'doctor_main': {
        'specialtyName': 'General Medicine',
        'yearsExperience': 12,
        'biography': 'I see adults for routine checkups and follow-up visits. My practice focuses on allergy symptoms, preventive care and recovery from everyday injuries.',
        'officeAddress': 'Atlas Demo Clinic, 24 Avenue Hassan II, Rabat',
        'consultationMode': 'BOTH',
    },
    'doctor_other': {
        'specialtyName': 'Cardiology',
        'yearsExperience': 8,
        'biography': 'I work with adults on blood pressure follow-up and heart health. During office visits we review symptoms, discuss test results and plan the next visit together.',
        'officeAddress': 'Palm Demo Clinic, 18 Boulevard Zerktouni, Casablanca',
        'consultationMode': 'INPERSON',
    },
}

# Keep usernames stable so existing seed state can be reused.
DIRECTORY_DOCTORS = [
    ('doctor_3', 'Sara', 'Amrani', 'FEMALE', 'Cardiology', 15, 'ONLINE', 'Rabat'),
    ('doctor_4', 'Omar', 'Bennani', 'MALE', 'Dermatology', 5, 'INPERSON', 'Casablanca'),
    ('doctor_5', 'Lina', 'Idrissi', 'FEMALE', 'Neurology', 10, 'BOTH', 'Rabat'),
    ('doctor_6', 'Adam', 'Tazi', 'MALE', 'Pediatrics', 2, 'ONLINE', 'Fes'),
    ('doctor_7', 'Salma', 'Fassi', 'FEMALE', 'Cardiology', 3, 'BOTH', 'Agadir'),
    ('doctor_8', 'Karim', 'Alami', 'MALE', 'General Medicine', 4, 'INPERSON', 'Oujda'),
    ('doctor_9', 'Sara', 'Mansouri', 'FEMALE', 'Dermatology', 9, 'ONLINE', 'Tanger'),
    ('doctor_10', 'Amine', 'Chraibi', 'MALE', 'Orthopedics', 14, 'INPERSON', 'Fes'),
    ('doctor_11', 'Nora', 'Saidi', 'FEMALE', 'Pediatrics', 16, 'BOTH', 'Rabat'),
    ('doctor_12', 'Sami', 'Tahiri', 'MALE', 'Neurology', 6, 'ONLINE', 'Agadir'),
    ('doctor_13', 'Leila', 'Rami', 'FEMALE', 'General Medicine', 1, 'BOTH', 'Tanger'),
    ('doctor_14', 'Rayan', 'Naciri', 'MALE', 'Cardiology', 18, 'INPERSON', 'Casablanca'),
]
for username, first, last, gender, specialty, years, mode, city in DIRECTORY_DOCTORS:
    PROFILES[username] = (username, first, last, f'{1998 - years}-04-12', gender)
    DOCTOR_PRACTICES[username] = {
        'specialtyName': specialty,
        'yearsExperience': years,
        'biography': f'I practice {specialty.lower()} in {city}.',
        'officeAddress': f'Atlas Demo Clinic, 24 Avenue Hassan II, {city}',
        'consultationMode': mode,
    }

# complaint, diagnosis, subjective history, examination, assessment/plan
VISITS = [
 ('Sneezing and nasal itching', 'Allergic rhinitis', 'Recurrent sneezing and clear rhinorrhoea during dust exposure. No wheeze or breathlessness.', 'Pale nasal mucosa; clear discharge. Chest clear.', 'Dust-associated rhinitis. Discuss trigger reduction and review response.'),
 ('Food allergy history review', 'Peanut allergy', 'Reports previous hives after peanut ingestion. No accidental exposure since avoiding peanuts.', 'Well at review; no rash or respiratory symptoms.', 'Review avoidance, food labels and specialist allergy action plan.'),
 ('Rhinitis follow-up', 'Allergic rhinitis', 'Nasal itching improved after reducing bedroom dust. Occasional sneezing remains.', 'No respiratory distress. Mild nasal congestion.', 'Continue environmental measures; review if symptoms disturb sleep.'),
 ('Itchy skin under watch strap', 'Allergic contact dermatitis', 'Itchy wrist rash after wearing a metal watch. No spreading rash.', 'Localized eczematous patch under watch strap; no infection.', 'Avoid nickel-containing watch strap. Skin care discussed.'),
 ('Wrist dermatitis review', 'Allergic contact dermatitis', 'Wrist rash has cleared after changing the watch strap.', 'Skin intact without erythema.', 'Dermatitis settled. Nickel sensitivity remains relevant despite symptom resolution.'),
 ('Seasonal sneezing and watery eyes', 'Allergic rhinitis', 'Sneezing and itchy watery eyes during pollen exposure; sleep mildly affected.', 'Clear nasal discharge; chest clear. No fever.', 'Seasonal flare. Cetirizine trial and symptom review; no known renal disease reported.'),
 ('Response to rhinitis treatment', 'Allergic rhinitis', 'Less sneezing with cetirizine. No drowsiness reported.', 'Nasal congestion improved; chest clear.', 'Continue trigger avoidance. Discuss nasal saline for residual symptoms.'),
 ('Peanut allergy follow-up', 'Peanut allergy', 'No recent reaction. Requests clarification about restaurant food.', 'No acute allergic symptoms.', 'Reinforce label checking and communicating allergy when eating out.'),
 ('Right ankle pain after twisting injury', 'Right ankle sprain', 'Twisted ankle during football two days ago. Able to bear weight; no numbness.', 'Mild lateral swelling. No bony tenderness; distal circulation and sensation intact.', 'Mild ankle sprain. Relative rest and gradual movement as pain allows; review if worse.'),
 ('Ankle recovery review', 'Right ankle sprain', 'Pain and swelling improving. Walking without a limp; not yet running.', 'Swelling reduced; mild discomfort with inversion.', 'Begin graded rehabilitation; physiotherapy for return to sport.'),
 ('Return-to-sport assessment', 'Right ankle sprain', 'Comfortable walking and climbing stairs. Mild stiffness after exercise.', 'No swelling; improving balance and range of motion.', 'Continue strength and balance work; gradual return to activity.'),
 ('Dust-related nasal congestion', 'Allergic rhinitis', 'Congestion after cleaning. No fever, facial pain or wheeze.', 'Mild nasal mucosal swelling; chest clear.', 'Review dust control and symptom diary; reassess persistent symptoms.'),
 ('Allergy label reconciliation', 'Drug allergy history review', 'Amoxicillin-associated hives reported in childhood; no subsequent exposure.', 'No current rash or respiratory symptoms.', 'Keep amoxicillin label as suspected pending specialist assessment; no home rechallenge.'),
 ('Allergy and medication review', 'Allergic rhinitis', 'Intermittent sneezing; no recent food reaction. Ankle symptoms have resolved.', 'Chest clear; normal gait; no ankle swelling.', 'Allergy list reviewed. Maintain avoidance and symptom monitoring.'),
 ('Allergic rhinitis follow-up', 'Allergic rhinitis', 'Three days of sneezing after dust exposure. No fever, wheeze or breathlessness.', 'Temperature 36.7 C; pulse 74/min; oxygen saturation 99% on room air. Chest clear.', 'Rhinitis flare without respiratory compromise. Short symptom-control course and follow-up if persistent.'),
]
SMALL_VISITS = [
 ('Right ankle pain after misstep', 'Right ankle sprain', 'Twisted right ankle yesterday. Able to walk; no numbness.', 'Mild lateral swelling, no bony tenderness; neurovascular examination normal.', 'Relative rest followed by movement as tolerated. Review for worsening pain or inability to bear weight.'),
 ('Ankle sprain follow-up', 'Right ankle sprain', 'Swelling resolved; minimal discomfort on stairs.', 'Normal gait, no swelling, near-full range of movement.', 'Continue graded exercises and return to usual activity as tolerated.'),
]
ALLERGIES = [
 ('Peanuts','FOOD','Urticaria after ingestion','MODERATE','ACTIVE','CONFIRMED','Previous specialist assessment recorded peanut allergy. No recent exposure.'),
 ('Latex','OTHER','Previously reported glove-related itching','MILD','RESOLVED','SUSPECTED','Historical label removed after specialist review found no evidence of latex allergy; irritation attributed to glove powder.'),
 ('Grass pollen','ENVIRONMENTAL','Sneezing and itchy watery eyes','MILD','ACTIVE','CONFIRMED','Seasonal symptoms consistent with prior allergy assessment.'),
 ('Amoxicillin','MEDICATION','Reported childhood urticaria','MODERATE','ACTIVE','SUSPECTED','History only; no confirmatory testing documented. Await specialist assessment.'),
 ('Nickel','OTHER','Contact dermatitis under metal watch strap','MILD','ACTIVE','CONFIRMED','Patch-test history supports nickel sensitivity. Avoidance controls symptoms; allergy remains active.'),
 ('House dust mite','ENVIRONMENTAL','Sneezing and nasal congestion','MILD','ACTIVE','CONFIRMED','Perennial symptoms triggered by household dust; previous allergy assessment documented.'),
]
# visit index, title, status, instructions
TREATMENTS = [
 (0,'House dust mite exposure reduction','ACTIVE','Wash bedding regularly and reduce dust accumulation in the bedroom.'),
 (3,'Wrist dermatitis skin care','COMPLETED','Skin has healed after avoiding the triggering watch strap.'),
 (5,'Seasonal allergy symptom diary','COMPLETED','Seasonal symptoms reviewed at follow-up.'),
 (6,'Nasal saline trial','PAUSED','Paused by patient preference; discuss at next symptom review.'),
 (7,'Peanut avoidance and allergy action plan','ACTIVE','Check food labels and follow the specialist allergy action plan.'),
 (8,'Early ankle sprain recovery','COMPLETED','Initial swelling settled; progress to graded activity.'),
 (9,'Ankle rehabilitation','COMPLETED','Strength and balance improved; usual walking resumed.'),
 (12,'Drug allergy specialist assessment','ACTIVE','Review the historical amoxicillin reaction; maintain current label until assessed.'),
]
REPORT_VISITS = [1,3,5,7,8,9,12,14]
REPORT_TITLES = ['Food allergy review','Contact dermatitis review','Seasonal rhinitis assessment',
                 'Allergy action plan review','Ankle injury assessment','Ankle rehabilitation review',
                 'Drug allergy reconciliation','Rhinitis follow-up summary']


def report_lines(number):
    visit = VISITS[REPORT_VISITS[number-1]]
    return [REPORT_TITLES[number-1], 'Patient: Adnane Mansouri',
            'Clinician: Dr Yaaqoub ElAmrani', 'History: '+visit[2],
            'Examination: '+visit[3], 'Assessment: '+visit[1], 'Plan: '+visit[4]]


def build_dataset(accounts, folders, report_ids, anchor, uid, insert):
    rows = ['BEGIN;', "SET LOCAL lock_timeout = '10s';", "SET LOCAL statement_timeout = '60s';",
            'SELECT pg_advisory_xact_lock(73119402);']
    doctor = accounts['doctor_main']['id']
    for patient, visits in [('patient_rich', VISITS), ('patient_small', SMALL_VISITS)]:
        owner, folder = accounts[patient]['id'], folders[patient]
        def key(kind, index):
            return uid(f'{owner}/{kind}/{index}')
        def day(i):
            return anchor - dt.timedelta(days=(len(visits)-1-i)*30+1)
        def stamp(i):
            return f'{day(i)} 09:00:00'
        for i, (complaint, diagnosis, subjective, objective, plan) in enumerate(visits):
            closed = (
                None
                if patient == 'patient_small' and i == len(visits) - 1
                else f'{day(i)} 09:30:00'
            )
            rows.append(insert('consultation', id=key('consultation',i), medical_folder_id=folder,
                doctor_id=doctor, status='OPEN' if closed is None else 'CLOSED', mode='IN_PERSON',
                chief_complaint=complaint, started_at=stamp(i), closed_at=closed, created_at=stamp(i), updated_at=stamp(i)))
            rows.append(insert('clinical_assessment', id=key('assessment',i), consultation_id=key('consultation',i),
                subjective_notes=subjective, objective_findings=objective, assessment_summary=plan,
                created_at=stamp(i), updated_at=stamp(i)))
            rows.append(insert('diagnosis', id=key('diagnosis',i), consultation_id=key('consultation',i),
                label=diagnosis, description=plan, status='SUSPECTED' if 'history' in diagnosis else 'CONFIRMED',
                severity='MILD', is_primary=True, created_at=stamp(i)))
            rows.append(insert('doctor_notes', id=key('note',i), consultation_id=key('consultation',i),
                content=plan, created_at=stamp(i), updated_at=stamp(i)))
            if i >= len(visits)-min(len(visits),10):
                medication = patient == 'patient_rich' and i in (5,14)
                item_type = 'MEDICATION' if medication else ('PHYSIOTHERAPY' if 'ankle' in diagnosis.lower() else 'LIFESTYLE')
                label = 'Cetirizine' if medication else ('Graded ankle rehabilitation' if item_type == 'PHYSIOTHERAPY' else 'Allergy management plan')
                rows.append(insert('prescription', id=key('prescription',i), consultation_id=key('consultation',i),
                    doctor_id=doctor, status='FINAL', general_instructions='Review response and seek reassessment if symptoms persist or worsen.',
                    valid_until=str(day(i)+dt.timedelta(days=14)), created_at=stamp(i), updated_at=stamp(i)))
                rows.append(insert('prescription_item', id=key('item',i), prescription_id=key('prescription',i),
                    type=item_type, label=label, details='Antihistamine for rhinitis symptoms.' if medication else plan,
                    dosage='10' if medication else None, dosage_unit='mg' if medication else None,
                    frequency='Once daily' if medication else None, duration='14 days' if medication else None,
                    route='Oral' if medication else None, quantity=14 if medication else None,
                    instructions='May cause drowsiness; do not drive if affected.' if medication else plan,
                    priority=1, created_at=stamp(i)))
        if patient == 'patient_rich':
            previous_id = key('consultation', len(visits) - 1)
            consultation_id = key('consultation', 'workspace')

            rows.append(f"""
                UPDATE consultation
                SET status = 'CLOSED',
                    closed_at = CURRENT_TIMESTAMP,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = '{previous_id}'
                  AND medical_folder_id = '{folder}'
                  AND doctor_id = '{doctor}'
                  AND status = 'OPEN';
            """)

            rows.append(f"""
                INSERT INTO consultation (
                    id, medical_folder_id, doctor_id, status, mode,
                    chief_complaint, started_at, closed_at,
                    created_at, updated_at
                )
                SELECT
                    '{consultation_id}', '{folder}', '{doctor}',
                    'OPEN', 'IN_PERSON', NULL, CURRENT_TIMESTAMP,
                    NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
                WHERE NOT EXISTS (
                    SELECT 1 FROM consultation
                    WHERE medical_folder_id = '{folder}'
                      AND status = 'OPEN'
                )
                ON CONFLICT (id) DO NOTHING;
            """)
        allergies = ALLERGIES if patient == 'patient_rich' else [
            ('Strawberries','FOOD','Reported itchy mouth after ingestion','MILD','ACTIVE','SUSPECTED',
             'Patient-reported reaction; no specialist confirmation documented.')]
        for i,(name,kind,reaction,severity,status,verification,notes) in enumerate(allergies):
            # Record date is not the date of the historical reaction.
            vi = [1,12,5,12,3,14][i] if patient == 'patient_rich' else 0
            rows.append(insert('allergy', id=key('allergy',i), medical_folder_id=folder,
                source_consultation_id=key('consultation',vi), recorded_by_doctor_id=doctor,
                allergen=name, allergy_type=kind, reaction=reaction, severity=severity,
                clinical_status=status, verification_status=verification, notes=notes,
                discovered_at=None, created_at=stamp(vi), updated_at=stamp(vi)))
        treatments = TREATMENTS if patient == 'patient_rich' else [(0,'Ankle rehabilitation','ACTIVE','Progress walking and balance exercises as tolerated.')]
        for i,(vi,title,status,instructions) in enumerate(treatments):
            end = day(vi)+dt.timedelta(days=21) if status in ('COMPLETED','CANCELLED') else None
            rows.append(insert('treatment', id=key('treatment',i), medical_folder_id=folder,
                originating_consultation_id=key('consultation',vi), title=title, description=visits[vi][1],
                status=status, current_instructions=instructions, start_date=str(day(vi)),
                end_date=str(end) if end else None, created_at=stamp(vi),
                updated_at=f'{end} 09:00:00' if end else stamp(vi)))
        # Adult catch-up HepB 0/1/6 months; historical MMR and Td entries; annual flu.
        vaccines = [
            ('Hepatitis B (Engerix-B)',1,730), ('Hepatitis B (Engerix-B)',2,700),
            ('Hepatitis B (Engerix-B)',3,547), ('MMR',1,600), ('MMR',2,565),
            ('Tetanus-diphtheria booster',1,900), ('Influenza',1,760),
            ('Influenza',1,395), ('Influenza',1,30), ('Influenza',1,None)] if patient == 'patient_rich' else [('Influenza',1,20)]
        for i,(name,dose,ago) in enumerate(vaccines):
            administered = anchor-dt.timedelta(days=ago) if ago is not None else None
            recorded = max(administered,day(0)) if administered else day(len(visits)-1)
            rows.append(insert('vaccination', id=key('vaccination',i), medical_folder_id=folder,
                source_consultation_id=None, vaccine_name=name, dose_number=dose,
                administration_date=str(administered) if administered else None,
                next_due_date=str(anchor+dt.timedelta(days=335)) if administered is None else None,
                status='GIVEN' if administered else 'SCHEDULED',
                notes='Prior vaccination record reviewed.' if administered else 'Next annual influenza vaccination planned.',
                created_at=f'{recorded} 12:00:00', updated_at=f'{recorded} 12:00:00'))
        for i,file_id in enumerate(report_ids.get(patient, [])):
            vi = REPORT_VISITS[i]
            rows.append(insert('medical_report', id=key('report',i), medical_folder_id=folder,
                consultation_id=key('consultation',vi), file_id=file_id,
                original_file_name=f'clinical-report-{i+1}.pdf', content_type='application/pdf',
                document_type='CLINICAL_NOTE', title=REPORT_TITLES[i], description=VISITS[vi][4],
                uploaded_by_user_id=owner, created_at=stamp(vi), updated_at=stamp(vi)))
    rows.append('COMMIT;')
    return '\n'.join(rows)+'\n'
