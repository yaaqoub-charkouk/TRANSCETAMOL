import type { PageProps } from "keycloakify/login/pages/PageProps";
import type { KcContext } from "../KcContext";
import type { I18n } from "../i18n";
import LoginForm from "../../components/auth/LoginForm";

export type LoginProps = PageProps<
  Extract<KcContext, { pageId: "login.ftl" }>,
  I18n
>;

export default function Login(props: LoginProps) {
  const { kcContext, i18n, doUseDefaultCss, Template, classes } = props;

  return (
    <Template
      kcContext={kcContext}
      i18n={i18n}
      doUseDefaultCss={doUseDefaultCss}
      classes={classes}
      headerNode={null}
    >
      <LoginForm kcContext={kcContext} />
    </Template>
  );
}
