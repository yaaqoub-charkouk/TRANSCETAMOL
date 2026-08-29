import type { KcContext } from "../login/KcContext";
import Input from "./ui/Input";
import Button from "./ui/Button";
import z from "zod";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useRef } from "react";

interface LoginFormProps {
  kcContext: Extract<KcContext, { pageId: "login.ftl" }>;
}

const LoginSchema = z.object({
  username: z.string().min(1, "Email address is required"),
  password: z.string().min(1, "Password is required"),
});

type LoginInput = z.infer<typeof LoginSchema>;

export default function LoginForm({ kcContext }: LoginFormProps) {
  const { url, messagesPerField } = kcContext;
  const formRef = useRef<HTMLFormElement>(null);

  const registrationUrl = import.meta.env.VITE_APP_URL + "/register";
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<LoginInput>({ resolver: zodResolver(LoginSchema) });

  const onSubmit = () => {
    formRef.current?.submit();
  };

  return (
    <>
      <div className="mb-8 flex flex-col items-center text-center">
        <h2 className="font-heading text-ink mb-2 text-2xl font-bold">
          Welcome back
        </h2>
        <p className="text-ink/60 text-sm">Log in to your account</p>
      </div>
      <form
        ref={formRef}
        onSubmit={handleSubmit(onSubmit)}
        className="flex flex-col gap-5"
        method="POST"
        action={url.loginAction}
      >
        <Input
          label="Email address"
          type="email"
          {...register("username")}
          error={
            errors.username?.message ||
            messagesPerField.getFirstError("username", "password")
          }
        />
        <Input
          label="Password"
          type="password"
          {...register("password")}
          error={
            errors.password?.message ||
            messagesPerField.getFirstError("username", "password")
          }
        />
        <div className="mt-1 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <input
              type="checkbox"
              id="rememberMe"
              name="rememberMe"
              className="accent-primary"
            />
            <label htmlFor="rememberMe" className="text-ink/60 text-sm">
              Remember me
            </label>
          </div>
          <a
            href={url.loginResetCredentialsUrl}
            className="text-primary text-sm font-bold hover:underline"
          >
            Forgot your password?
          </a>
        </div>
        <Button type="submit" variant="primary" className="mt-4 w-full py-3.5">
          Login
        </Button>
        <p className="text-ink/60 mt-4 text-center text-sm">
          Don&apos;t have an account?{" "}
          <a
            href={registrationUrl}
            className="text-primary text-sm font-bold underline"
          >
            Register
          </a>
        </p>
      </form>
    </>
  );
}
