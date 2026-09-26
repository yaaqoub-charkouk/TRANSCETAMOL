import type { User } from "../types";

/**
 * AccountSettingsForm
 *
 * Handles email and password changes via Keycloak endpoints.
 * This is intentionally separate from UserProfileForm because
 * these fields are managed by the identity provider, not the user service.
 */
export default function AccountSettingsForm({ profile }: { profile: User }) {
  // TODO: Separate schema for email change (current password + new email)
  // TODO: Separate schema for password change (current password + new + confirm)
  // TODO: Call Keycloak endpoint instead of user service
  // TODO: Each section has its own Save button

  return (
    <div className="w-full space-y-6">
      <h2 className="font-heading text-primary/80 text-2xl font-bold">
        Account Settings
      </h2>

      {/* Read-only email display + "Change Email" action */}
      <div>
        <p className="text-sm font-medium text-gray-500">Email</p>
        <p className="text-base">{profile.email}</p>
        {/* TODO: Expand to email change form on click */}
      </div>

      {/* Password change section */}
      <div>
        <p className="text-sm font-medium text-gray-500">Password</p>
        <p className="text-base text-gray-400">••••••••</p>
        {/* TODO: Expand to password change form on click */}
      </div>
    </div>
  );
}
