import { Link } from "react-router";
import LegalPageLayout, { type LegalSection } from "../layouts/LegalPageLayout";

const sections: LegalSection[] = [
  {
    id: "about-the-service",
    title: "About the service",
    content: (
      <>
        <p>
          Transcetamol is a healthcare management platform that connects
          patients with healthcare professionals. It provides tools for managing
          profiles, appointments, medical records, and related features.
        </p>
        <p>
          These terms explain how to use the platform responsibly. Read them
          alongside our <Link to="/privacy-policy">Privacy Policy</Link>, which
          explains how personal information is handled.
        </p>
      </>
    ),
  },
  {
    id: "your-account",
    title: "Your account",
    content: (
      <>
        <p>
          Use an email address you control when registering an account. Keep
          your login credentials private and ensure the information you provide
          is accurate and up to date.
        </p>
        <ul>
          <li>Do not impersonate a real person or share your password.</li>
          <li>
            Only access another person's information when you are authorized to
            do so.
          </li>
          <li>
            Sign out on shared devices and change your password if you suspect
            unauthorized access.
          </li>
          <li>
            Doctor roles and verification workflows confirm that a professional
            account has been reviewed. They do not replace independent
            verification of a practitioner's credentials.
          </li>
        </ul>
      </>
    ),
  },
  {
    id: "healthcare-and-emergencies",
    title: "Healthcare & emergencies",
    content: (
      <>
        <p>
          <strong>Transcetamol is not an emergency service.</strong> If you need
          urgent medical help, contact your local emergency services or seek
          immediate in-person care. Do not wait for a platform message or an
          appointment response.
        </p>
        <p>
          Information provided through the platform is for general informational
          purposes only and does not constitute medical advice. Consult a
          qualified healthcare professional for diagnosis or treatment.
        </p>
      </>
    ),
  },
  {
    id: "ai-assisted-features",
    title: "AI-assisted features",
    content: (
      <>
        <p>
          Where available, AI-assisted features provide supporting information.
          Their output may be inaccurate, incomplete, or unsuitable for your
          circumstances. It is not a diagnosis, prescription, or substitute for
          professional medical judgment.
        </p>
        <p>
          Do not start, stop, or change treatment based on automated output.
          Always consult a qualified healthcare professional before making
          medical decisions.
        </p>
      </>
    ),
  },
  {
    id: "appointments-and-care",
    title: "Appointments & records",
    content: (
      <>
        <p>
          Appointment scheduling and medical records are managed through the
          platform. Creating a booking arranges a consultation with the selected
          professional, subject to their availability and confirmation.
        </p>
        <p>
          Any prices or availability shown in the interface reflect the
          information provided by healthcare professionals. Do not submit
          payment details through unsecured forms or messages.
        </p>
      </>
    ),
  },
  {
    id: "acceptable-use",
    title: "Acceptable use",
    content: (
      <>
        <p>Use the platform lawfully and respectfully. You must not:</p>
        <ul>
          <li>
            Impersonate a real person or present a profile or document as a
            genuine medical credential or record when it is not.
          </li>
          <li>
            Access, copy, or disclose health information without appropriate
            authorization.
          </li>
          <li>
            Harass other users or upload unlawful, abusive, or malicious
            content.
          </li>
          <li>
            Attempt to bypass access controls, disrupt the service, or
            compromise another account.
          </li>
          <li>
            Use the platform to send spam or collect other users' information
            without permission.
          </li>
        </ul>
      </>
    ),
  },
  {
    id: "your-content",
    title: "Your content & records",
    content: (
      <>
        <p>
          You retain your rights in the material you upload. You must have the
          authority to share that material and allow its use to provide the
          features you request, subject to the Privacy Policy and applicable
          law.
        </p>
        <p>
          Upload only documents you have permission to use. Handle
          prescriptions, identity documents, and sensitive health records with
          care. The platform is not intended as a long-term storage or backup
          service.
        </p>
      </>
    ),
  },
  {
    id: "availability-and-access",
    title: "Availability & account access",
    content: (
      <>
        <p>
          We strive to keep the platform available and reliable. However,
          features may occasionally be updated, modified, or temporarily
          unavailable due to maintenance or improvements. Continuous
          availability and permanent storage are not guaranteed.
        </p>
        <p>
          The Transcetamol team may restrict access to address misuse or
          security issues. These terms do not remove rights you have under
          applicable law.
        </p>
      </>
    ),
  },
  {
    id: "changes-and-questions",
    title: "Changes & questions",
    content: (
      <>
        <p>
          These terms may be updated as the platform evolves. The date at the
          top identifies the latest revision. For questions about the service,
          please reach out to the Transcetamol support team through the
          contact information provided on the platform.
        </p>
        <p>
          For information about personal data, read the{" "}
          <Link to="/privacy-policy#your-choices">Your choices & rights</Link>{" "}
          section of the Privacy Policy.
        </p>
      </>
    ),
  },
];

export default function TermsOfService() {
  return (
    <LegalPageLayout
      kind="terms"
      description="A clear guide to using the Transcetamol platform, looking after your account, and respecting other users."
      summary="Use the platform responsibly, keep your account secure, and respect other people's information. Appointments, profiles, and AI responses are tools to support your healthcare journey, not a substitute for professional medical care."
      sections={sections}
    />
  );
}
