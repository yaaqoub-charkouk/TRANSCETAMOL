import { Link } from "react-router";
import LegalPageLayout, { type LegalSection } from "../layouts/LegalPageLayout";

const sections: LegalSection[] = [
  {
    id: "about-this-policy",
    title: "About this policy",
    content: (
      <>
        <p>
          This policy explains how Transcetamol handles information when you
          browse public doctor profiles, manage your account or use your Medical
          Folder.
        </p>
      </>
    ),
  },
  {
    id: "information-you-provide",
    title: "Information you provide",
    content: (
      <ul>
        <li>
          <strong>Account details:</strong> your name, email address, and
          information needed to register and authenticate your account.
        </li>
        <li>
          <strong>Profile details:</strong> information such as your phone
          number, date of birth, gender, address, profile photo, language, and
          timezone.
        </li>
        <li>
          <strong>Health and care information:</strong> medical history,
          allergies, prescriptions, documents, and appointment details submitted
          through care features.
        </li>
        <li>
          <strong>Professional information:</strong> qualifications, specialty,
          license details, and documents submitted for professional
          verification.
        </li>
        <li>
          <strong>Messages and requests:</strong> content you submit through
          communication features on the platform.
        </li>
      </ul>
    ),
  },
  {
    id: "how-information-is-used",
    title: "How information is used",
    content: (
      <>
        <p>
          Information is used in connection with the features you request,
          including to:
        </p>
        <ul>
          <li>
            Create your account, authenticate sign-ins, and manage access to
            role-specific features.
          </li>
          <li>
            Maintain your profile and display the information you provide.
          </li>
          <li>
            Facilitate appointments, medical records, and communication between
            patients and healthcare professionals.
          </li>
          <li>Support account and professional verification workflows.</li>
          <li>Investigate service errors, security issues, and misuse.</li>
        </ul>
        <p>
          Registration may send verification messages to your email address.
          Acknowledging this policy does not give permission for unrelated uses
          of your information.
        </p>
      </>
    ),
  },
  {
    id: "access-and-sharing",
    title: "Access & sharing",
    content: (
      <>
        <p>
          Visitors can open a doctor profile without signing in and see the
          published name, specialty, biography, office address, consultation
          mode and years of experience. If you publish a profile, use a practice
          address you intend to share publicly.
        </p>
        <p>
          The My Doctors page shows the signed-in patient their care-team
          assignments. The Medical Folder displays that patient’s consultations,
          allergies, treatments, prescriptions and reports. Sign-in and
          registration use Keycloak, and verification messages pass through the
          configured email service. Submitted records and files are handled by
          the platform's backend and storage services.
        </p>
        <p>
          The website also loads fonts from Google Fonts. Your browser contacts
          Google to retrieve them, which involves sending connection information
          such as your IP address. See{" "}
          <a
            href="https://policies.google.com/privacy"
            target="_blank"
            rel="noopener noreferrer"
          >
            Google's Privacy Policy
            <span className="sr-only"> (opens in a new tab)</span>
          </a>{" "}
          for details about that service.
        </p>
      </>
    ),
  },
  {
    id: "ai-and-health-information",
    title: "AI & health information",
    content: (
      <>
        <p>
          When you use Ask AI, your question is sent to an AI service to
          generate a response. If you ask about your Medical Folder, relevant
          information from your records may be included.
        </p>
        <p>
          Include only the details needed for your question. Keep passwords and
          unrelated personal information out of your messages.
        </p>
      </>
    ),
  },
  {
    id: "cookies",
    title: "Cookies & browser storage",
    content: (
      <>
        <p>
          Keycloak uses browser cookies to manage sign-in and recognize an
          existing session. Blocking its cookies can interrupt sign-in. On a
          shared device, use Sign out when you finish.
        </p>
        <p>
          You can review or remove cookies and site data through your browser
          settings. Clearing browser data does not delete your account or
          records held by the service.
        </p>
      </>
    ),
  },
  {
    id: "security-and-retention",
    title: "Security & retention",
    content: (
      <>
        <p>
          Health information requires appropriate access controls and
          safeguards. No online service can guarantee absolute security. Protect
          your account credentials and avoid accessing sensitive records on
          shared or unsecured devices.
        </p>
        <p>
          Transcetamol stores account details, medical records and uploaded
          files so you can access them across sessions. Keep a copy of important
          documents.
        </p>
      </>
    ),
  },
  {
    id: "your-choices",
    title: "Your choices & rights",
    content: (
      <>
        <p>
          You can choose not to submit optional details and can stop using the
          platform at any time. Depending on applicable law, you may also have
          rights to access, correct, or request deletion of your personal
          information, or object to certain uses.
        </p>
        <p>You can review and edit profile details in your account settings.</p>
        <p>
          Signing out or clearing browser storage does not itself remove
          information already submitted to the platform.
        </p>
      </>
    ),
  },
  {
    id: "policy-updates",
    title: "Policy updates",
    content: (
      <>
        <p>
          This policy may be updated as the platform evolves. The date at the
          top indicates the latest revision. We encourage you to review this
          page periodically for any changes.
        </p>
        <p>
          For the rules governing use of the platform, read our{" "}
          <Link to="/terms-of-service">Terms of Service</Link>.
        </p>
      </>
    ),
  },
];

export default function PrivacyPolicy() {
  return (
    <LegalPageLayout
      kind="privacy"
      description="Understand what information the platform collects, how it is used, and how to manage your data."
      summary="Your account details and submitted content are stored to provide the service. This page explains the platform's data practices, browser storage, and your rights so you can use it with confidence."
      sections={sections}
    />
  );
}
