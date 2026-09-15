import type { PageProps } from "keycloakify/login/pages/PageProps";
import type { KcContext } from "../KcContext";
import type { I18n } from "../i18n";
import { CircleAlert } from "lucide-react";

export type LoginErrorProps = PageProps<
  Extract<KcContext, { pageId: "error.ftl" }>,
  I18n
>;

export default function LoginError(props: LoginErrorProps) {
  const { kcContext, i18n } = props;
  const { msg } = i18n;
  const { message, client, skipLink } = kcContext;

  return (
    <section className="bg-canvas flex min-h-screen w-full items-center justify-center p-6">
      <article className="w-full max-w-md rounded-3xl bg-white p-8 shadow-sm sm:p-10">
        <div className="flex flex-col items-center text-center">
          <div className="mb-6 flex h-16 w-16 items-center justify-center rounded-full bg-red-50 text-red-500">
            <CircleAlert className="h-8 w-8 stroke-red-500" />
          </div>

          <h2 className="font-heading text-ink mb-2 text-2xl font-bold">
            {msg("errorTitle")}
          </h2>

          {message && (
            <p
              className="text-ink/70 mb-6 text-sm leading-relaxed"
              dangerouslySetInnerHTML={{ __html: message.summary }}
            />
          )}

          {!skipLink && client && client.baseUrl && (
            <a
              href={client.baseUrl}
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
