import type { PageProps } from "keycloakify/login/pages/PageProps";
import type { KcContext } from "../KcContext";
import type { I18n } from "../i18n";
import { CircleAlert, CircleCheck } from "lucide-react";

export type LoginInfoProps = PageProps<
  Extract<KcContext, { pageId: "info.ftl" }>,
  I18n
>;


export default function LoginInfo(props: LoginInfoProps) {
  const { kcContext, i18n } = props;
  const { msg } = i18n;
  const { message, messageHeader, pageRedirectUri } = kcContext;

  const isSuccess = message?.type === "success" || message?.type === "info";

  return (
    <section className="bg-canvas flex min-h-screen w-full items-center justify-center p-6">
      <article className="w-full max-w-md rounded-3xl bg-white p-8 shadow-sm sm:p-10">
        <div className="flex flex-col items-center text-center">
          <div
            className={`mb-6 flex h-16 w-16 items-center justify-center rounded-full ${
              isSuccess
                ? "bg-primary/10 text-primary"
                : "bg-amber-50 text-amber-500"
            }`}
          >
            {isSuccess ? (
              <CircleCheck className="stroke-primary h-8 w-8" />
            ) : (
              <CircleAlert className="h-8 w-8 stroke-red-500" />
            )}
          </div>

          <h2 className="font-heading text-ink mb-2 text-2xl font-bold">
            {messageHeader ?? (isSuccess ? "All done!" : "Attention!")}
          </h2>

          {message && (
            <p
              className="text-ink/70 mb-2 text-sm leading-relaxed"
              dangerouslySetInnerHTML={{ __html: message.summary }}
            />
          )}

          {pageRedirectUri && (
            <a
              href={pageRedirectUri}
              className="bg-primary mt-4 inline-flex w-full items-center justify-center rounded-full py-3.5 font-semibold text-white transition-colors hover:brightness-95"
            >
              {msg("backToApplication")}
            </a>
          )}
        </div>
      </article>
    </section>
  );
}
