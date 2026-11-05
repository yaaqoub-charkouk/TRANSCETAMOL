export type DashboardSection<T> =
  { status: "AVAILABLE"; data: T } | { status: "UNAVAILABLE"; data: null };

export type DashboardDoctor = {
  firstName: string;
  lastName: string;
  specialtyName: string | null;
  profilePictureId: string | null;
};

export type DashboardAppointment = {
  appointmentId: string;
  doctorId: string;
  doctor: DashboardDoctor | null;
  scheduledStart: string;
  scheduledEnd: string;
  mode: "ONLINE" | "IN_PERSON";
  status: "CONFIRMED" | "FULFILLED" | "CANCELLED" | "NO_SHOW" | "RESCHEDULED";
  officeAddress: string | null;
};

export type UpcomingAppointmentsData = {
  upcomingCount: number;
  upcomingAppointments: DashboardAppointment[];
};
