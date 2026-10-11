import { z } from "zod";
import { ConsultationMode } from "../../types";

export const DoctorProfileSchema = z.object({
  specialtyId: z.string().uuid("Please select a valid specialty"),
  officeAddress: z.string().min(5, "Address must be at least 5 characters"),
  licenseNumber: z.string().min(1, "License number is required"),
  yearsExperience: z
    .number({ error: "Years of experience must be a number" })
    .nonnegative("Years of experience must be 0 or more"),
  consultationMode: z.enum(Object.values(ConsultationMode)),
  biography: z.string().min(200, "Biography must be at least 200 characters"),
});
export type DoctorProfileInput = z.infer<typeof DoctorProfileSchema>;

export const ConsultationModeOptions = (
  <>
    <option key={ConsultationMode.BOTH} value={ConsultationMode.BOTH}>
      Both
    </option>
    <option key={ConsultationMode.IN_PERSON} value={ConsultationMode.IN_PERSON}>
      In Person
    </option>
    <option key={ConsultationMode.ONLINE} value={ConsultationMode.ONLINE}>
      Online
    </option>
  </>
);
