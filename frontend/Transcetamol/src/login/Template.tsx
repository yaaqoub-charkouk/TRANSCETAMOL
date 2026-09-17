import type { TemplateProps } from "keycloakify/login/TemplateProps";
import type { KcContext } from "./KcContext";
import type { I18n } from "./i18n";
import AuthLayout from "./AuthLayout";

export default function Template(props: TemplateProps<KcContext, I18n>) {
  const { children, kcContext } = props;

  return (
    <AuthLayout kcContext={kcContext}>
        {children}
    </AuthLayout>
  );
}
