import type { PageProps } from "keycloakify/login/pages/PageProps";
import type { KcContext } from "../KcContext";
import type { I18n } from "../i18n";
import { CircleCheck, CircleX, LockKeyholeIcon } from "lucide-react";
import Input from "../../components/ui/Input";
import Button from "../../components/ui/Button";
import {
  UpdatePasswordSchema,
  PASSWORD_RULES,
  type UpdatePasswordInput,
} from "../../utils/passwordUpdateSchema";
import { useForm, useWatch } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";

import Template from "../Template";

export type LoginUpdatePasswordProps = PageProps<
  Extract<KcContext, { pageId: "login-update-password.ftl" }>,
  I18n
>;

export default function LoginUpdatePassword(props: LoginUpdatePasswordProps) {
  const { kcContext, i18n, classes, doUseDefaultCss } = props;
  const { msg } = i18n;
  const { url, messagesPerField } = kcContext;
  const {
    register,
    handleSubmit,
    control,
    formState: { errors },
  } = useForm<UpdatePasswordInput>({
    resolver: zodResolver(UpdatePasswordSchema),
    mode: "onChange",
  });

  const passwordValue = useWatch({
    control,
    name: "password-new",
    defaultValue: "",
  });

  const onSubmit = (
    _data: UpdatePasswordInput,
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
      <div className="mb-8 flex flex-col items-center text-center">
        <div className="bg-primary/10 text-primary mb-6 flex h-16 w-16 items-center justify-center rounded-full">
          <LockKeyholeIcon className="h-8 w-8" />
        </div>

        <h2 className="font-heading text-ink mb-2 text-2xl font-bold">
          {msg("updatePasswordTitle")}
        </h2>

        <p className="text-ink/70 mb-6 text-sm leading-relaxed">
          {msg("resetPasswordMessage")}
        </p>

        <form
          onSubmit={handleSubmit(onSubmit)}
          action={url.loginAction}
          method="post"
          className="flex w-full flex-col gap-5"
        >
          <Input
            label="New password"
            type="password"
            autoComplete="new-password"
            {...register("password-new")}
            error={
              errors["password-new"]?.message ||
              messagesPerField.getFirstError("password-new", "password-confirm")
            }
            aria-invalid={
              !!errors["password-new"] ||
              !!messagesPerField.getFirstError(
                "password-new",
                "password-confirm",
              )
            }
            aria-describedby={
              errors["password-new"]?.message
                ? `${errors["password-new"]?.message}`
                : messagesPerField.getFirstError(
                      "password-new",
                      "password-confirm",
                    )
                  ? `${messagesPerField.getFirstError("password-new", "password-confirm")}`
                  : undefined
            }
          />

          <Input
            label="Confirm Password"
            type="password"
            autoComplete="new-password"
            {...register("password-confirm")}
            error={
              errors["password-confirm"]?.message ||
              messagesPerField.getFirstError("password-new", "password-confirm")
            }
            aria-invalid={
              !!errors["password-confirm"] ||
              !!messagesPerField.getFirstError(
                "password-new",
                "password-confirm",
              )
            }
            aria-describedby={
              errors["password-confirm"]?.message
                ? `${errors["password-confirm"]?.message}`
                : messagesPerField.getFirstError(
                      "password-new",
                      "password-confirm",
                    )
                  ? `${messagesPerField.getFirstError("password-new", "password-confirm")}`
                  : undefined
            }
          />

          <ul className="flex flex-col gap-1.5 rounded-xl bg-slate-50 px-4 py-3 text-start">
            {PASSWORD_RULES.map((rule) => {
              const passed = rule.test(passwordValue);
              return (
                <li
                  key={rule.label}
                  className={`flex items-center gap-2 text-xs font-medium transition-colors ${
                    passed ? "text-primary" : "text-slate-400"
                  }`}
                >
                  {passed ? (
                    <CircleCheck className="stroke-primary h-3.5 w-3.5 shrink-0" />
                  ) : (
                    <CircleX className="h-3.5 w-3.5 shrink-0 stroke-red-500" />
                  )}
                  {rule.label}
                </li>
              );
            })}
          </ul>

          <Button type="submit" variant="primary" className="w-full py-3.5">
            {msg("doSubmit")}
          </Button>

          <a
            href={url.loginUrl}
            className="text-primary block text-sm underline transition-all hover:opacity-80"
          >
            {msg("backToLogin")}
          </a>
        </form>
      </div>
    </Template>
  );
}
