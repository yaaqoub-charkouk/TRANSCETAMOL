import { Suspense, lazy } from "react";
import type { ClassKey } from "keycloakify/login";
import type { KcContext } from "./KcContext";
import { useI18n } from "./i18n";
import DefaultPage from "keycloakify/login/DefaultPage";
import Template from "./Template";
import AuthRoleProvider from "./AuthRoleContext";

const UserProfileFormFields = lazy(
  () => import("keycloakify/login/UserProfileFormFields"),
);

const Login = lazy(() => import("./pages/Login"));
const Register = lazy(() => import("./pages/Register"));
const LoginVerifyEmail = lazy(() => import("./pages/LoginVerifyEmail"));

const doMakeUserConfirmPassword = true;

export default function KcPage(props: { kcContext: KcContext }) {
  const { kcContext } = props;

  const { i18n } = useI18n({ kcContext });

  return (
    <AuthRoleProvider>
      <Suspense>
        {(() => {
          switch (kcContext.pageId) {
            case "login.ftl":
              return (
                <Login
                  {...{ kcContext, i18n, classes }}
                  Template={Template}
                  doUseDefaultCss={true}
                />
              );
            case "register.ftl":
              return (
                <Register
                  {...{ kcContext, i18n, classes }}
                  Template={Template}
                  doUseDefaultCss={true}
                  UserProfileFormFields={UserProfileFormFields}
                  doMakeUserConfirmPassword={doMakeUserConfirmPassword}
                />
              );
            case "login-verify-email.ftl":
              return (
                <LoginVerifyEmail
                  {...{ kcContext, i18n, classes }}
                  Template={Template}
                  doUseDefaultCss={true}
                />
              );
            default:
              return (
                <DefaultPage
                  kcContext={kcContext}
                  i18n={i18n}
                  classes={classes}
                  Template={Template}
                  doUseDefaultCss={true}
                  UserProfileFormFields={UserProfileFormFields}
                  doMakeUserConfirmPassword={doMakeUserConfirmPassword}
                />
              );
          }
        })()}
      </Suspense>
    </AuthRoleProvider>
  );
}

const classes = {} satisfies { [key in ClassKey]?: string };
