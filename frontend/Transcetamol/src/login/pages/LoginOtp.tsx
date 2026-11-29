import { useState } from "react";
import type { PageProps } from "keycloakify/login/pages/PageProps";
import type { KcContext } from "../KcContext";
import type { I18n } from "../i18n";
import { KeyRound } from "lucide-react";
import Input from "../../components/ui/Input";
import Button from "../../components/ui/Button";

export type LoginOtpProps = PageProps<
  Extract<KcContext, { pageId: "login-otp.ftl" }>,
  I18n
>;

export default function LoginOtp(props: LoginOtpProps) {
  const { kcContext, i18n, doUseDefaultCss, Template, classes } = props;
  const { msgStr, msg } = i18n;
  const { url, otpLogin, messagesPerField } = kcContext;

  const { userOtpCredentials, selectedCredentialId } = otpLogin;

  const [selectedId, setSelectedId] = useState(
    selectedCredentialId ?? userOtpCredentials[0]?.id ?? "",
  );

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
          <KeyRound className="h-8 w-8" />
        </div>

        <h2 className="font-heading text-ink mb-2 text-2xl font-bold">
          {msg("doLogIn")}
        </h2>

        <p className="text-ink/70 mb-6 text-sm leading-relaxed">
          Enter the 6-digit code from your authenticator app.
        </p>

        {userOtpCredentials.length > 1 && (
          <div className="mb-4 flex w-full flex-wrap gap-2">
            {userOtpCredentials.map((cred) => (
              <button
                key={cred.id}
                type="button"
                onClick={() => setSelectedId(cred.id)}
                className={`rounded-lg border px-3 py-1.5 text-sm font-medium transition-colors ${
                  selectedId === cred.id
                    ? "border-primary bg-primary/10 text-primary"
                    : "border-slate-200 text-slate-500 hover:border-slate-300"
                }`}
              >
                {cred.userLabel || cred.id}
              </button>
            ))}
          </div>
        )}

        <form
          action={url.loginAction}
          method="post"
          className="flex w-full flex-col gap-5"
        >
          <input type="hidden" name="selectedCredentialId" value={selectedId} />

          <Input
            label={msgStr("loginOtpOneTime")}
            name="otp"
            type="text"
            autoComplete="one-time-code"
            inputMode="numeric"
            maxLength={6}
            autoFocus
            error={messagesPerField.getFirstError("totp")}
            aria-invalid={messagesPerField.existsError("totp")}
          />

          <Button type="submit" variant="primary" className="w-full py-3.5">
            {msgStr("doLogIn")}
          </Button>
        </form>
      </div>
    </Template>
  );
}
