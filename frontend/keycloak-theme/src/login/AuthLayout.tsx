import React from "react";
import logo from "../assets/logo.svg";
import { Activity, BadgeCheck, Shield } from "lucide-react";
import Button from "../components/ui/Button";
import type { KcContext } from "./KcContext";
import { useAuthRole } from "./AuthRoleContext";

import authDefaultBg from "../../public/images/auth-default.jpg";
import patientBg from "../../public/images/patient-bg.png";
import doctorBg from "../../public/images/doctor-bg.jpg";
import secretaryBg from "../../public/images/secretary-bg.png";

export default function AuthLayout({
  children,
  kcContext,
}: {
  children: React.ReactNode;
  kcContext?: KcContext;
}) {
  const url = kcContext?.url;
  const pageId = kcContext?.pageId;
  const registrationUrl =
    url && "registrationUrl" in url ? url.registrationUrl : "#";
  const loginUrl = url?.loginUrl ?? "#";

  const { activeRole } = useAuthRole();
  const heroContent = {
    login: {
      title: "Healthcare that feels human again.",
      description:
        "Transcetamol connects you with verified doctors, manages your complete medical history, and provides AI-powered health insights.",
      stats: [
        { label: "Patients", value: "1,200+" },
        { label: "Doctors", value: "48" },
        { label: "Satisfaction", value: "98%" },
      ],
      bgImage: `url(${authDefaultBg})`,
    },
    patient: {
      title: "Take control of your health journey.",
      description:
        "Join thousands of patients seamlessly managing appointments, accessing medical records, and communicating with their care team.",
      stats: [
        { label: "Patients", value: "1,200+" },
        { label: "Bookings", value: "15k+" },
        { label: "Satisfaction", value: "98%" },
      ],
      bgImage: `url(${patientBg})`,
    },
    doctor: {
      title: "Focus on care, not paperwork.",
      description:
        "Join leading practitioners using AI to streamline patient management, access intelligent insights, and improve clinical outcomes.",
      stats: [
        { label: "Verified Doctors", value: "48" },
        { label: "Time Saved", value: "12hrs/wk" },
        { label: "Accuracy", value: "99%" },
      ],
      bgImage: `url(${doctorBg})`,
    },
    secretary: {
      title: "Master the front desk.",
      description:
        "Streamline scheduling, handle patient communications, and keep the practice running flawlessly with powerful organizational tools.",
      stats: [
        { label: "Schedules", value: "500+" },
        { label: "Efficiency", value: "+40%" },
        { label: "Errors", value: "-80%" },
      ],
      bgImage: `url(${secretaryBg})`,
    },
  };
  const isRegister = pageId === "register.ftl";
  const content = isRegister ? heroContent[activeRole] : heroContent.login;

  return (
    <section className="flex min-h-screen w-full font-sans">
      <article
        className="bg-primary/85 hidden w-1/2 flex-col justify-between bg-cover bg-center bg-no-repeat p-12 text-white lg:flex"
        style={{
          backgroundImage: `linear-gradient(to bottom right, rgba(11, 178, 154, 0.9), rgba(64, 145, 128, 0.8)), ${content.bgImage}`,
        }}
      >
        <a href="/" className="flex items-center gap-2">
          <img
            src={logo}
            alt="Transcetamol Logo"
            className="h-8 w-auto rounded-full"
          />
        </a>
        <div className="relative z-10 max-w-lg">
          <span className="rounded-full bg-white/20 px-3 py-1.5 text-xs font-medium">
            AI-Powered Healthcare
          </span>
          <h1 className="font-heading mt-6 mb-6 text-4xl leading-tight font-bold lg:text-5xl">
            {content.title}
          </h1>
          <p className="mb-10 text-lg leading-relaxed text-white/80">
            {content.description}
          </p>
          {!isRegister && (
            <ul className="space-y-5 text-sm font-medium">
              <li className="flex items-center gap-3">
                <Shield className="h-5 w-5 opacity-80" />
                Private by design - HIPAA compliant
              </li>
              <li className="flex items-center gap-3">
                <BadgeCheck className="h-5 w-5 opacity-80" />
                Verified doctors only
              </li>
              <li className="flex items-center gap-3">
                <Activity className="h-5 w-5 opacity-80" />
                AI-powered health insights 24/7
              </li>
            </ul>
          )}
        </div>
        <div className="flex items-end justify-between gap-8 border-t-2 border-white/40 pt-8">
          {content.stats.map((stat, index) => (
            <div key={index}>
              <h4 className="font-heading text-2xl font-bold">{stat.value}</h4>
              <p className="text-white/60">{stat.label}</p>
            </div>
          ))}
          <p className="text-xs text-white/40">
            © {new Date().getFullYear()} Transcetamol. All rights reserved.
          </p>
        </div>
      </article>
      <article className="bg-canvas flex w-full flex-col items-center justify-center p-6 lg:w-1/2">
        <div className="mb-8 flex w-full max-w-md rounded-full bg-white p-1.5 shadow-sm">
          <a href={registrationUrl} className="w-full">
            <Button
              variant={isRegister ? "primary" : "secondary"}
              size="md"
              className="w-full justify-center"
            >
              Signup
            </Button>
          </a>
          <a href={loginUrl} className="w-full">
            <Button
              variant={!isRegister ? "primary" : "secondary"}
              size="md"
              className="w-full justify-center"
            >
              Login
            </Button>
          </a>
        </div>
        <div className="w-full max-w-md rounded-3xl bg-white p-8 shadow-sm sm:p-10">
          <img className="mx-auto mb-4 h-14 w-auto" src={logo} alt="logo" />
          {children}
        </div>
      </article>
    </section>
  );
}
