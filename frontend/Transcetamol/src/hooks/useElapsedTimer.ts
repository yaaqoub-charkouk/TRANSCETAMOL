import { useEffect, useState } from "react";

function formatElapsedTime(startedAt: string, now: number): string {
  const time = new Date(startedAt).getTime();

  if (Number.isNaN(time)) return "00:00:00";

  const elapsed = Math.max(0, now - time);
  const totalSeconds = Math.floor(elapsed / 1000);
  const hours = Math.floor(totalSeconds / 3600);
  const minutes = Math.floor((totalSeconds % 3600) / 60);
  const seconds = totalSeconds % 60;
  const timer = [hours, minutes, seconds]
    .map((unit) => String(unit).padStart(2, "0"))
    .join(":");
  return timer;
}

export function useElapsedTimer(startedAt: string | undefined): string {
  const [now, setNow] = useState(() => Date.now());

  useEffect(() => {
    if (!startedAt) return;

    const interval = setInterval(() => {
      setNow(Date.now());
    }, 1000);

    return () => clearInterval(interval);
  }, [startedAt]);

  return startedAt ? formatElapsedTime(startedAt, now) : "00:00:00";
}
