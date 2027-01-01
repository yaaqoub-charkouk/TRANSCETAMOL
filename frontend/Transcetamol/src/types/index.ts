export const Gender = {
  MALE: "MALE",
  FEMALE: "FEMALE",
} as const;

export type Gender = (typeof Gender)[keyof typeof Gender];

export const PreferredLanguage = {
  EN: "EN",
  FR: "FR",
  AR: "AR",
} as const;

export type PreferredLanguage =
  (typeof PreferredLanguage)[keyof typeof PreferredLanguage];

export const RegistrationStatus = {
  PENDING: "PENDING",
  ACTIVE: "ACTIVE",
  SUSPENDED: "SUSPENDED",
} as const;

export type RegistrationStatus =
  (typeof RegistrationStatus)[keyof typeof RegistrationStatus];
export interface User {
  id: string;
  username: string;
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber?: string;
  gender?: Gender;
  dateOfBirth?: Date;
  addressLine?: string;
  city?: string;
  postalCode?: string;
  country?: string;
  preferredLanguage?: PreferredLanguage;
  timezone?: string;
  profilePictureId?: string;
  createdAt?: string;
  updatedAt?: string;
  registrationStatus?: RegistrationStatus;
  emailVerified?: boolean;
  phoneVerified?: boolean;
  profileCompleted?: boolean;
}
export interface Specialty {
  id: string;
  name: string;
  description: string;
  displayOrder: number;
  isActive: boolean;
  iconUrl?: string;
  doctorsCount?: number;
}

export const ConsultationMode = {
  ONLINE: "ONLINE",
  IN_PERSON: "INPERSON",
  BOTH: "BOTH",
} as const;

export type ConsultationMode =
  (typeof ConsultationMode)[keyof typeof ConsultationMode];

export interface DoctorSummary {
  id: string;
  firstName: string;
  lastName: string;
  specialtyName: string;
  consultationMode: ConsultationMode;
  imageUrl: string;
  rating: number;
  reviewsCount: number;
}
export interface Doctor extends User {
  specialtyId: string;
  licenseNumber: string;
  yearsExperience: number;
  biography: string;
  officeAddress: string;
  consultationMode: ConsultationMode;
}

export const BloodType = {
  APOSITIVE: "APOSITIVE",
  ANEGATIVE: "ANEGATIVE",
  BPOSITIVE: "BPOSITIVE",
  BNEGATIVE: "BNEGATIVE",
  ABPOSITIVE: "ABPOSITIVE",
  ABNEGATIVE: "ABNEGATIVE",
  OPOSITIVE: "OPOSITIVE",
  ONEGATIVE: "ONEGATIVE",
  UNKNOWN: "UNKNOWN",
} as const;

export type BloodType = (typeof BloodType)[keyof typeof BloodType];

export const BloodTypeLabels: Record<BloodType, string> = {
  [BloodType.APOSITIVE]: "A+",
  [BloodType.ANEGATIVE]: "A-",
  [BloodType.BPOSITIVE]: "B+",
  [BloodType.BNEGATIVE]: "B-",
  [BloodType.ABPOSITIVE]: "AB+",
  [BloodType.ABNEGATIVE]: "AB-",
  [BloodType.OPOSITIVE]: "O+",
  [BloodType.ONEGATIVE]: "O-",
  [BloodType.UNKNOWN]: "Unknown",
};

export const ResponsibleRelationship = {
  FATHER: "FATHER",
  MOTHER: "MOTHER",
  SIBLING: "SIBLING",
  SPOUSE: "SPOUSE",
  CHILD: "CHILD",
  OTHER: "OTHER",
} as const;

export type ResponsibleRelationship =
  (typeof ResponsibleRelationship)[keyof typeof ResponsibleRelationship];
export interface Patient extends User {
  bloodType: BloodType;
  emergencyContactName: string;
  emergencyContactPhone: string;
  emergencyContactRelationship: ResponsibleRelationship;
}

export const ROLES = {
  DOCTOR: "DOCTOR",
  DOCTOR_APPLICANT: "DOCTOR_APPLICANT",
  PATIENT: "PATIENT",
  SECRETARY: "SECRETARY",
  ADMIN: "ADMIN",
} as const;

export type Role = (typeof ROLES)[keyof typeof ROLES];

export function getRoleHomePath(role: Role): string {
  if (role === ROLES.DOCTOR_APPLICANT) {
    return "/doctor/verify";
  }
  return `/${role.toLowerCase()}/dashboard`;
}
