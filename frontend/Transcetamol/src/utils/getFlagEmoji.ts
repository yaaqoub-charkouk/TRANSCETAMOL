export function getFlagEmoji(code: string) {
  const base = 0x1f1e6 - "A".charCodeAt(0);
  return String.fromCodePoint(
    base + code.charCodeAt(0),
    base + code.charCodeAt(1),
  );
}
