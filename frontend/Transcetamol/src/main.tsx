import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { createBrowserRouter, RouterProvider } from "react-router";
import "./index.css";
import App from "./App.tsx";
import HomePage from "./pages/Home.tsx";
import DoctorView from "./features/doctor/DoctorView.tsx";
import PatientView from "./features/patient/PatientView.tsx";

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
