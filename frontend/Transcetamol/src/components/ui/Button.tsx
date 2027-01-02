import React from "react";

export interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?:
    | "primary"
    | "secondary"
    | "ghost"
    | "outline"
    | "danger"
    | "dangerSoft"
    | "dangerOutline";
  size?: "xs" | "sm" | "md" | "lg";
}

export default function Button({
  variant = "primary",
  size = "md",
  className = "",
  ...props
}: ButtonProps) {
  const baseStyles =
    "inline-flex items-center justify-center font-semibold rounded-full transition-colors cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed [&_svg]:shrink-0";
  const variantStyles = {
    primary: "bg-primary text-white hover:brightness-95",
    secondary: "bg-secondary text-primary hover:brightness-95",
    ghost: "bg-transparent text-ink hover:bg-black/5",
    outline: "border-2 border-border text-ink hover:border-primary",
    danger: "bg-red-600 text-white hover:bg-red-700",
    dangerSoft: "bg-red-50 text-red-700 hover:bg-red-100",
    dangerOutline:
      "border-2 border-red-300 text-red-700 hover:border-red-400 hover:bg-red-50",
  };
  const sizes = {
    xs: "px-2.5 py-0.5 text-xs",
    sm: "px-4 py-1.5 text-sm",
    md: "px-6 py-2.5 text-base",
    lg: "px-8 py-3 text-lg",
  };
  return (
    <button
      className={`${baseStyles} ${variantStyles[variant]} ${sizes[size]} ${className}`}
      {...props}
    >
      {props.children}
    </button>
  );
}
