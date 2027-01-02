export type AppointmentMode = "IN_PERSON" | "ONLINE";

export type AppointmentStatus =
  "CONFIRMED" | "FULFILLED" | "CANCELLED" | "NO_SHOW" | "RESCHEDULED";

export type AppointmentHistoryStatus = Exclude<AppointmentStatus, "CONFIRMED">;

export type AppointmentRequestType = "CREATE" | "RESCHEDULE";

export type AppointmentRequestStatus =
  | "PENDING_APPROVAL"
  | "ALTERNATIVE_PROPOSED"
  | "APPROVED"
  | "REJECTED"
  | "EXPIRED"
  | "CANCELLED";

export type SlotStatus = "AVAILABLE" | "RESERVED" | "BOOKED" | "BLOCKED";

// Appointments
export interface DoctorAppointmentItem {
  id: string;
  doctorId: string;
  patientId: string;
  slotId: string;
  startsAt: string;
  endsAt: string;
  mode: AppointmentMode;
  status: AppointmentStatus;
  patientFirstName: string | null;
  patientLastName: string | null;
  patientProfilePictureId: string | null;
}

export interface DoctorAppointmentsPageResponse {
  success: boolean;
  doctorId: string;
  count: number;
  appointments: DoctorAppointmentItem[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

// Pending requests
export interface PendingAppointmentRequestItem {
  requestId: string;
  doctorId: string;
  patientId: string;
  type: AppointmentRequestType;
  status: AppointmentRequestStatus;
  requestedSlotId: string;
  requestedStart: string;
  requestedEnd: string;
  mode: AppointmentMode;
  alternativeSlotId: string | null;
  alternativeStart: string | null;
  alternativeEnd: string | null;
  expiresAt: string;
  originalAppointmentId: string | null;
  patientFirstName: string | null;
  patientLastName: string | null;
  patientProfilePictureId: string | null;
}

export interface PendingRequestsPageResponse {
  success: boolean;
  doctorId: string;
  count: number;
  requests: PendingAppointmentRequestItem[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

// Slots & mutations
export interface AvailableSlot {
  id: string;
  doctorId: string;
  startTime: string;
  endTime: string;
  status: SlotStatus;
}

export interface AvailableSlotsResponse {
  success: boolean;
  doctorId: string;
  from: string;
  to: string;
  timeZone: string;
  count: number;
  slots: AvailableSlot[];
}

export interface CancelAppointmentResponse {
  success: boolean;
  appointmentId: string;
  status: AppointmentStatus;
  message: string;
}

export interface RescheduleAppointmentResponse {
  success: boolean;
  requestId: string;
  originalAppointmentId: string;
  type: AppointmentRequestType;
  status: AppointmentRequestStatus;
  expiresAt: string;
  message: string;
}

export interface ApproveAppointmentRequestResponse {
  success: boolean;
  requestId: string;
  appointmentId: string;
  status: AppointmentStatus;
  message: string;
}

export interface RejectAppointmentRequestResponse {
  success: boolean;
  requestId: string;
  status: AppointmentRequestStatus;
  message: string;
}
