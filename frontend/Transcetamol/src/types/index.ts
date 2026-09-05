export interface Specialty {
  id: string;
  name: string;
  description: string;
  display_order: number;
  is_active: boolean;
  icon_url: string;
  doctors_count: number;
}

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
}

export interface Doctor {
  id: string;
  first_name: string;
  last_name: string;
  specialty_name: string;
  // Do not need them for now
  // license_number: string;
  // years_experience: number;
  // biography: string;
  // office_address: string;
  image_url: string;
  rating: number;
  reviews_count: number;
  consultation_mode: "ONLINE" | "IN_PERSON" | "BOTH";
}

export interface Patient extends User {
  id: string;
  blood_type: string;
  emergency_contact_name: string;
  emergency_contact_phone: string;
  emergency_contact_relationship: string;
}

export const ROLES = {
  DOCTOR: "doctor",
  PATIENT: "patient",
  SECRETARY: "secretary",
  ADMIN: "admin",
};

export type Role = (typeof ROLES)[keyof typeof ROLES];
