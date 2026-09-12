export function getDaysRemaining(
  today: Date,
  issueDate: Date,
  days: number,
): number {
  today.setHours(0, 0, 0, 0);

  const expiryDate = new Date(issueDate);
  expiryDate.setDate(expiryDate.getDate() + days);
  expiryDate.setHours(0, 0, 0, 0);

  const diffInMs = expiryDate.getTime() - today.getTime();
  const daysLeft = Math.ceil(diffInMs / (1000 * 60 * 60 * 24));

  return Math.max(0, daysLeft);
}
