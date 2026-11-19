import type {
  DashboardAppointmentsData,
  DashboardQueueData,
  DashboardRemindersData,
  DashboardSection,
  PendingRequestData,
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

export const mockPendingRequests: DashboardSection<PendingRequestData> = {
  status: "AVAILABLE",
  data: {
    pendingRequestCount: 3,
    pendingRequests: [
      {
        requestId: "30000000-0000-4000-8000-000000000002",
        type: "CREATE",
        doctorId: "20000000-0000-4000-8000-000000000004",
        doctor: {
          firstName: "Omar",
          lastName: "Idrissi",
          specialtyName: "General medicine",
          profilePictureId: null,
        },
        status: "PENDING_APPROVAL",
        requestedSlot: {
          startsAt: "2026-11-20T11:00:00",
          endsAt: "2026-11-20T11:30:00",
          mode: "IN_PERSON",
        },
        alternativeSlot: null,
        expiresAt: "2026-11-09T18:00:00",
        originalAppointmentId: null,
      },
      {
        requestId: "30000000-0000-4000-8000-000000000001",
        type: "CREATE",
        doctorId: "20000000-0000-4000-8000-000000000002",
        doctor: {
          firstName: "Salma",
          lastName: "Bennani",
          specialtyName: "Dermatology",
          profilePictureId: null,
        },
        status: "ALTERNATIVE_PROPOSED",
        requestedSlot: {
          startsAt: "2026-11-18T10:00:00",
          endsAt: "2026-11-18T10:30:00",
          mode: "ONLINE",
        },
        alternativeSlot: {
          startsAt: "2026-11-18T14:00:00",
          endsAt: "2026-11-18T14:30:00",
          mode: "ONLINE",
        },
        expiresAt: "2026-11-08T18:00:00",
        originalAppointmentId: null,
      },
      {
        requestId: "30000000-0000-4000-8000-000000000003",
        type: "RESCHEDULE",
        doctorId: "20000000-0000-4000-8000-000000000001",
        doctor: {
          firstName: "Youssef",
          lastName: "Amrani",
          specialtyName: "Cardiology",
          profilePictureId: null,
        },
        status: "PENDING_APPROVAL",
        requestedSlot: {
          startsAt: "2026-11-13T09:30:00",
          endsAt: "2026-11-13T10:00:00",
          mode: "IN_PERSON",
        },
        alternativeSlot: null,
        expiresAt: "2026-11-09T20:00:00",
        originalAppointmentId: "10000000-0000-4000-8000-000000000001",
      },
    ],
  },
};

export const mockAppointments: DashboardSection<DashboardAppointmentsData> =
  mockUpcomingAppointments.status === "AVAILABLE" &&
  mockPendingRequests.status === "AVAILABLE"
    ? {
        status: "AVAILABLE",
        data: {
          ...mockUpcomingAppointments.data,
          ...mockPendingRequests.data,
        },
      }
    : {
        status: "UNAVAILABLE",
        data: null,
      };

//Reminders
export const mockReminders = {
  status: "AVAILABLE",
  data: {
    totalCount: 5,
    overdueCount: 1,
    items: [
      {
        type: "VACCINATION_DUE",
        vaccinationId: "vaccination-1",
        vaccineName: "Hepatitis B",
        dueDate: "2026-11-05",
        state: "OVERDUE",
      },
      {
        type: "VACCINATION_DUE",
        vaccinationId: "vaccination-2",
        vaccineName: "Influenza",
        dueDate: "2026-11-08",
        state: "DUE_TODAY",
      },
      {
        type: "VACCINATION_DUE",
        vaccinationId: "vaccination-3",
        vaccineName: "Tetanus",
        dueDate: "2026-11-15",
        state: "UPCOMING",
      },
    ],
  },
} satisfies DashboardSection<DashboardRemindersData>;

export const mockQueue = {
  status: "AVAILABLE",
  data: {
    entries: [
      {
        queueEntryId: "queue-1",
        appointmentId: "appointment-1",
        doctorId: "doctor-1",
        doctor: {
          firstName: "Salma",
          lastName: "Bennani",
          specialtyName: "Dermatology",
          profilePictureId: null,
        },
        sessionStatus: "OPEN",
        queueStatus: "WAITING",
        serviceTurnsBefore: 2,
        estimatedFrom: "2026-11-18T10:30:00",
        estimatedTo: "2026-11-18T10:45:00",
        lastUpdatedAt: "2026-11-18T10:12:00",
      },
      {
        queueEntryId: "queue-2",
        appointmentId: null,
        doctorId: "doctor-2",
        doctor: {
          firstName: "Omar",
          lastName: "Idrissi",
          specialtyName: "General medicine",
          profilePictureId: null,
        },
        sessionStatus: "PAUSED",
        queueStatus: "WAITING",
        serviceTurnsBefore: null,
        estimatedFrom: null,
        estimatedTo: null,
        lastUpdatedAt: "2026-11-18T10:15:00",
      },
    ],
  },
} satisfies DashboardSection<DashboardQueueData>;
