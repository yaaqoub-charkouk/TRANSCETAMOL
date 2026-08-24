import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { createBrowserRouter, RouterProvider, Navigate } from "react-router";
import "./index.css";
import App from "./App.tsx";
import HomePage from "./pages/Home.tsx";
import DoctorView from "./features/doctor/DoctorView.tsx";
import PatientView from "./features/patient/PatientView.tsx";
import PatientDashboard from "./pages/patient/PatientDashboard.tsx";

const router = createBrowserRouter([
  {
    path: "/",
    element: <App />,
    children: [
      {
        path: "/",
        element: <HomePage />,
      },
    ],
  },
  {
    path: "/patient",
    element: <PatientView />,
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
        path: "folder",
        element: <></>,
      },
      {
        path: "prescriptions",
        element: <></>,
      },
      {
        path: "allergies",
        element: <></>,
      },
      {
        path: "documents",
        element: <></>,
      },
      {
        path: "reservations",
        element: <></>,
      },
      {
        path: "search",
        element: <></>,
      },
      {
        path: "family",
        element: <></>,
      },
      {
        path: "chat",
        element: <></>,
      },
      {
        path: "ai",
        element: <></>,
      },
    ],
  },
  {
    path: "/doctor",
    element: <DoctorView />,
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
        path: "patients",
        element: <></>,
      },
      {
        path: "appointments",
        element: <></>,
      },
      {
        path: "records",
        element: <></>,
      },
      {
        path: "prescriptions",
        element: <></>,
      },
      {
        path: "ai",
        element: <></>,
      },
      {
        path: "chat",
        element: <></>,
      },
      {
        path: "verify",
        element: <></>,
      },
      {
        path: "settings",
        element: <></>,
      },
    ],
  },
  {
    path: "/doctor",
    element: <DoctorView />,
  },
]);
createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <RouterProvider router={router} />
  </StrictMode>,
);
