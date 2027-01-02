import { useState } from "react";
import { useAuth } from "../../context/AuthContext";
import {
  useTwoFactorStatus,
  useDisableTwoFactor,
} from "../../hooks/useTwoFactor";
import Button from "../ui/Button";

export default function TwoFactor() {
  const { isAuthenticated, user, isMockAuth, login } = useAuth();
  const userId = user?.id;
  const [confirmingDisable, setConfirmingDisable] = useState(false);

  const {
    data: twoFactorStatus,
    isLoading: isLoadingStatus,
    error: statusError,
  } = useTwoFactorStatus({
    enabled: !isMockAuth && isAuthenticated && !!userId,
    userId,
  });
  const {
    mutate: disableTwoFactor,
    isPending: isPendingDisable,
    error: disableError,
  } = useDisableTwoFactor();

  const handleEnable = () => {
    login({
      action: "CONFIGURE_TOTP",
      redirectUri: window.location.href,
    });
  };

  const handleDisable = () => {
    disableTwoFactor(undefined, {
      onSettled: () => setConfirmingDisable(false),
    });
  };

  const isEnabled = !!twoFactorStatus?.enabled;
  const isSetupPending = !isEnabled && !!twoFactorStatus?.setupPending;
  const errorMessage = statusError?.message || disableError?.message;

  return (
    <div className="flex flex-col justify-between gap-4 pt-5 sm:flex-row sm:items-center">
      <div className="min-w-0 space-y-1">
        <div className="flex items-center gap-3">
          <h3 className="text-ink text-sm font-semibold">
            Two-Factor Authentication (2FA)
          </h3>
          {twoFactorStatus && (
            <span
              className={`rounded-full px-2.5 py-0.5 text-xs font-medium ${
                isEnabled
                  ? "bg-primary/10 text-primary"
                  : isSetupPending
                    ? "bg-amber-100 text-amber-700"
                    : "bg-slate-100 text-slate-500"
              }`}
            >
              {isEnabled ? "Enabled" : isSetupPending ? "Setup pending" : "Off"}
            </span>
          )}
        </div>

        <p className="text-ink/60 text-sm">
          {isEnabled
            ? "Your account is protected with an authenticator app."
            : isSetupPending
              ? "2FA setup was started but not finished. Finish it now to scan the QR code with your authenticator app."
              : "Add an extra layer of security to your account by enabling two-factor authentication."}
        </p>

        {isMockAuth && (
          <p className="text-warning text-sm">
            2FA is not available for mock authentication.
          </p>
        )}

        {errorMessage && <p className="text-sm text-red-500">{errorMessage}</p>}
      </div>
      {isMockAuth ? null : isLoadingStatus ? (
        <Button type="button" disabled>
          Loading...
        </Button>
      ) : isEnabled ? (
        confirmingDisable ? (
          <div className="flex flex-wrap items-center gap-2">
            <p className="text-sm text-slate-500">
              Are you sure you want to disable 2FA?
            </p>
            <Button
              type="button"
              size="md"
              variant="primary"
              disabled={isPendingDisable}
              onClick={handleDisable}
            >
              {isPendingDisable ? "Disabling..." : "Yes, disable"}
            </Button>
            <Button
              type="button"
              size="md"
              variant="secondary"
              disabled={isPendingDisable}
              onClick={() => setConfirmingDisable(false)}
            >
              Cancel
            </Button>
          </div>
        ) : (
          <Button
            type="button"
            variant="secondary"
            onClick={() => setConfirmingDisable(true)}
          >
            Disable 2FA
          </Button>
        )
      ) : (
        <div className="flex flex-wrap gap-2">
          <Button
            type="button"
            variant="secondary"
            size="sm"
            onClick={handleEnable}
          >
            {isSetupPending ? "Finish 2FA setup" : "Enable 2FA"}
          </Button>
        </div>
      )}
    </div>
  );
}
