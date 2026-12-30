import { Plus, Stethoscope } from "lucide-react";
import { useState } from "react";
import {
  useCreateDiagnosis,
  useDeleteDiagnosis,
  useUpdateDiagnosis,
} from "../../../../hooks/useConsultationWorkspace";
import type { CreateDiagnosisPayload } from "../../../../types/consultation";
import type { DiagnosisResponse } from "../../../../types/medical";
import DashboardCard from "../../../cards/DashboardCard";
import Button from "../../../ui/Button";
import Dialog from "../../../ui/Dialog";
import DiagnosisForm from "./DiagnosisForm";
import DiagnosisItemCard from "./DiagnosisItemCard";

export interface DiagnosesSectionProps {
  consultationId: string;
  diagnoses: DiagnosisResponse[];
  onDirtyChange?: (isDirty: boolean) => void;
}

export default function DiagnosesSection({
  consultationId,
  diagnoses,
  onDirtyChange,
}: DiagnosesSectionProps) {
  const [formOpen, setFormOpen] = useState(false);
  const [editingDiagnosis, setEditingDiagnosis] =
    useState<DiagnosisResponse | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<DiagnosisResponse | null>(
    null,
  );

  const createDiagnosis = useCreateDiagnosis(consultationId);
  const updateDiagnosis = useUpdateDiagnosis(consultationId);
  const deleteDiagnosis = useDeleteDiagnosis(consultationId);

  const isSaving = createDiagnosis.isPending || updateDiagnosis.isPending;
  const activeError =
    createDiagnosis.error?.message ?? updateDiagnosis.error?.message ?? null;
  const otherPrimaryExists = diagnoses.some(
    (item) => item.primary && item.id !== editingDiagnosis?.id,
  );

  const closeForm = () => {
    if (isSaving) return;
    setFormOpen(false);
    setEditingDiagnosis(null);
    createDiagnosis.reset();
    updateDiagnosis.reset();
  };

  const handleSubmitPayload = (payload: CreateDiagnosisPayload) => {
    if (editingDiagnosis) {
      updateDiagnosis.mutate(
        { diagnosisId: editingDiagnosis.id, payload },
        { onSuccess: closeForm },
      );
      return;
    }
    createDiagnosis.mutate(payload, { onSuccess: closeForm });
  };

  const handleConfirmDelete = () => {
    if (!deleteTarget) return;
    deleteDiagnosis.mutate(deleteTarget.id, {
      onSuccess: () => {
        if (editingDiagnosis?.id === deleteTarget.id) {
          closeForm();
        }
        setDeleteTarget(null);
        deleteDiagnosis.reset();
      },
    });
  };

  return (
    <DashboardCard className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-2.5">
          <span className="bg-secondary text-primary inline-flex h-8 w-8 shrink-0 items-center justify-center rounded-xl">
            <Stethoscope size={16} aria-hidden="true" />
          </span>
          <div>
            <h2 className="font-heading text-ink text-base font-bold">
              Diagnoses
            </h2>
            <p className="text-ink/55 text-xs">
              Record working, confirmed, or ruled-out diagnoses for this visit.
            </p>
          </div>
        </div>

        {!formOpen && (
          <Button
            type="button"
            variant="secondary"
            size="sm"
            onClick={() => {
              createDiagnosis.reset();
              updateDiagnosis.reset();
              setEditingDiagnosis(null);
              setFormOpen(true);
            }}
            className="gap-1.5"
          >
            <Plus size={15} aria-hidden="true" />
            Add diagnosis
          </Button>
        )}
      </div>

      {diagnoses.length > 0 ? (
        <ul className="space-y-3">
          {diagnoses.map((diagnosis) => (
            <DiagnosisItemCard
              key={diagnosis.id}
              diagnosis={diagnosis}
              onEdit={(item) => {
                createDiagnosis.reset();
                updateDiagnosis.reset();
                setEditingDiagnosis(item);
                setFormOpen(true);
              }}
              onDelete={(item) => {
                deleteDiagnosis.reset();
                setDeleteTarget(item);
              }}
            />
          ))}
        </ul>
      ) : (
        !formOpen && (
          <p className="text-ink/55 text-sm">
            No diagnoses recorded for this consultation yet.
          </p>
        )
      )}

      {formOpen && (
        <DiagnosisForm
          key={editingDiagnosis?.id ?? "new"}
          initialDiagnosis={editingDiagnosis}
          otherPrimaryExists={otherPrimaryExists}
          isSaving={isSaving}
          errorMessage={activeError}
          onCancel={closeForm}
          onSubmitPayload={handleSubmitPayload}
          onDirtyChange={onDirtyChange}
        />
      )}

      <Dialog
        open={!!deleteTarget}
        onClose={() => {
          if (deleteDiagnosis.isPending) return;
          setDeleteTarget(null);
          deleteDiagnosis.reset();
        }}
        title="Delete diagnosis"
        description={
          deleteTarget
            ? `Remove "${deleteTarget.label}" from this consultation?`
            : undefined
        }
        preventClose={deleteDiagnosis.isPending}
        size="md"
      >
        <div className="space-y-4">
          {deleteDiagnosis.isError && (
            <p role="alert" className="text-sm font-medium text-red-600">
              {deleteDiagnosis.error.message || "Couldn't delete diagnosis."}
            </p>
          )}

          <div className="flex justify-end gap-3">
            <Button
              type="button"
              variant="outline"
              size="sm"
              disabled={deleteDiagnosis.isPending}
              onClick={() => {
                setDeleteTarget(null);
                deleteDiagnosis.reset();
              }}
            >
              Cancel
            </Button>
            <Button
              type="button"
              variant="danger"
              size="sm"
              disabled={deleteDiagnosis.isPending}
              onClick={handleConfirmDelete}
            >
              {deleteDiagnosis.isPending ? "Deleting..." : "Delete"}
            </Button>
          </div>
        </div>
      </Dialog>
    </DashboardCard>
  );
}
