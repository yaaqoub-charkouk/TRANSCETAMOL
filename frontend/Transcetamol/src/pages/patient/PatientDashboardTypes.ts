import type { DoctorIdentity } from "../../types/medical";

export type DashboardSection<T> =
  { status: "AVAILABLE"; data: T } | { status: "UNAVAILABLE"; data: null };

export interface DashboardDoctor extends DoctorIdentity {
  specialtyName: string | null;
}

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

export type DashboardSlot = {
  startsAt: string;
  endsAt: string;
  mode: "IN_PERSON" | "ONLINE";
};

export type DashboardAppointmentRequest = {
  requestId: string;
  type: "CREATE" | "RESCHEDULE";
  doctorId: string;
  doctor: DashboardDoctor | null;
  status:
    | "PENDING_APPROVAL"
    | "ALTERNATIVE_PROPOSED"
    | "APPROVED"
    | "REJECTED"
    | "EXPIRED"
    | "CANCELLED";
  requestedSlot: DashboardSlot;
  alternativeSlot: DashboardSlot | null;
  expiresAt: string;
  originalAppointmentId: string | null;
};

export type DashboardAppointmentsData = UpcomingAppointmentsData & {
  pendingRequestCount: number;
  pendingRequests: DashboardAppointmentRequest[];
};

export type PendingRequestData = Pick<
  DashboardAppointmentsData,
  "pendingRequestCount" | "pendingRequests"
>;

//Reminders

export type DashboardReminderState = "UPCOMING" | "OVERDUE" | "DUE_TODAY";

export type DashboardReminder = {
  type: "VACCINATION_DUE";
  vaccinationId: string;
  vaccineName: string;
  dueDate: string;
  state: DashboardReminderState;
};

export type DashboardRemindersData = {
  totalCount: number;
  overdueCount: number;
  items: DashboardReminder[];
};

export type QueueSessionStatus = "OPEN" | "PAUSED" | "CLOSED" | "CANCELLED";

export type QueueEntryStatus =
  | "SCHEDULED"
  | "WAITING"
  | "CALLED"
  | "START_PENDING"
  | "IN_CONSULTATION"
  | "COMPLETED"
  | "DEFERRED"
  | "CANCELLED"
  | "NO_SHOW"
  | "REMOVED";

export type DashboardQueueEntry = {
  queueEntryId: string;
  appointmentId: string | null;
  doctorId: string;
  doctor: DashboardDoctor | null;
  sessionStatus: QueueSessionStatus;
  queueStatus: QueueEntryStatus;
  serviceTurnsBefore: number | null;
  estimatedFrom: string | null;
  estimatedTo: string | null;
  lastUpdatedAt: string;
};

export type DashboardQueueData = { entries: DashboardQueueEntry[] };
