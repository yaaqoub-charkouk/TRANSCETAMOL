import { Loader2Icon } from "lucide-react";
import logo from "../../assets/svg/logo.svg";

export default function Loader() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center gap-12">
      <img src={logo} alt="Transcetamol Homepage" className="h-24 w-auto" />
      <div className="flex flex-col items-center gap-6 md:flex-row">
        <Loader2Icon className="text-primary h-10 w-10 animate-spin" />
        <h1 className="font-heading text-ink text-3xl font-bold">
          Loading secure environment...
        </h1>
      </div>
    </div>
  );
}
