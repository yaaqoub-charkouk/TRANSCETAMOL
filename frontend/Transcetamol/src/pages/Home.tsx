import HeroSection from "../components/homepage/HeroSection.tsx";
import PublicNavbar from "../components/navigation/PublicNavbar.tsx";



export default function HomePage()
{
    return (
        <div className="min-h-screen bg-[#e8ebe6] text-[#0e0f0c]">
            <PublicNavbar />
            <main>
                <HeroSection />
            </main>
        </div>
    );
}