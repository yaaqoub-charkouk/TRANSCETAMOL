import { z } from "zod";
import {
  BloodType,
  BloodTypeLabels,
  ResponsibleRelationship,
} from "../../types";

export const PatientProfileSchema = z.object({
  bloodType: z.enum(Object.values(BloodType), "Blood type is required"),
  emergencyContactName: z.string().min(1, "Emergency contact name is required"),
  emergencyContactPhone: z.string().refine((val) => {
    const digits = val.replace(/\D/g, "");
    return digits.length >= 7 && digits.length <= 15;
  }, "Phone number must be between 7 and 15 digits"),
  emergencyContactRelationship: z.enum(
    Object.values(ResponsibleRelationship),
    "Emergency contact relationship is required",
  ),
});

export type PatientProfileInput = z.infer<typeof PatientProfileSchema>;

export const BloodTypeOptions = Object.values(BloodType).map((bloodType) => (
  <option key={bloodType} value={bloodType}>
    {BloodTypeLabels[bloodType]}
  </option>
));

export const ResponsibleRelationshipOptions = Object.values(
  ResponsibleRelationship,
).map((relationship) => (
  <option key={relationship} value={relationship}>
    {relationship}
  </option>
));
