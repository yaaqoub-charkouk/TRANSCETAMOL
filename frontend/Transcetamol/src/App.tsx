import { Outlet, ScrollRestoration } from "react-router";
import ScrollToHash from "./utils/ScrollToHash.tsx";
import { AuthProvider } from "./context/AuthProvider.tsx";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { ToastContainer } from "react-toastify";
import "react-toastify/dist/ReactToastify.css";

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 5 * 60 * 1000, // 5 min
      retry: false,
    },
  },
});

export default function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <AuthProvider>
        <ScrollRestoration />
        <ScrollToHash />
        <Outlet />
        <ToastContainer
          position="bottom-right"
          autoClose={3000}
          pauseOnHover
          closeOnClick
          draggable
        />
      </AuthProvider>
    </QueryClientProvider>
  );
}
