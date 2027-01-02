import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { toast } from "react-toastify";
import Button from "../../components/ui/Button";
import Input from "../../components/ui/Input";
import Select from "../../components/ui/Select";
import { secureFetch } from "../../services/api";
import { PreferredLanguage, type User } from "../../types";
import { getAdminErrorMessage } from "./adminReviewApi";

const usersPath = "/user/admin/users";

const contactFields = {
  phoneNumber: "Phone number",
  addressLine: "Address",
  city: "City",
  postalCode: "Postal code",
  country: "Country",
  timezone: "Timezone",
};

const limits = {
  phoneNumber: 30,
  addressLine: 255,
  city: 100,
  postalCode: 30,
  country: 100,
  timezone: 50,
};

export default function AdminUserContactForm({ user }: { user: User }) {
  const initialValues = {
    phoneNumber: user.phoneNumber || "",
    addressLine: user.addressLine || "",
    city: user.city || "",
    postalCode: user.postalCode || "",
    country: user.country || "",
    preferredLanguage: user.preferredLanguage || "",
    timezone: user.timezone || "",
  };
  const [values, setValues] = useState(initialValues);
  const client = useQueryClient();

  const isDirty = (
    Object.keys(initialValues) as (keyof typeof initialValues)[]
  ).some((key) => values[key] !== initialValues[key]);

  const mutation = useMutation({
    mutationFn: () =>
      secureFetch(`${usersPath}/${user.id}/contact`, {
        method: "PATCH",
        body: JSON.stringify({
          phoneNumber: values.phoneNumber,
          addressLine: values.addressLine,
          city: values.city,
          postalCode: values.postalCode,
          country: values.country,
          preferredLanguage: values.preferredLanguage || null,
          timezone: values.timezone,
        }),
      }),
    onSuccess: () => {
      toast.success("Contact details updated");
      void client.invalidateQueries({ queryKey: ["admin-users"] });
    },
  });

  function updateField(key: keyof typeof initialValues, value: string) {
    setValues((prev) => ({ ...prev, [key]: value }));
    if (mutation.isError) mutation.reset();
  }

  function handleReset() {
    setValues(initialValues);
    mutation.reset();
  }

  return (
    <form
      onSubmit={(event) => {
        event.preventDefault();
        if (!mutation.isPending && isDirty) mutation.mutate();
      }}
      className="space-y-5"
    >
      <h2 className="font-heading text-ink text-lg font-bold">
        Contact details
      </h2>
      <section className="grid gap-5 sm:grid-cols-2">
        {(Object.keys(contactFields) as (keyof typeof contactFields)[]).map(
          (key) => (
            <Input
              key={key}
              label={contactFields[key]}
              value={values[key]}
              maxLength={limits[key]}
              isProfileSettingForm
              onChange={(event) => updateField(key, event.target.value)}
            />
          ),
        )}
        <Select
          label="Preferred language"
          value={values.preferredLanguage}
          isProfileSettingForm
          onChange={(event) =>
            updateField("preferredLanguage", event.target.value)
          }
        >
          <option value="">Not specified</option>
          {Object.values(PreferredLanguage).map((language) => (
            <option key={language} value={language}>
              {language}
            </option>
          ))}
        </Select>
      </section>
      {mutation.isError && (
        <p role="alert" className="text-status-severe-text text-sm">
          {getAdminErrorMessage(
            mutation.error,
            "Couldn't save the contact details. Please try again.",
          )}
        </p>
      )}
      <footer className="flex flex-wrap items-center gap-3">
        <Button
          type="submit"
          size="sm"
          disabled={mutation.isPending || !isDirty}
        >
          {mutation.isPending ? "Saving..." : "Save contact details"}
        </Button>
        {isDirty && (
          <Button
            type="button"
            variant="outline"
            size="sm"
            disabled={mutation.isPending}
            onClick={handleReset}
          >
            Reset
          </Button>
        )}
      </footer>
    </form>
  );
}
