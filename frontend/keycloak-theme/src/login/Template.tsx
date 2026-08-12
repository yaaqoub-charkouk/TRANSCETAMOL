import type { TemplateProps } from "keycloakify/login/TemplateProps";
import type { KcContext } from "./KcContext";
import type { I18n } from "./i18n";
import AuthLayout from "./AuthLayout";

export default function Template(props: TemplateProps<KcContext, I18n>) {
  const { headerNode, children, kcContext } = props;

  return (
    <AuthLayout kcContext={kcContext}>
      <div className="w-full max-w-md space-y-6">
        {headerNode && (
          <div className="text-center">
            <h2 className="font-heading text-3xl font-bold">{headerNode}</h2>
          </div>
        )}
        {children}
      </div>
    </AuthLayout>
  );
}
