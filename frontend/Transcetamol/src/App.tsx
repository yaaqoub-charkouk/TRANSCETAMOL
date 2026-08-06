import { Routes, Route } from "react-router";
import HomePage from "./pages/Home.tsx";
import ScrollToHash from "./utils/ScrollToHash.tsx";

export default function App() {
  return (
    <>
      <ScrollToHash />
      <Routes>
        <Route path="/" element={<HomePage />} />
        {/* //For the other routes */}
        {/* <Route path='*' element={<NotFound />} */}
      </Routes>
    </>
  );
}
