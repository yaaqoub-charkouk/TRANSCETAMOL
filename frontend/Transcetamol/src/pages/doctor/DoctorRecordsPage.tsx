import { AlertCircle, FolderHeart, Users } from "lucide-react";
import { useState } from "react";
import Button from "../../components/ui/Button";
import Pending from "../../components/ui/Pending";
import Select from "../../components/ui/Select";
import { useDoctorPatients } from "../../hooks/useDoctorPatients";
import DoctorPatientFolderPage from "./DoctorPatientFolderPage";

export default function DoctorRecordsPage() {
  const patientsQuery = useDoctorPatients({
    status: "ACTIVE",
    page: 0,
    size: 100,
  });
  const [selectedPatientId, setSelectedPatientId] = useState("");

  const activePatients = patientsQuery.data?.content ?? [];
  const effectivePatientId = activePatients.some(
    (patient) => patient.patientId === selectedPatientId,
  )
    ? selectedPatientId
    : "";

  return (
    <section className="space-y-6">
      <div className="border-border flex flex-col gap-4 rounded-3xl border bg-white p-5 shadow-sm sm:flex-row sm:items-end sm:justify-between">
        <div className="flex items-center gap-3">
          <div className="bg-primary/10 text-primary flex h-11 w-11 shrink-0 items-center justify-center rounded-2xl">
            <FolderHeart size={22} aria-hidden="true" />
          </div>
          <div>
            <h1 className="font-heading text-ink text-xl font-bold">
              Medical Records
            </h1>
            <p className="text-ink/60 text-sm">
              Select an active patient to inspect their medical folder.
            </p>
          </div>
        </div>

        {patientsQuery.isSuccess && activePatients.length > 0 && (
          <div className="w-full sm:w-72">
            <Select
              label="Patient"
              isProfileSettingForm
              value={effectivePatientId}
              onChange={(e) => setSelectedPatientId(e.target.value)}
            >
              <option value="">Choose a patient...</option>
              {activePatients.map((patient) => (
                <option key={patient.patientId} value={patient.patientId}>
                  {patient.patientFirstName} {patient.patientLastName}
                  {patient.primaryDoctor ? " (Primary)" : ""}
                </option>
              ))}
            </Select>
          </div>
        )}
      </div>

      {patientsQuery.isPending && (
        <div className="border-border rounded-3xl border bg-white p-6 shadow-sm">
          <Pending rows={3} label="Loading your patients" className="p-0" />
        </div>
      )}

      {patientsQuery.isError && (
        <div className="border-border flex flex-col items-center justify-center gap-3 rounded-3xl border bg-white px-6 py-12 text-center shadow-sm">
          <div className="bg-status-severe-bg text-status-severe-text flex h-11 w-11 items-center justify-center rounded-2xl">
            <AlertCircle size={20} aria-hidden="true" />
          </div>
          <p role="alert" className="font-heading text-ink text-sm font-bold">
            Couldn&apos;t load your patients.
          </p>
          <Button
            size="sm"
            disabled={patientsQuery.isFetching}
            onClick={() => void patientsQuery.refetch()}
          >
            {patientsQuery.isFetching ? "Loading..." : "Retry"}
          </Button>
        </div>
      )}

      {patientsQuery.isSuccess &&
        (activePatients.length === 0 ? (
          <div className="border-border flex flex-col items-center justify-center gap-3 rounded-3xl border bg-white px-6 py-16 text-center shadow-sm">
            <div className="bg-primary/10 text-primary flex h-12 w-12 items-center justify-center rounded-2xl">
              <Users size={22} aria-hidden="true" />
            </div>
            <h2 className="font-heading text-ink text-base font-bold">
              No active patients yet
            </h2>
            <p className="text-ink/60 max-w-sm text-sm">
              Once you have an active care relationship with a patient, you can
              inspect their medical folder here.
            </p>
          </div>
        ) : effectivePatientId ? (
          <DoctorPatientFolderPage
            key={effectivePatientId}
            patientId={effectivePatientId}
            showBackLink={false}
          />
        ) : (
          <div className="border-border flex flex-col items-center justify-center gap-3 rounded-3xl border bg-white px-6 py-16 text-center shadow-sm">
            <div className="bg-primary/10 text-primary flex h-12 w-12 items-center justify-center rounded-2xl">
              <FolderHeart size={22} aria-hidden="true" />
            </div>
            <h2 className="font-heading text-ink text-base font-bold">
              Choose a patient to view records
            </h2>
            <p className="text-ink/60 max-w-sm text-sm">
              Select a patient from the dropdown above to browse their
              consultations, treatments, prescriptions, allergies, vaccinations,
              and reports.
            </p>
          </div>
        ))}
    </section>
  );
}
