import { Link } from "react-router";
import LegalPageLayout, { type LegalSection } from "../layouts/LegalPageLayout";

const sections: LegalSection[] = [
  {
    id: "about-this-policy",
    title: "About this policy",
    content: (
      <>
        <p>
          Transcetamol is an educational healthcare management project created
          by students in the 42 network. This policy explains the information
          involved when you register, explore the demo, or use its available
          features.
        </p>
        <p>
          A student project can still store information you submit. Please use
          fictional medical and professional details and avoid uploading real
          health records or identity documents.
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
          through available care features.
        </li>
        <li>
          <strong>Professional information:</strong> qualifications, specialty,
          license details, and documents submitted for professional
          verification.
        </li>
        <li>
          <strong>Messages and requests:</strong> test content you submit
          through communication features, where available.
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
            Maintain your profile and display the demo information you submit.
          </li>
          <li>
            Demonstrate appointments, medical records, and communication between
            patient and professional roles.
          </li>
          <li>Demonstrate account and professional verification workflows.</li>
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
          Information entered into demo workflows may be visible to other
          accounts according to their roles and permissions. Professional
          profile details may appear in doctor listings. The student team may
          also access project data while developing, troubleshooting, or
          evaluating the application.
        </p>
        <p>
          Sign-in and registration use Keycloak, and verification messages pass
          through the email service configured for the demo. Submitted records
          and files are handled by the project’s backend and storage services.
          Ask the team running your demo about its hosting setup if you need
          details before registering.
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
            Google’s Privacy Policy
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
          Use fictional prompts and examples in AI demonstrations. Do not enter
          real health records, passwords, identity documents, or another
          person’s private information.
        </p>
        <p>
          An example AI conversation does not establish that a live AI service
          is connected. If the demo you are using connects to an external AI
          provider, ask the project team how prompts are handled before
          submitting personal information.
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
          In development mode, the demo remembers your selected patient or
          doctor role in local browser storage. This preference stays in that
          browser until it is changed or cleared. This policy does not request
          permission for advertising or optional tracking.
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
          Demo accounts, records, and uploaded files can remain in project
          storage until the team removes them or resets the environment. There
          is no automatic deletion period stated for this project. Ask the team
          running your demo about removal; do not use it as your only copy of
          important information.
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
          demo at any time. Depending on applicable law, you may also have
          rights to access, correct, or request deletion of your personal
          information, or object to certain uses.
        </p>
        <p>
          For questions or a request about your data, contact the student team
          through the 42 evaluation or project channel where you received demo
          access. Identify the account concerned without sending your password
          or additional health information.
        </p>
        <p>
          Signing out or clearing browser storage does not itself remove
          information already submitted to the project.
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
          This page may change as the student project evolves. The date at the
          top indicates the latest revision. Check it again if you return to a
          different version of the demo.
        </p>
        <p>
          For the rules governing use of the project, read our{" "}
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
      description="Understand what information the demo handles, why it is used, and how to ask the project team about your data."
      summary="Even in a demo, account details and submitted content can be stored. This page explains the project’s data flows, browser storage, and your choices so you can explore it with confidence."
      sections={sections}
    />
  );
}
