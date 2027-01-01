import { useCallback, useEffect, useRef, useState } from "react";

export type AutosaveStatus = "idle" | "dirty" | "saving" | "saved" | "error";

export function useAutosave<T>(options: {
  onSave: (value: T) => Promise<unknown>;
  delayMs?: number;
  canSave?: (value: T) => boolean;
}): {
  status: AutosaveStatus;
  error: string | null;
  hasUnsavedChanges: boolean;
  scheduleSave: (nextValue: T) => void;
  flush: () => Promise<boolean>;
  retry: () => Promise<boolean>;
} {
  const [status, setStatus] = useState<AutosaveStatus>("idle");
  const [error, setError] = useState<string | null>(null);

  const pendingValueRef = useRef<T | undefined>(undefined);
  const timerRef = useRef<ReturnType<typeof setTimeout> | null>(null);
  const hasPendingRef = useRef<boolean>(false);
  const inFlightRequestRef = useRef<Promise<boolean> | null>(null);
  const onSaveRef = useRef(options.onSave);
  const canSaveRef = useRef(options.canSave);

  useEffect(() => {
    onSaveRef.current = options.onSave;
    canSaveRef.current = options.canSave;
  }, [options.onSave, options.canSave]);

  const clearTimer = useCallback(() => {
    if (timerRef.current) {
      clearTimeout(timerRef.current);
      timerRef.current = null;
    }
  }, []);

  useEffect(() => {
    return () => {
      clearTimer();
    };
  }, [clearTimer]);

  const runSave = useCallback(() => {
    if (inFlightRequestRef.current) return inFlightRequestRef.current;
    if (!hasPendingRef.current) return Promise.resolve(true);
    const promise: Promise<boolean> = (async () => {
      while (hasPendingRef.current) {
        const valueToSave = pendingValueRef.current as T;
        hasPendingRef.current = false;
        if (canSaveRef.current && !canSaveRef.current(valueToSave)) {
          // Keep invalid drafts pending so flush() continues returning false until fixed.
          pendingValueRef.current = valueToSave;
          hasPendingRef.current = true;
          setError(null);
          setStatus("dirty");
          return false;
        }
        try {
          setStatus("saving");
          setError(null);
          await onSaveRef.current(valueToSave);
        } catch (err) {
          // Preserve any newer edit typed while this failed save was in flight.
          if (!hasPendingRef.current) {
            pendingValueRef.current = valueToSave;
            hasPendingRef.current = true;
            setStatus("error");
            setError(err instanceof Error ? err.message : "Failed to save");
            return false;
          }
        }
      }
      setStatus("saved");
      return true;
    })();
    // Reset inFlightRequestRef on the returned promise so it is always cleared after being assigned.
    inFlightRequestRef.current = promise.finally(() => {
      inFlightRequestRef.current = null;
    });
    return inFlightRequestRef.current;
  }, []);

  const hasUnsavedChanges = status !== "saved" && status !== "idle";
  const scheduleSave = useCallback(
    (nextValue: T) => {
      pendingValueRef.current = nextValue;
      hasPendingRef.current = true;
      clearTimer();
      setError(null);
      timerRef.current = setTimeout(() => {
        timerRef.current = null;
        void runSave();
      }, options.delayMs ?? 2000); //Wait 2 seconds to save the data
      if (!inFlightRequestRef.current) {
        setStatus("dirty");
      }
    },
    [clearTimer, runSave, options.delayMs],
  );

  const flush = useCallback(async () => {
    clearTimer();
    return inFlightRequestRef.current
      ? inFlightRequestRef.current
      : hasPendingRef.current
        ? runSave()
        : true;
  }, [clearTimer, runSave]);

  const retry = useCallback(() => {
    return flush();
  }, [flush]);

  return {
    status,
    error,
    hasUnsavedChanges,
    scheduleSave,
    flush,
    retry,
  };
}
