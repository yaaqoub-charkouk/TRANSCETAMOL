import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { createBrowserRouter, RouterProvider, Navigate } from "react-router";
import "./index.css";
import App from "./App.tsx";
import HomePage from "./pages/Home.tsx";
import AdminView from "./features/admin/AdminView";
import AdminDashboard from "./pages/admin/AdminDashboard";
import AdminUsers from "./pages/admin/AdminUsers";
import FamilyRequests from "./pages/admin/FamilyRequests";
import DoctorVerification from "./pages/admin/DoctorVerification";
import DoctorView from "./features/doctor/DoctorView.tsx";
import DoctorApplicantView from "./features/doctor/DoctorApplicantView.tsx";
import PatientView from "./features/patient/PatientView.tsx";
import PatientDashboard from "./pages/patient/PatientDashboard.tsx";
import ConsultationDetails from "./pages/patient/ConsultationDetails";
import PatientMedicalFolder from "./pages/patient/PatientMedicalFolder.tsx";
import DoctorProfile from "./pages/DoctorProfile";
import DoctorProfileLayout from "./layouts/DoctorProfileLayout";
import MyDoctors from "./pages/patient/MyDoctors.tsx";
import FindDoctor from "./pages/patient/FindDoctor.tsx";
import ProtectedRoute from "./components/auth/ProtectedRoute.tsx";
import RegisterPage from "./pages/RegisterPage.tsx";
import ProfileCompletionLayout from "./layouts/ProfileCompletionLayout.tsx";
import { KcPage } from "./kc.gen";
import ErrorPage from "./pages/ErrorPage.tsx";
import NotFound from "./pages/NotFound.tsx";
import ProfilePage from "./pages/ProfilePage.tsx";
import TermsOfService from "./pages/TermsOfService.tsx";
import PrivacyPolicy from "./pages/PrivacyPolicy.tsx";
import ChatPage from "./pages/ChatPage.tsx";
import AiAssistantPage from "./pages/AiAssistantPage.tsx";
import DoctorAiPage from "./pages/doctor/DoctorAiPage.tsx";
import DoctorAppointmentsPage from "./pages/doctor/DoctorAppointmentsPage.tsx";
import DoctorConsultationRoute from "./pages/doctor/DoctorConsultationRoute.tsx";
import DoctorConsultationsPage from "./pages/doctor/DoctorConsultationsPage.tsx";
import DoctorPatientFolderPage from "./pages/doctor/DoctorPatientFolderPage.tsx";
import DoctorSettingsPage from "./pages/doctor/DoctorSettingsPage.tsx";
import DoctorVerifyPage from "./pages/doctor/DoctorVerifyPage.tsx";
import MyPatientsPage from "./pages/doctor/MyPatientsPage.tsx";
import FamilyPage from "./pages/patient/FamilyPage.tsx";
import ChildMedicalFolderPage from "./pages/patient/ChildMedicalFolderPage.tsx";

const router = createBrowserRouter([
  {
    path: "/",
    element: <App />,
    errorElement: <ErrorPage />,
    children: [
      {
        index: true,
        element: <HomePage />,
      },
      {
        path: "doctors",
        element: <DoctorProfileLayout />,
        children: [
          { index: true, element: <FindDoctor /> },
          { path: ":doctorId", element: <DoctorProfile /> },
        ],
      },
      {
        path: "register",
        element: <RegisterPage />,
      },
      {
        path: "terms-of-service",
        element: <TermsOfService />,
      },
      {
        path: "privacy-policy",
        element: <PrivacyPolicy />,
      },
      {
        path: "cookie-policy",
        element: <Navigate to="/privacy-policy#cookies" replace />,
      },
      {
        path: "complete-profile",
        element: (
          <ProtectedRoute
            allowedRoles={["PATIENT", "DOCTOR", "DOCTOR_APPLICANT"]}
            requireProfileCompleted={false}
          >
            <ProfileCompletionLayout />
          </ProtectedRoute>
        ),
      },
      {
        path: "patient",
        element: (
          <ProtectedRoute allowedRole="PATIENT">
            <PatientView />
          </ProtectedRoute>
        ),
        children: [
          {
            index: true,
            element: <Navigate to="dashboard" replace />,
          },
          {
            path: "dashboard",
            element: <PatientDashboard />,
          },
          {
            path: "profile",
            element: <ProfilePage />,
          },
          {
            path: "folder",
            element: <PatientMedicalFolder />,
          },
          {
            path: "medical-folder/consultations/:consultationId",
            element: <ConsultationDetails />,
          },
          {
            path: "my-doctors",
            element: <MyDoctors />,
          },
          {
            path: "reservations",
            element: <></>,
          },
          {
            path: "search",
            element: <FindDoctor />,
          },
          {
            path: "family",
            element: <FamilyPage />,
          },
          {
            path: "family/:childId/folder",
            element: <ChildMedicalFolderPage />,
          },
          {
            path: "chat",
            element: <ChatPage />,
          },
          {
            path: "ai",
            element: <AiAssistantPage />,
          },
        ],
      },
      {
        path: "admin",
        element: (
          <ProtectedRoute allowedRole="ADMIN" requireProfileCompleted={false}>
            <AdminView />
          </ProtectedRoute>
        ),
        children: [
          { index: true, element: <Navigate to="dashboard" replace /> },
          { path: "dashboard", element: <AdminDashboard /> },
          { path: "users/:id?", element: <AdminUsers /> },
          { path: "family/:id?", element: <FamilyRequests /> },
          { path: "verification/:id?", element: <DoctorVerification /> },
          {
            path: "verification/doctors/:doctorId",
            element: <DoctorVerification />,
          },
        ],
      },
      {
        path: "doctor",
        element: (
          <ProtectedRoute allowedRole="DOCTOR">
            <DoctorView />
          </ProtectedRoute>
        ),
        children: [
          {
            index: true,
            element: <Navigate to="dashboard" replace />,
          },
          {
            path: "dashboard",
            element: <></>,
          },
          {
            path: "profile",
            element: <ProfilePage />,
          },
          {
            path: "patients",
            element: <MyPatientsPage />,
          },
          {
            path: "patients/:patientId/folder",
            element: <DoctorPatientFolderPage />,
          },
          {
            path: "appointments",
            element: <DoctorAppointmentsPage />,
          },
          {
            path: "consultations",
            element: <DoctorConsultationsPage />,
          },
          {
            path: "ai",
            element: <DoctorAiPage />,
          },
          {
            path: "chat",
            element: <ChatPage />,
          },
          {
            path: "settings",
            element: <DoctorSettingsPage />,
          },
        ],
      },
      {
        path: "doctor/verify",
        element: (
          <ProtectedRoute allowedRole="DOCTOR_APPLICANT">
            <DoctorApplicantView />
          </ProtectedRoute>
        ),
        children: [
          {
            index: true,
            element: <DoctorVerifyPage />,
          },
          {
            path: "profile",
            element: <ProfilePage />,
          },
        ],
      },
      {
        path: "doctor/consultations/:consultationId",
        element: (
          <ProtectedRoute allowedRole="DOCTOR">
            <DoctorConsultationRoute />
          </ProtectedRoute>
        ),
      },
      {
        path: "*",
        element: <NotFound />,
      },
    ],
  },
]);

if (window.kcContext) {
  createRoot(document.getElementById("root")!).render(
    <StrictMode>
      <KcPage kcContext={window.kcContext} />
    </StrictMode>,
  );
} else {
  createRoot(document.getElementById("root")!).render(
    <StrictMode>
      <RouterProvider router={router} />
    </StrictMode>,
  );
}
