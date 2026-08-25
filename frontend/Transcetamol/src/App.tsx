import { Outlet, ScrollRestoration } from "react-router";
import ScrollToHash from "./utils/ScrollToHash.tsx";
import { AuthProvider } from "./context/AuthProvider.tsx";

export default function App() {
  return (
    <AuthProvider>
      <ScrollRestoration />
      <ScrollToHash />
      <Outlet />
    </AuthProvider>
  );
}
