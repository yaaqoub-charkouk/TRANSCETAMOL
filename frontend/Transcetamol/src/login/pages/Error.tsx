import type { PageProps } from "keycloakify/login/pages/PageProps";
import type { KcContext } from "../KcContext";
import { kcSanitize } from "keycloakify/lib/kcSanitize";
import type { I18n } from "../i18n";
import { CircleAlert } from "lucide-react";
import Template from "../Template";

export type LoginErrorProps = PageProps<
  Extract<KcContext, { pageId: "error.ftl" }>,
  I18n
>;

export default function LoginError(props: LoginErrorProps) {
  const { kcContext, i18n, classes, doUseDefaultCss } = props;
  const { msg } = i18n;
  const { message, client, skipLink } = kcContext;

  return (
    <Template
      kcContext={kcContext}
      i18n={i18n}
      doUseDefaultCss={doUseDefaultCss}
      classes={classes}
      headerNode={null}
    >
      <div className="mb-8 flex flex-col items-center text-center">
        <div className="mb-6 flex h-16 w-16 items-center justify-center rounded-full bg-red-50 text-red-500">
          <CircleAlert className="h-8 w-8 stroke-red-500" />
        </div>

        <h2 className="font-heading text-ink mb-2 text-2xl font-bold">
          {msg("errorTitle")}
        </h2>

        {message && (
          <p
            className="text-ink/70 mb-6 text-sm leading-relaxed"
            dangerouslySetInnerHTML={{ __html: kcSanitize(message.summary) }}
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
    </Template>
  );
}
