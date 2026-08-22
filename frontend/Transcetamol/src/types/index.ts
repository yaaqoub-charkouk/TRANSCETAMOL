export interface Specialty {
  id: string;
  name: string;
  description: string;
  display_order: number;
  is_active: boolean;
  icon_url: string;
  doctors_count: number;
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

export const ROLES = {
  DOCTOR: "doctor",
  PATIENT: "patient",
  SECRETARY: "secretary",
  ADMIN: "admin",
};

export type Role = typeof ROLES[keyof typeof ROLES];