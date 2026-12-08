# Created data

Fictional medical histories. Default password for every account: `SyntheticTest2026!` (overridden by `SEED_PASSWORD`).

| Username | Email | Name |
|---|---|---|
| patient_1 | patient_1@gmail.com | Adnane Mansouri |
| patient_2 | patient_2@gmail.com | Tahalla Idrissi |
| patient_3 | patient_3@gmail.com | Adnino Alaoui |
| doctor_1 | doctor_1@example.test | Yaaqoub CHARKOUK |
| doctor_2 | doctor_2@example.test | Yassine Benali |

The directory also includes `doctor_3` through `doctor_14`, each using
`<username>@example.test`. With only these 14 seeded doctors, Load more shows
6, then 12, then 14 cards. Search for `Sara` to see two matches. Adding
Cardiology, Video and 15+ years narrows those matches to Sara Amrani.

| Patient | Consultations | Prescriptions/items | Allergies | Treatments | Vaccinations | Reports/PDFs |
|---|---:|---:|---:|---:|---:|---:|
| patient_1 | 15 | 10/10 | 6 | 8 | 10 | 8/8 |
| patient_2 | 2 | 2/2 | 1 | 1 | 1 | 0 |
| patient_3 | 0 | 0 | 0 | 0 | 0 | 0 |

- **patient_1:** rhinitis, peanut allergy, contact dermatitis and ankle-sprain history. Active allergies: peanuts, grass pollen, nickel, house dust mite (confirmed), amoxicillin (suspected); latex resolved. Prescriptions include cetirizine, rehabilitation and lifestyle plans. Treatments: 3 active, 4 completed, 1 paused. Vaccines: hepatitis B ×3, MMR ×2, Td ×1, influenza ×4 (one scheduled).
- **patient_2:** ankle sprain, suspected strawberry allergy, active rehabilitation and one influenza vaccination.
- **patient_3:** empty medical folder.

## Relationships

- Each account has its corresponding User Service profile; each patient has one medical folder.
- `doctor_1` is the active primary doctor for all three patients and authors all consultations/prescriptions and records all allergies. `doctor_2` has no assignments.
- Each consultation belongs to a folder and has one assessment, diagnosis and doctor note. Each prescription belongs to a consultation and contains one item.
- Allergies and treatments link to their patient's folder and originating consultation. Vaccinations link only to the folder.
- Each report links to patient_1's folder, a consultation and an uploaded PDF owned by patient_1.
- Latest consultation for each populated patient is OPEN; older consultations are CLOSED. Default latest date: **2026-11-03**.
