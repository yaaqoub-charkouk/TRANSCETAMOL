import { Link } from "react-router";
import LegalPageLayout, { type LegalSection } from "../layouts/LegalPageLayout";

const sections: LegalSection[] = [
  {
    id: "about-this-policy",
    title: "About this policy",
    content: (
      <>
        <p>
          Transcetamol is a healthcare management platform that connects
          patients with healthcare professionals. This policy explains what
          information is collected when you register, use the platform, or
          interact with its features.
        </p>
        <p>
          We are committed to handling your information responsibly. Please
          review this policy to understand how your data is collected, used,
          and protected.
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
          <strong>Messages and requests:</strong> content you submit
          through communication features on the platform.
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
          Information you enter may be visible to other accounts according to
          their roles and permissions. Professional profile details may appear
          in doctor listings. Authorized team members may access platform data
          for operational, support, and security purposes.
        </p>
        <p>
          Sign-in and registration use Keycloak, and verification messages pass
          through the configured email service. Submitted records and files are
          handled by the platform's backend and storage services.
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
          Exercise caution when using AI-powered features. Do not enter
          sensitive health records, passwords, identity documents, or another
          person's private information into AI prompts unless you understand
          how the data will be processed.
        </p>
        <p>
          AI-generated responses are for informational purposes only and should
          not be treated as medical advice. If the platform connects to an
          external AI provider, refer to the provider's privacy documentation
          for details on how inputs are handled.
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
          Sign-in services may use cookies or similar browser technology to
          establish and maintain your session. Browser storage can also remember
          settings. Blocking or clearing essential sign-in cookies can interrupt
          access or require you to sign in again.
        </p>
        <p>
          You can review or remove cookies and site data through your browser
          settings. Clearing browser data does not delete your account or
          records held by the service.
        </p>
        <p>
          The platform may store your role preferences in local browser
          storage. This preference stays in that browser until it is changed or
          cleared. This policy does not request permission for advertising or
          optional tracking.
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
          Your account data, records, and uploaded files are retained for as
          long as necessary to provide the service. You may request deletion of
          your data at any time. Do not rely on the platform as your sole
          repository for important information.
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
        <p>
          For questions or a request about your data, contact the Transcetamol
          support team through the contact information provided on the
          platform. Identify the account concerned without sending your password
          or additional health information.
        </p>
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
