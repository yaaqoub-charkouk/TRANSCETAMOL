import type { PageProps } from "keycloakify/login/pages/PageProps";
import type { KcContext } from "../KcContext";
import type { I18n } from "../i18n";
import { ShieldCheck } from "lucide-react";
import Input from "../../components/ui/Input";
import Button from "../../components/ui/Button";

export type LoginConfigTotpProps = PageProps<
  Extract<KcContext, { pageId: "login-config-totp.ftl" }>,
  I18n
>;

export default function LoginConfigTotp(props: LoginConfigTotpProps) {
  const { kcContext, i18n, doUseDefaultCss, Template, classes } = props;
  const { msg, msgStr } = i18n;
  const { url, isAppInitiatedAction, totp, messagesPerField } = kcContext;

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
          <ShieldCheck className="h-8 w-8" />
        </div>

        <h2 className="font-heading text-ink mb-2 text-2xl font-bold">
          {msg("loginTotpTitle")}
        </h2>

        <p className="text-ink/70 mb-6 text-sm leading-relaxed">
          Scan the QR code below with your authenticator app, then enter the
          6-digit code to complete setup.
        </p>

        <div className="mb-6 rounded-2xl border border-slate-100 bg-slate-50 p-6">
          <img
            src={`data:image/png;base64,${totp.totpSecretQrCode}`}
            alt="Scan this QR code with your authenticator app"
            className="mx-auto h-48 w-48"
          />
        </div>

        <details className="mb-6 w-full text-left">
          <summary className="cursor-pointer text-sm font-medium text-slate-500 hover:text-slate-700">
            Can't scan the code?
          </summary>
          <div className="mt-3 rounded-xl bg-slate-50 px-4 py-3">
            <p className="mb-1 text-xs text-slate-400">
              Enter this key manually:
            </p>
            <code className="text-primary text-sm font-semibold break-all">
              {totp.totpSecretEncoded}
            </code>
          </div>
        </details>

        <form
          action={url.loginAction}
          method="post"
          className="flex w-full flex-col gap-5"
        >
          <input type="hidden" name="totpSecret" value={totp.totpSecret} />

          <Input
            label={msgStr("authenticatorCode")}
            name="totp"
            type="text"
            autoComplete="one-time-code"
            inputMode="numeric"
            maxLength={6}
            autoFocus
            error={messagesPerField.getFirstError("totp")}
            aria-invalid={messagesPerField.existsError("totp")}
          />

          {totp.otpCredentials.length >= 1 && (
            <Input
              label={msgStr("loginTotpDeviceName")}
              name="userLabel"
              type="text"
              autoComplete="off"
            />
          )}

          <Button type="submit" variant="primary" className="w-full py-3.5">
            {msgStr("doSubmit")}
          </Button>

          {isAppInitiatedAction && (
            <button
              type="submit"
              name="cancel-aia"
              value="true"
              className="text-primary block text-sm underline transition-all hover:opacity-80"
            >
              {msg("doCancel")}
            </button>
          )}
        </form>

        {totp.supportedApplications.length > 0 && (
          <p className="mt-6 text-xs text-slate-400">
            Supported apps:{" "}
            {totp.supportedApplications
              .map((key) => msgStr(key as Parameters<typeof msgStr>[0]))
              .join(", ")}
          </p>
        )}
      </div>
    </Template>
  );
}
