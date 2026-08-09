import { Outlet, ScrollRestoration } from "react-router";
import ScrollToHash from "./utils/ScrollToHash.tsx";

export default function App() {
  return (
    <>
      <ScrollRestoration />
      <ScrollToHash />
      <Outlet />
    </>
  );
}
