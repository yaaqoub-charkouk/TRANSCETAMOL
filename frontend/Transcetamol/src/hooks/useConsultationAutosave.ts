import { useCallback, useMemo, useRef, useState } from "react";
import type { SectionSaveHandle } from "../components/features/doctor/consultation/SectionSaveIndicator";
import type { AutosaveStatus } from "./useAutosave";

export type AutosaveSectionKey =
  "complaint" | "assessment" | "prescription" | "notes";

function aggregateAutosaveStatus(statuses: AutosaveStatus[]): AutosaveStatus {
  if (statuses.includes("error")) return "error";
  if (statuses.includes("saving")) return "saving";
  if (statuses.includes("dirty")) return "dirty";
  if (statuses.includes("saved")) return "saved";
  return "idle";
}

export function useConsultationAutosave() {
  const [sectionStatuses, setSectionStatuses] = useState<
    Partial<Record<AutosaveSectionKey, AutosaveStatus>>
  >({});
  const sectionHandlesRef = useRef<
    Partial<
      Record<AutosaveSectionKey, Pick<SectionSaveHandle, "flush" | "retry">>
    >
  >({});

  const registerSectionSave = useCallback(
    (key: AutosaveSectionKey, handle: SectionSaveHandle) => {
      sectionHandlesRef.current[key] = {
        flush: handle.flush,
        retry: handle.retry,
      };
      setSectionStatuses((prev) =>
        prev[key] === handle.status ? prev : { ...prev, [key]: handle.status },
      );
    },
    [],
  );

  const registrars = useMemo(
    () => ({
      complaint: (handle: SectionSaveHandle) =>
        registerSectionSave("complaint", handle),
      assessment: (handle: SectionSaveHandle) =>
        registerSectionSave("assessment", handle),
      prescription: (handle: SectionSaveHandle) =>
        registerSectionSave("prescription", handle),
      notes: (handle: SectionSaveHandle) =>
        registerSectionSave("notes", handle),
    }),
    [registerSectionSave],
  );

  const flushAll = useCallback(async () => {
    const handles = Object.values(sectionHandlesRef.current);
    const results = await Promise.all(
      handles.map((handle) =>
        handle ? handle.flush() : Promise.resolve(true),
      ),
    );
    return results.every(Boolean);
  }, []);

  const retryFailed = useCallback(() => {
    const entries = Object.entries(sectionStatuses) as [
      AutosaveSectionKey,
      AutosaveStatus,
    ][];
    for (const [key, status] of entries) {
      if (status === "error") {
        void sectionHandlesRef.current[key]?.retry();
      }
    }
  }, [sectionStatuses]);

  const saveStatus = aggregateAutosaveStatus(Object.values(sectionStatuses));
  const hasUnsavedAutosaves =
    saveStatus === "dirty" || saveStatus === "saving" || saveStatus === "error";

  return {
    saveStatus,
    hasUnsavedAutosaves,
    registrars,
    flushAll,
    retryFailed,
  };
}
