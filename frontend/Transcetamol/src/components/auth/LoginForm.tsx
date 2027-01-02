import type { KcContext } from "keycloakify/login/KcContext";
import z from "zod";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import Input from "../ui/Input";
import Button from "../ui/Button";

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

  const registrationUrl = import.meta.env.VITE_APP_URL + "/register";
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<LoginInput>({ resolver: zodResolver(LoginSchema) });

  const onSubmit = (_data: LoginInput, event?: React.BaseSyntheticEvent) => {
    event?.target.submit();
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
          aria-invalid={
            !!errors.username ||
            !!messagesPerField.getFirstError("username", "password")
          }
          aria-describedby={
            errors.username?.message
              ? `${errors.username?.message}`
              : messagesPerField.getFirstError("username", "password")
                ? `${messagesPerField.getFirstError("username", "password")}`
                : undefined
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
          aria-invalid={
            !!errors.password ||
            !!messagesPerField.getFirstError("username", "password")
          }
          aria-describedby={
            errors.password?.message
              ? `${errors.password?.message}`
              : messagesPerField.getFirstError("username", "password")
                ? `${messagesPerField.getFirstError("username", "password")}`
                : undefined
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
