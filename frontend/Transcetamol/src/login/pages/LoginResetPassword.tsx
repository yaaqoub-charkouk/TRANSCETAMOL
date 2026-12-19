import type { PageProps } from "keycloakify/login/pages/PageProps";
import type { KcContext } from "../KcContext";
import type { I18n } from "../i18n";
import { LockKeyholeIcon } from "lucide-react";
import Input from "../../components/ui/Input";
import Button from "../../components/ui/Button";
import { z } from "zod";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import Template from "../Template";

export type LoginResetPasswordProps = PageProps<
  Extract<KcContext, { pageId: "login-reset-password.ftl" }>,
  I18n
>;

const ResetPasswordSchema = z.object({
  username: z
    .string()
    .min(1, "Email address is required")
    .email("Please enter a valid email address"),
});

type ResetPasswordInput = z.infer<typeof ResetPasswordSchema>;

export default function LoginResetPassword(props: LoginResetPasswordProps) {
  const { kcContext, i18n, doUseDefaultCss, classes } = props;
  const { msg } = i18n;
  const { url, auth, message } = kcContext;

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<ResetPasswordInput>({
    resolver: zodResolver(ResetPasswordSchema),
    defaultValues: {
      username: auth.attemptedUsername ?? "",
    },
  });

  const onSubmit = (
    _data: ResetPasswordInput,
    event?: React.BaseSyntheticEvent,
  ) => {
    event?.target.submit();
  };

  return (
    <Template
      kcContext={kcContext}
      i18n={i18n}
      doUseDefaultCss={doUseDefaultCss}
      classes={classes}
      headerNode={null}
    >
      {/* <section className="bg-canvas flex min-h-screen w-full items-center justify-center p-6">
        <article className="w-full max-w-md rounded-3xl bg-white p-8 shadow-sm sm:p-10"> */}
      <div className="mb-8 flex flex-col items-center text-center">
        <div className="bg-primary/10 text-primary mb-6 flex h-16 w-16 items-center justify-center rounded-full">
          <LockKeyholeIcon className="h-8 w-8" />
        </div>

        <h2 className="font-heading text-ink mb-2 text-2xl font-bold">
          Reset your password
        </h2>

        <p className="text-ink/70 mb-6 text-sm leading-relaxed">
          Enter your email address and we&apos;ll send you a link to reset your
          password.
        </p>

        <form
          onSubmit={handleSubmit(onSubmit)}
          action={url.loginAction}
          method="post"
          className="w-full"
        >
          {message && (
            <p
              className={`mb-4 text-sm ${message.type === "error" ? "text-red-500" : "text-primary"}`}
            >
              {message.summary}
            </p>
          )}
          <Input
            label="Email address"
            type="email"
            autoFocus
            {...register("username")}
            error={errors.username?.message}
            aria-invalid={!!errors.username}
            aria-describedby={
              errors.username?.message
                ? `${errors.username?.message}`
                : undefined
            }
          />
          <Button
            type="submit"
            variant="primary"
            className="mt-4 w-full py-3.5"
          >
            {msg("doSubmit")}
          </Button>
          <a
            href={url.loginUrl}
            className="text-primary mt-4 block text-sm underline transition-all hover:opacity-80"
          >
            {msg("backToLogin")}
          </a>
        </form>
      </div>
      {/* </article>
      </section> */}
    </Template>
  );
}
