export const Gender = {
  MALE: "MALE",
  FEMALE: "FEMALE",
} as const;

export type Gender = (typeof Gender)[keyof typeof Gender];

export const PreferredLanguage = {
  EN: "ENGLISH",
  FR: "FRENCH",
  AR: "ARABIC",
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
  id: string | undefined;
  username: string;
  first_name: string;
  last_name: string;
  email: string;
  phone_number?: string;
  gender?: Gender;
  date_of_birth?: Date;
  address_line?: string;
  city?: string;
  postal_code?: string;
  country?: string;
  preferred_language?: PreferredLanguage;
  timezone?: string;
  profile_picture_id?: string;
  created_at?: EpochTimeStamp;
  updated_at?: EpochTimeStamp;
  registration_status?: RegistrationStatus;
  email_verified?: boolean;
  phone_verified?: boolean;
  profile_completed?: boolean;
}
export interface Specialty {
  id: string;
  name: string;
  description: string;
  display_order: number;
  is_active: boolean;
  icon_url?: string;
  doctors_count?: number;
}

export const ConsultationMode = {
  ONLINE: "ONLINE",
  IN_PERSON: "IN_PERSON",
  BOTH: "BOTH",
} as const;

export type ConsultationMode =
  (typeof ConsultationMode)[keyof typeof ConsultationMode];

export interface DoctorSummary {
  id: string;
  first_name: string;
  last_name: string;
  specialty_name: string;
  consultation_mode: ConsultationMode;
  image_url: string;
  rating: number;
  reviews_count: number;
}
export interface Doctor extends User {
  specialty_id: string;
  license_number: string;
  years_experience: number;
  biography: string;
  office_address: string;
  consultation_mode: ConsultationMode;
}

export const BloodType = {
  A_POSITIVE: "A+",
  A_NEGATIVE: "A-",
  B_POSITIVE: "B+",
  B_NEGATIVE: "B-",
  AB_POSITIVE: "AB+",
  AB_NEGATIVE: "AB-",
  O_POSITIVE: "O+",
  O_NEGATIVE: "O-",
  UNKNOWN: "UNKNOWN",
} as const;

export type BloodType = (typeof BloodType)[keyof typeof BloodType];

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
  // id: string;
  blood_type: BloodType;
  emergency_contact_name: string;
  emergency_contact_phone: string;
  emergency_contact_relationship: ResponsibleRelationship;
}

export const ROLES = {
  DOCTOR: "DOCTOR",
  PATIENT: "PATIENT",
  SECRETARY: "SECRETARY",
  ADMIN: "ADMIN",
} as const;

export type Role = (typeof ROLES)[keyof typeof ROLES];
