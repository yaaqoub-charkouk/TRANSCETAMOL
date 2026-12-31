export type DayOfWeek =
  | "MONDAY"
  | "TUESDAY"
  | "WEDNESDAY"
  | "THURSDAY"
  | "FRIDAY"
  | "SATURDAY"
  | "SUNDAY";

export type AvailabilityExceptionType = "CLOSED" | "SPECIAL";

export interface DoctorSchedulePolicy {
  timeZone: string;
  slotDurationMinutes: number;
  lateGraceMinutes: number;
}

export interface WeeklyAvailabilityItem {
  dayOfWeek: DayOfWeek;
  startTime: string;
  endTime: string;
}

export interface AvailabilityExceptionItem {
  exceptionDate: string;
  type: AvailabilityExceptionType;
  startTime: string;
  endTime: string;
  reason: string;
}

export interface DoctorSchedulePayload {
  policy: DoctorSchedulePolicy;
  weeklyAvailability: WeeklyAvailabilityItem[];
  availabilityExceptions: AvailabilityExceptionItem[];
}

export interface ConfiguredDoctorSchedule {
  policy: DoctorSchedulePolicy;
  weeklyAvailability: WeeklyAvailabilityItem[];
  availabilityExceptions: AvailabilityExceptionItem[];
}

export interface SaveDoctorScheduleResponse {
  success: boolean;
  message: string;
  "number of slots": number;
}
