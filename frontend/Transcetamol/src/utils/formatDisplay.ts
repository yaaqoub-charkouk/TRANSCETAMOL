export function formatLabel(value: string): string {
  return (
    value.charAt(0).toUpperCase() +
    value.slice(1).toLowerCase().replaceAll("_", " ")
  );
}

export function formatDate(value: string): string {
  const localValue = /^\d{4}-\d{2}-\d{2}$/.test(value)
    ? value + "T00:00:00"
    : value;
  return new Date(localValue).toLocaleDateString();
}
