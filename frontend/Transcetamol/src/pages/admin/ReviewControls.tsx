import AdminAvatar from "./AdminAvatar";
import { useEffect, useRef, useState, type ReactNode } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ArrowLeft, Eye, X } from "lucide-react";
import { Link } from "react-router";
import { toast } from "react-toastify";
import Button from "../../components/ui/Button";
import DashboardCard from "../../components/cards/DashboardCard";
import Input from "../../components/ui/Input";
import Pending from "../../components/ui/Pending";
import { useAuth } from "../../context/AuthContext";
import { ApiError, secureFetch, secureResponse } from "../../services/api";
import { formatLabel } from "../../utils/formatDisplay";
import { demoRead, demoWrite } from "./Review.mock";

export const familyPath = "/administration/family/admin/requests";
export const verificationPath = "/doctor-verifications/admin";

export function useReview<T>(path: string, enabled = true) {
  const { user, isMockAuth } = useAuth();
  return useQuery<T>({
    queryKey: ["admin-review", user?.id, isMockAuth, path],
    queryFn: async ({ signal }): Promise<T> => {
      if (isMockAuth) {
        // Each review path returns the same shape in demo mode and in the API.
        return structuredClone(demoRead(path)) as T;
      }
      return secureFetch(path, { signal });
    },
    enabled,
    staleTime: 0,
    gcTime: 0,
  });
}

export function ReviewPanel({
  title,
  back,
  children,
}: {
  title: string;
  back?: string;
  children: ReactNode;
}) {
  const { isMockAuth } = useAuth();
  return (
    <section className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h2 className="font-heading text-2xl font-bold sm:text-3xl">{title}</h2>
        {back && (
          <Link
            to={back}
            className="text-status-active-text flex items-center gap-2 text-sm font-semibold"
          >
            <ArrowLeft size={16} /> Back to list
          </Link>
        )}
      </div>
      {isMockAuth && (
        <p className="bg-status-active-bg text-status-active-text rounded-xl px-4 py-3 text-sm">
          Demo mode · Changes last until you reload the page.
        </p>
      )}
      {children}
    </section>
  );
}

export function ReviewState({
  query,
}: {
  query: {
    isError: boolean;
    isFetching: boolean;
    refetch: () => unknown;
  };
}) {
  return query.isError ? (
    <div className="space-y-3">
      <p role="alert" className="text-sm text-gray-600">
        Couldn’t load this information.
      </p>
      <Button
        variant="outline"
        size="sm"
        disabled={query.isFetching}
        onClick={() => query.refetch()}
      >
        Retry
      </Button>
    </div>
  ) : (
    <Pending rows={3} />
  );
}

export function Badge({ status }: { status: string }) {
  const color = ["APPROVED", "ACCEPTED", "VERIFIED", "SYNCED"].includes(status)
    ? "bg-status-active-bg text-status-active-text"
    : ["REJECTED", "REVOKED", "SUSPENDED", "FAILED"].includes(status)
      ? "bg-status-severe-bg text-status-severe-text"
      : "bg-status-pending-bg text-status-pending-text";
  return (
    <span className={`rounded-full px-3 py-1 text-xs font-semibold ${color}`}>
      {status === "APPROVING"
        ? "Approval in progress"
        : status === "SUBMITTED"
          ? "Waiting for review"
          : formatLabel(status)}
    </span>
  );
}

export function Fields({
  fields,
  people = {},
}: {
  fields: Record<string, string | undefined | null>;
  people?: Record<string, string | undefined>;
}) {
  return (
    <dl className="grid gap-4 text-sm sm:grid-cols-2">
      {Object.entries(fields).map(
        ([label, value]) =>
          value && (
            <div key={label} className="min-w-0">
              <dt className="text-xs text-gray-500">{label}</dt>
              <dd className="mt-1 flex items-center gap-2 font-semibold wrap-break-word whitespace-pre-wrap">
                {label in people && (
                  <AdminAvatar
                    userId={people[label]}
                    name={value}
                    className="h-8 w-8 text-xs"
                  />
                )}
                {value}
              </dd>
            </div>
          ),
      )}
    </dl>
  );
}

export function ReviewList({
  children,
  detail,
  filters,
}: {
  children: ReactNode;
  detail: ReactNode;
  filters: ReactNode;
}) {
  return (
    <div className="grid items-start gap-6 xl:grid-cols-[minmax(320px,2fr)_minmax(0,3fr)]">
      <DashboardCard className={detail ? "hidden xl:block" : "xl:col-span-2"}>
        <div className="mb-5 space-y-4">{filters}</div>
        <div className="space-y-2">{children}</div>
      </DashboardCard>
      {detail}
    </div>
  );
}

export function ReviewLink({
  userId,
  name,
  childId,
  childName,
  to,
  selected,
  title,
  subtitle,
  status,
}: {
  userId?: string;
  name?: string;
  childId?: string;
  childName?: string;
  to: string;
  selected: boolean;
  title: string;
  subtitle: string;
  status: string;
}) {
  return (
    <Link
      to={to}
      aria-current={selected ? "page" : undefined}
      className={`block rounded-xl border p-4 transition-colors ${selected ? "border-primary bg-primary/10" : "border-border hover:bg-canvas"}`}
    >
      <div className="flex flex-wrap items-center justify-between gap-2">
        <span className="flex min-w-0 items-center gap-3 font-semibold wrap-break-word">
          <AdminAvatar userId={userId} name={name || title} />
          {title}
        </span>
        <Badge status={status} />
      </div>
      <div className="mt-2 flex items-center gap-2 text-xs text-gray-500">
        {childName && (
          <AdminAvatar
            userId={childId}
            name={childName}
            className="h-7 w-7 text-xs"
          />
        )}
        {subtitle}
      </div>
    </Link>
  );
}

export function ReviewFile({ path, title }: { path: string; title: string }) {
  const { isMockAuth } = useAuth();
  const dialog = useRef<HTMLDialogElement>(null);
  const [open, setOpen] = useState(false);
  const [url, setUrl] = useState("");
  const [type, setType] = useState("");
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    if (!open || isMockAuth) return;
    const controller = new AbortController();
    let objectUrl = "";
    secureResponse(path, { signal: controller.signal })
      .then((response) => response.blob())
      .then((blob) => {
        if (controller.signal.aborted) return;
        objectUrl = URL.createObjectURL(blob);
        setType(blob.type);
        setUrl(objectUrl);
      })
      .catch(() => {
        if (!controller.signal.aborted) setFailed(true);
      });
    return () => {
      controller.abort();
      if (objectUrl) URL.revokeObjectURL(objectUrl);
    };
  }, [path, open, isMockAuth]);

  return (
    <>
      <Button
        size="sm"
        variant="outline"
        className="gap-2"
        onClick={() => {
          setFailed(false);
          setUrl("");
          setOpen(true);
          dialog.current?.showModal();
        }}
      >
        <Eye size={16} /> View file
      </Button>
      <dialog
        ref={dialog}
        aria-label={title}
        onClose={() => setOpen(false)}
        className="m-auto w-11/12 max-w-4xl rounded-3xl p-6 backdrop:bg-black/50"
      >
        <div className="mb-4 flex items-center justify-between gap-3">
          <h3 className="text-lg wrap-break-word">{title}</h3>
          <Button
            variant="ghost"
            aria-label="Close preview"
            onClick={() => dialog.current?.close()}
          >
            <X />
          </Button>
        </div>
        {isMockAuth ? (
          <p className="text-sm">Sample document · {title}</p>
        ) : failed ? (
          <p role="alert">Couldn’t open this file. Close and try again.</p>
        ) : !url ? (
          <Pending rows={2} />
        ) : type === "application/pdf" ? (
          <iframe title={title} src={url} className="h-[70vh] w-full" />
        ) : ["image/jpeg", "image/png", "image/webp"].includes(type) ? (
          <img
            alt={title}
            src={url}
            className="mx-auto max-h-[70vh] object-contain"
          />
        ) : (
          <a className="text-primary underline" href={url} download={title}>
            Download file
          </a>
        )}
      </dialog>
    </>
  );
}

export function Decision({
  label,
  path,
  body = {},
  field,
  minimum = 1,
  limit = 2000,
  danger,
  disabled,
  confirm,
  patch,
  children,
}: {
  label: string;
  path: string;
  body?: Record<string, unknown>;
  field?: "reason" | "comment";
  minimum?: number;
  limit?: number;
  danger?: boolean;
  disabled?: boolean;
  confirm?: string;
  patch?: boolean;
  children?: ReactNode;
}) {
  const dialog = useRef<HTMLDialogElement>(null);
  const [text, setText] = useState("");
  const [confirmation, setConfirmation] = useState("");
  const { isMockAuth } = useAuth();
  const client = useQueryClient();
  const mutation = useMutation({
    mutationFn: async () => {
      const data = {
        ...body,
        ...(field ? { [field]: text.trim() } : {}),
        ...(confirm ? { confirmation } : {}),
      };
      if (isMockAuth) return demoWrite(path, data);
      await secureFetch(path, {
        method: patch ? "PATCH" : "POST",
        body: JSON.stringify(data),
      });
    },
    onSuccess: () => {
      dialog.current?.close();
      toast.success("Decision saved");
    },
    onSettled: () => {
      void client.invalidateQueries({ queryKey: ["admin-review"] });
      void client.invalidateQueries({ queryKey: ["admin-dashboard"] });
    },
  });

  const error = mutation.error;
  const message =
    error instanceof ApiError && error.status === 409
      ? "This item has changed. Close this window and review the latest details."
      : "Couldn’t save the decision. Check the latest status before retrying.";

  return (
    <>
      <Button
        size="sm"
        variant={danger || field === "reason" ? "outline" : "primary"}
        className={danger ? "text-status-severe-text" : ""}
        disabled={disabled || mutation.isPending}
        onClick={() => {
          mutation.reset();
          setText("");
          setConfirmation("");
          dialog.current?.showModal();
        }}
      >
        {label}
      </Button>
      <dialog
        ref={dialog}
        aria-label={label}
        onCancel={(event) => {
          if (mutation.isPending) event.preventDefault();
        }}
        className="m-auto w-11/12 max-w-md rounded-3xl p-6 backdrop:bg-black/50"
      >
        <form
          className="space-y-5"
          onSubmit={(event) => {
            event.preventDefault();
            if (!mutation.isPending) mutation.mutate();
          }}
        >
          <h3 className="text-xl">{label}</h3>
          <div className="text-sm text-gray-600">
            {children || "Confirm this action?"}
          </div>
          {field && (
            <label className="block text-sm font-semibold">
              {field === "reason" ? "Reason" : "Comment"}{" "}
              {minimum === 0
                ? "(optional)"
                : minimum > 1
                  ? `· At least ${minimum} characters`
                  : ""}
              <textarea
                rows={4}
                value={text}
                onChange={(event) => setText(event.target.value)}
                maxLength={limit}
                required={minimum > 0}
                disabled={mutation.isPending}
                className="border-border focus:border-primary mt-2 w-full rounded-xl border p-3 font-normal outline-none"
              />
            </label>
          )}
          {confirm && (
            <Input
              label={`Type ${confirm} to confirm`}
              value={confirmation}
              onChange={(event) => setConfirmation(event.target.value)}
              isProfileSettingForm
            />
          )}
          {error && (
            <p role="alert" className="text-status-severe-text text-sm">
              {message}
            </p>
          )}
          <div className="flex flex-wrap justify-end gap-3">
            <Button
              size="sm"
              type="button"
              variant="ghost"
              disabled={mutation.isPending}
              onClick={() => dialog.current?.close()}
            >
              Cancel
            </Button>
            <Button
              size="sm"
              type="submit"
              disabled={
                mutation.isPending ||
                !!error ||
                (!!field && text.trim().length < minimum) ||
                (!!confirm && confirm !== confirmation)
              }
            >
              {mutation.isPending ? "Saving..." : "Confirm"}
            </Button>
          </div>
        </form>
      </dialog>
    </>
  );
}
