import type { PageProps } from "keycloakify/login/pages/PageProps";
import type { KcContext } from "../KcContext";
import type { I18n } from "../i18n";
import { Mail } from "lucide-react";

export type LoginVerifyEmailProps = PageProps<
  Extract<KcContext, { pageId: "login-verify-email.ftl" }>,
  I18n
>;

export default function LoginVerifyEmail(props: LoginVerifyEmailProps) {
  const { kcContext, i18n } = props;
  const { msg } = i18n;
  const { url, user, message } = kcContext;

  return (
    <section className="bg-canvas flex min-h-screen w-full items-center justify-center p-6">
      <article className="w-full max-w-md rounded-3xl bg-white p-8 shadow-sm sm:p-10">
        <div className="flex flex-col items-center text-center">
          <div className="bg-primary/10 text-primary mb-6 flex h-16 w-16 items-center justify-center rounded-full">
            <Mail className="h-8 w-8" />
          </div>

          <h2 className="font-heading text-ink mb-2 text-2xl font-bold">
            Verify your email
          </h2>

          {message && (
            <p
              className={`mb-4 text-sm font-medium ${
                message.type === "error" ? "text-red-500" : "text-primary"
              }`}
            >
              {message.summary}
            </p>
          )}

          <p className="text-ink/70 mb-6 text-sm leading-relaxed">
            {msg("emailVerifyInstruction1", user?.email ?? "")}
          </p>

          <p className="text-ink/60 mb-6 text-sm leading-relaxed">
            {msg("emailVerifyInstruction2")}{" "}
            <a
              href={url.loginAction}
              className="text-primary font-bold hover:underline"
            >
              {msg("doClickHere")}
            </a>{" "}
            {msg("emailVerifyInstruction3")}
          </p>
        </div>
      </article>
    </section>
  );
}
