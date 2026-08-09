import { ArrowRight } from "lucide-react";
import Button from "../ui/Button";
import { Link } from "react-router";

export default function CtaSection() {
  return (
    <section className="w-full bg-white py-16 lg:py-24">
      <div className="bg-primary relative mx-auto mb-6 flex max-w-7xl flex-col items-center justify-center overflow-hidden rounded-4xl px-6 py-20 lg:px-8">
        <div className="pointer-events-none absolute inset-0 glow-bl"></div>
        <h2 className="font-heading mb-6 text-4xl font-bold text-white sm:text-5xl">
          Ready to take charge of your health?
        </h2>
        <p className="mb-12 text-xl text-white/60">
          Join thousands of patients and doctors already on Transcetamol.
        </p>
        <div className="flex w-full flex-col items-center justify-center gap-4 sm:flex-row">
          <Link to={"/register"}>
            <Button variant="secondary" size="lg">
              Create account
            </Button>
          </Link>
          <Link to={"/login"}>
            <Button size="lg" className="gap-4 border-2 border-white/35">
              Find a Doctor
              <ArrowRight className="h-4 w-4" />
            </Button>
          </Link>
        </div>
      </div>
    </section>
  );
}
