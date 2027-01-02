import { CheckCircle2, Eye, FileText, Lock, Plus, Trash2 } from "lucide-react";
import { useCallback, useRef, useState } from "react";
import {
  useCreatePrescription,
  useCreatePrescriptionItem,
  useDeletePrescription,
  useDeletePrescriptionItem,
  useFinalizePrescription,
  useUpdatePrescriptionItem,
} from "../../../../../hooks/useConsultationWorkspace";
import type { CreatePrescriptionItemPayload } from "../../../../../types/consultation";
import type {
  PrescriptionDetailsResponse,
  PrescriptionItemResponse,
} from "../../../../../types/medical";
import {
  formatDashboardDate,
  formatLabel,
} from "../../../../../utils/formatDisplay";
import DashboardCard from "../../../../cards/DashboardCard";
import Button from "../../../../ui/Button";
import Dialog from "../../../../ui/Dialog";
import type { SectionSaveHandle } from "../SectionSaveIndicator";
import PrescriptionDraftMeta from "./PrescriptionDraftMeta";
import PrescriptionItemForm from "./PrescriptionItemForm";
import PrescriptionItemRow from "./PrescriptionItemRow";
import PrescriptionPreviewDialog from "./PrescriptionPreviewDialog";

type ConfirmMode = "discard" | "finalize" | "deleteItem" | null;

export interface PrescriptionSectionProps {
  consultationId: string;
  patientName: string;
  doctorName: string;
  prescription: PrescriptionDetailsResponse | null;
  onRegisterSave: (handle: SectionSaveHandle) => void;
}

export default function PrescriptionSection({
  consultationId,
  patientName,
  doctorName,
  prescription,
  onRegisterSave,
}: PrescriptionSectionProps) {
  const [itemFormOpen, setItemFormOpen] = useState(false);
  const [editingItem, setEditingItem] =
    useState<PrescriptionItemResponse | null>(null);
  const [deleteItemTarget, setDeleteItemTarget] =
    useState<PrescriptionItemResponse | null>(null);
  const [confirmMode, setConfirmMode] = useState<ConfirmMode>(null);
  const [showPreview, setShowPreview] = useState(false);
  const [finalizeFlushError, setFinalizeFlushError] = useState<string | null>(
    null,
  );
  const flushDraftMetaRef = useRef<() => Promise<boolean>>(async () => true);

  const createPrescription = useCreatePrescription(consultationId);
  const deletePrescription = useDeletePrescription(consultationId);
  const finalizePrescription = useFinalizePrescription(consultationId);
  const createItem = useCreatePrescriptionItem(consultationId);
  const updateItem = useUpdatePrescriptionItem(consultationId);
  const deleteItem = useDeletePrescriptionItem(consultationId);

  const handleRegisterDraftSave = useCallback(
    (handle: SectionSaveHandle) => {
      flushDraftMetaRef.current = handle.flush;
      onRegisterSave(handle);
    },
    [onRegisterSave],
  );

  const isItemSaving = createItem.isPending || updateItem.isPending;
  const itemError =
    createItem.error?.message ?? updateItem.error?.message ?? null;
  const isDraft = prescription?.status === "DRAFT";
  const isConfirmPending =
    deleteItem.isPending ||
    deletePrescription.isPending ||
    finalizePrescription.isPending;

  const closeItemForm = () => {
    if (isItemSaving) return;
    setItemFormOpen(false);
    setEditingItem(null);
    createItem.reset();
    updateItem.reset();
  };

  const closeConfirmDialog = () => {
    if (isConfirmPending) return;
    setConfirmMode(null);
    setDeleteItemTarget(null);
    setFinalizeFlushError(null);
    deleteItem.reset();
    deletePrescription.reset();
    finalizePrescription.reset();
  };

  const handleItemSubmit = (payload: CreatePrescriptionItemPayload) => {
    if (editingItem) {
      updateItem.mutate(
        { itemId: editingItem.id, payload },
        { onSuccess: closeItemForm },
      );
      return;
    }
    createItem.mutate(payload, { onSuccess: closeItemForm });
  };

  const handleConfirmAction = async () => {
    if (confirmMode === "deleteItem" && deleteItemTarget) {
      deleteItem.mutate(deleteItemTarget.id, {
        onSuccess: () => {
          if (editingItem?.id === deleteItemTarget.id) closeItemForm();
          closeConfirmDialog();
        },
      });
      return;
    }

    if (confirmMode === "discard") {
      deletePrescription.mutate(undefined, {
        onSuccess: () => {
          setItemFormOpen(false);
          setEditingItem(null);
          closeConfirmDialog();
        },
      });
      return;
    }

    if (confirmMode === "finalize") {
      setFinalizeFlushError(null);
      const saved = await flushDraftMetaRef.current();
      if (!saved) {
        setFinalizeFlushError(
          "Couldn't save prescription instructions before finalizing. Please retry.",
        );
        return;
      }
      finalizePrescription.mutate(undefined, {
        onSuccess: () => {
          setItemFormOpen(false);
          setEditingItem(null);
          closeConfirmDialog();
        },
      });
    }
  };

  const confirmConfig = {
    deleteItem: {
      title: "Remove prescription item",
      description: deleteItemTarget
        ? `Remove "${deleteItemTarget.label}" from this draft prescription?`
        : undefined,
      confirmLabel: deleteItem.isPending ? "Removing..." : "Remove",
      cancelLabel: "Cancel",
      variant: "danger" as const,
      error: deleteItem.error?.message ?? null,
    },
    discard: {
      title: "Discard draft prescription",
      description:
        "This permanently deletes the draft prescription and all its items.",
      confirmLabel: deletePrescription.isPending
        ? "Discarding..."
        : "Discard draft",
      cancelLabel: "Keep draft",
      variant: "danger" as const,
      error: deletePrescription.error?.message ?? null,
    },
    finalize: {
      title: "Finalize prescription",
      description:
        "Once finalized, this prescription can no longer be edited or discarded.",
      confirmLabel: finalizePrescription.isPending
        ? "Finalizing..."
        : "Finalize",
      cancelLabel: "Cancel",
      variant: "primary" as const,
      error: finalizeFlushError ?? finalizePrescription.error?.message ?? null,
    },
  };

  const activeConfirm = confirmMode ? confirmConfig[confirmMode] : null;

  return (
    <DashboardCard className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-2.5">
          <span className="bg-secondary text-primary inline-flex h-8 w-8 shrink-0 items-center justify-center rounded-xl">
            <FileText size={16} aria-hidden="true" />
          </span>
          <div>
            <div className="flex flex-wrap items-center gap-2">
              <h2 className="font-heading text-ink text-base font-bold">
                Prescription
              </h2>
              {prescription && (
                <span
                  className={
                    isDraft
                      ? "bg-status-pending-bg text-status-pending-text rounded-full px-2.5 py-0.5 text-xs font-semibold"
                      : "bg-status-active-bg text-status-active-text inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 text-xs font-semibold"
                  }
                >
                  {!isDraft && <Lock size={11} aria-hidden="true" />}
                  {formatLabel(prescription.status)}
                </span>
              )}
            </div>
            <p className="text-ink/55 text-xs">
              {!prescription
                ? "Optional: create a prescription if medications or orders are needed."
                : isDraft
                  ? "Draft prescriptions must be finalized or discarded before ending the consultation."
                  : "Finalized prescriptions are immutable."}
            </p>
          </div>
        </div>

        {!prescription ? (
          <Button
            type="button"
            variant="secondary"
            size="sm"
            disabled={createPrescription.isPending}
            onClick={() => createPrescription.mutate({})}
            className="gap-1.5"
          >
            <Plus size={15} aria-hidden="true" />
            {createPrescription.isPending
              ? "Creating..."
              : "Create prescription"}
          </Button>
        ) : (
          <div className="flex flex-wrap items-center gap-2">
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() => setShowPreview(true)}
              className="gap-1.5"
            >
              <Eye size={14} aria-hidden="true" />
              Preview
            </Button>

            {isDraft && (
              <>
                <Button
                  type="button"
                  variant="dangerOutline"
                  size="sm"
                  onClick={() => {
                    deletePrescription.reset();
                    setConfirmMode("discard");
                  }}
                  className="gap-1.5"
                >
                  <Trash2 size={14} aria-hidden="true" />
                  Discard draft
                </Button>
                <Button
                  type="button"
                  variant="primary"
                  size="sm"
                  disabled={prescription.items.length === 0}
                  onClick={() => {
                    setFinalizeFlushError(null);
                    finalizePrescription.reset();
                    setConfirmMode("finalize");
                  }}
                  className="gap-1.5"
                >
                  <CheckCircle2 size={14} aria-hidden="true" />
                  Finalize
                </Button>
              </>
            )}
          </div>
        )}
      </div>

      {createPrescription.isError && (
        <p role="alert" className="text-sm font-medium text-red-600">
          {createPrescription.error.message || "Couldn't create prescription."}
        </p>
      )}

      {prescription && isDraft && (
        <PrescriptionDraftMeta
          key={prescription.id}
          consultationId={consultationId}
          initialGeneralInstructions={prescription.generalInstructions}
          initialValidUntil={prescription.validUntil}
          onRegisterSave={handleRegisterDraftSave}
        />
      )}

      {prescription && !isDraft && (
        <div className="bg-canvas border-border space-y-2 rounded-2xl border p-4 text-sm">
          {prescription.validUntil && (
            <p className="text-ink/70 text-xs font-semibold">
              Valid until {formatDashboardDate(prescription.validUntil)}
            </p>
          )}
          {prescription.generalInstructions ? (
            <p className="text-ink wrap-break-word whitespace-pre-line">
              {prescription.generalInstructions}
            </p>
          ) : (
            !prescription.validUntil && (
              <p className="text-ink/55 text-xs">
                No general instructions added.
              </p>
            )
          )}
        </div>
      )}

      {prescription && (
        <div className="space-y-3">
          <div className="flex items-center justify-between gap-2">
            <p className="text-ink/60 text-xs font-semibold uppercase">
              Prescription items ({prescription.items.length})
            </p>
            {isDraft && !itemFormOpen && (
              <Button
                type="button"
                variant="secondary"
                size="sm"
                onClick={() => {
                  createItem.reset();
                  updateItem.reset();
                  setEditingItem(null);
                  setItemFormOpen(true);
                }}
                className="gap-1.5"
              >
                <Plus size={14} aria-hidden="true" />
                Add item
              </Button>
            )}
          </div>

          {prescription.items.length > 0 ? (
            <ul className="space-y-2.5">
              {prescription.items.map((item) => (
                <PrescriptionItemRow
                  key={item.id}
                  item={item}
                  editable={isDraft}
                  onEdit={(target) => {
                    createItem.reset();
                    updateItem.reset();
                    setEditingItem(target);
                    setItemFormOpen(true);
                  }}
                  onDelete={(target) => {
                    deleteItem.reset();
                    setDeleteItemTarget(target);
                    setConfirmMode("deleteItem");
                  }}
                />
              ))}
            </ul>
          ) : (
            !itemFormOpen && (
              <p className="text-ink/55 text-sm">
                Add at least one item before finalizing this prescription.
              </p>
            )
          )}

          {isDraft && itemFormOpen && (
            <PrescriptionItemForm
              key={editingItem?.id ?? "new"}
              initialItem={editingItem}
              isSaving={isItemSaving}
              errorMessage={itemError}
              onCancel={closeItemForm}
              onSubmitPayload={handleItemSubmit}
            />
          )}
        </div>
      )}

      {prescription && (
        <PrescriptionPreviewDialog
          open={showPreview}
          onClose={() => setShowPreview(false)}
          patientName={patientName}
          doctorName={doctorName}
          prescription={prescription}
        />
      )}

      <Dialog
        open={!!activeConfirm}
        onClose={closeConfirmDialog}
        title={activeConfirm?.title ?? ""}
        description={activeConfirm?.description}
        preventClose={isConfirmPending}
        size="md"
      >
        <div className="space-y-4">
          {activeConfirm?.error && (
            <p role="alert" className="text-sm font-medium text-red-600">
              {activeConfirm.error}
            </p>
          )}
          <div className="flex justify-end gap-3">
            <Button
              type="button"
              variant="outline"
              size="sm"
              disabled={isConfirmPending}
              onClick={closeConfirmDialog}
            >
              {activeConfirm?.cancelLabel}
            </Button>
            <Button
              type="button"
              variant={activeConfirm?.variant ?? "primary"}
              size="sm"
              disabled={isConfirmPending}
              onClick={() => void handleConfirmAction()}
            >
              {activeConfirm?.confirmLabel}
            </Button>
          </div>
        </div>
      </Dialog>
    </DashboardCard>
  );
}
