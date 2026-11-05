import type {
  DashboardSection,
  UpcomingAppointmentsData,
} from "./PatientDashboardTypes";

export const mockUpcomingAppointments: DashboardSection<UpcomingAppointmentsData> =
  {
    status: "AVAILABLE",
    data: {
      upcomingCount: 5,
      upcomingAppointments: [
        {
          appointmentId: "10000000-0000-4000-8000-000000000001",
          doctorId: "20000000-0000-4000-8000-000000000001",
          doctor: {
            firstName: "Youssef",
            lastName: "Amrani",
            specialtyName: "Cardiology",
            profilePictureId: null,
          },
          scheduledStart: "2026-11-10T09:30:00",
          scheduledEnd: "2026-11-10T10:00:00",
          mode: "IN_PERSON",
          status: "CONFIRMED",
          officeAddress: "Agdal, Rabat",
        },
        {
          appointmentId: "10000000-0000-4000-8000-000000000002",
          doctorId: "20000000-0000-4000-8000-000000000002",
          doctor: {
            firstName: "Salma",
            lastName: "Bennani",
            specialtyName: "Dermatology",
            profilePictureId: null,
          },
          scheduledStart: "2026-11-12T14:00:00",
          scheduledEnd: "2026-11-12T14:30:00",
          mode: "ONLINE",
          status: "CONFIRMED",
          officeAddress: null,
        },
        {
          appointmentId: "10000000-0000-4000-8000-000000000003",
          doctorId: "20000000-0000-4000-8000-000000000003",
          doctor: null,
          scheduledStart: "2026-11-15T11:00:00",
          scheduledEnd: "2026-11-15T11:45:00",
          mode: "IN_PERSON",
          status: "CONFIRMED",
          officeAddress: null,
        },
      ],
    },
  };
