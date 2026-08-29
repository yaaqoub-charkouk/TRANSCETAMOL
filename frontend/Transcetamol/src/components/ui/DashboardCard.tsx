import type React from "react";

interface DashboardProps {
  children: React.ReactNode;
  className?: string;
}

export default function DashboardCard({ children, className }: DashboardProps) {
  return (
    <div className={`rounded-3xl bg-white p-6 shadow-sm ${className}`}>
      {children}
    </div>
  );
}
