import { useState } from "react";
import { useLocation, useNavigate } from "react-router";
import {
  useCloseConsultation,
  useCompleteQueueEntry,
} from "./useConsultationWorkspace";

export type CompletionStatus =
  | "idle"
  | "flushing"
  | "closing"
  | "completingQueue"
  | "queueFailed"
  | "completed";

export interface ConsultationCompletionController {
  status: CompletionStatus;
  dialogOpen: boolean;
  error: string | null;
  isBusy: boolean;
  isClosed: boolean;
  openDialog: (flushAll: () => Promise<boolean>) => Promise<void>;
  closeDialog: () => void;
  confirmEnd: (flushAll: () => Promise<boolean>) => Promise<void>;
  retryQueueCompletion: () => Promise<void>;
  continueToDashboard: () => void;
}

export function useConsultationCompletion(options: {
  consultationId?: string;
  patientId?: string;
}): ConsultationCompletionController {
  const { consultationId, patientId } = options;
  const location = useLocation();
  const navigate = useNavigate();
  const queueEntryId =
    typeof location.state?.queueEntryId === "string"
      ? location.state.queueEntryId
      : null;

  const [status, setStatus] = useState<CompletionStatus>("idle");
  const [dialogOpen, setDialogOpen] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const closeConsultation = useCloseConsultation(
    consultationId ?? "",
    patientId ?? "",
    { deferInvalidation: true },
  );
  const completeQueueEntry = useCompleteQueueEntry();

  const isBusy =
    status === "flushing" ||
    status === "closing" ||
    status === "completingQueue";
  const isClosed =
    status === "completingQueue" ||
    status === "queueFailed" ||
    status === "completed";

  const finishAndExit = () => {
    setStatus("completed");
    closeConsultation.invalidateAfterClose();
    navigate("/doctor/dashboard", { replace: true });
  };

  const runQueueCompletion = async () => {
    if (!queueEntryId) {
      finishAndExit();
      return;
    }
    setStatus("completingQueue");
    setError(null);
    try {
      await completeQueueEntry.mutateAsync(queueEntryId);
      finishAndExit();
    } catch (err) {
      setStatus("queueFailed");
      setError(
        err instanceof Error
          ? err.message
          : "Consultation closed, but failed to mark queue entry complete.",
      );
    }
  };

  const openDialog = async (flushAll: () => Promise<boolean>) => {
    if (isBusy || isClosed) return;
    setError(null);
    setStatus("flushing");
    try {
      await flushAll();
    } finally {
      setStatus("idle");
      setDialogOpen(true);
    }
  };

  const closeDialog = () => {
    if (isBusy || isClosed) return;
    setError(null);
    setDialogOpen(false);
  };

  const confirmEnd = async (flushAll: () => Promise<boolean>) => {
    if (!consultationId || !patientId || isBusy) return;
    if (status === "queueFailed") {
      await runQueueCompletion();
      return;
    }

    setError(null);
    setStatus("flushing");
    const flushed = await flushAll().catch(() => false);
    if (!flushed) {
      setStatus("idle");
      setError(
        "Some changes couldn't be saved. Please retry saving before ending.",
      );
      return;
    }

    setStatus("closing");
    try {
      await closeConsultation.mutateAsync();
    } catch (err) {
      setStatus("idle");
      setError(
        err instanceof Error
          ? err.message
          : "Couldn't close this consultation.",
      );
      return;
    }

    await runQueueCompletion();
  };

  return {
    status,
    dialogOpen,
    error,
    isBusy,
    isClosed,
    openDialog,
    closeDialog,
    confirmEnd,
    retryQueueCompletion: runQueueCompletion,
    continueToDashboard: finishAndExit,
  };
}
