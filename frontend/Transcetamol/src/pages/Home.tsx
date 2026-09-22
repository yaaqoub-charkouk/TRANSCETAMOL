import HeroSection from "../components/homepage/HeroSection.tsx";
import SpecialtiesSection from "../components/homepage/SpecialtiesSection.tsx";
import PublicNavbar from "../components/navigation/PublicNavbar.tsx";
import DoctorSection from "../components/homepage/DoctorSection.tsx";
import FeaturesSection from "../components/homepage/FeaturesSection.tsx";
import GettingStarted from "../components/homepage/GettingStarted.tsx";
import AiAssistantSection from "../components/homepage/AiAssistantSection.tsx";
import TestimonialSection from "../components/homepage/TestimonialSection.tsx";
import RolesSection from "../components/homepage/RolesSection.tsx";
import CtaSection from "../components/homepage/CtaSection.tsx";
import Footer from "../components/navigation/Footer.tsx";
import { useAuth } from "../context/AuthContext.ts";
import { useNavigate } from "react-router";

export default function HomePage() {
  const { isAuthenticated, role } = useAuth();
  const navigate = useNavigate();

  if (isAuthenticated && role) {
    navigate(`/${role.toLowerCase()}/dashboard`);
  }

  return (
    <div className="bg-canvas text-ink min-h-screen">
      <PublicNavbar />
      <main>
        <HeroSection />
        <SpecialtiesSection />
        <DoctorSection />
        <FeaturesSection />
        <GettingStarted />
        <AiAssistantSection />
        <TestimonialSection />
        <RolesSection />
        <CtaSection />
        <Footer />
      </main>
    </div>
  );
}
