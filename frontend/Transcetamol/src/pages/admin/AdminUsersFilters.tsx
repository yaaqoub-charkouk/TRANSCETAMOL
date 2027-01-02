import { ChevronDown, ChevronUp, SlidersHorizontal } from "lucide-react";
import { useState } from "react";
import DashboardCard from "../../components/cards/DashboardCard";
import Button from "../../components/ui/Button";
import Input from "../../components/ui/Input";
import { SearchBar } from "../../components/ui/SearchBar";
import Select from "../../components/ui/Select";
import { formatLabel } from "../../utils/formatDisplay";

const roles = ["PATIENT", "DOCTOR", "SECRETARY", "RESPONSIBLE", "ADMIN"];
const statuses = ["PENDING", "ACTIVE", "SUSPENDED"];

export interface AdminUsersFiltersProps {
  searchInput: string;
  onSearchChange: (value: string) => void;
  role: string;
  status: string;
  gender: string;
  emailVerified: string;
  profileCompleted: string;
  cityInput: string;
  onCityChange: (value: string) => void;
  countryInput: string;
  onCountryChange: (value: string) => void;
  onFilterChange: (key: string, value: string) => void;
  onClearFilters: () => void;
  hasFilters: boolean;
}

export default function AdminUsersFilters({
  searchInput,
  onSearchChange,
  role,
  status,
  gender,
  emailVerified,
  profileCompleted,
  cityInput,
  onCityChange,
  countryInput,
  onCountryChange,
  onFilterChange,
  onClearFilters,
  hasFilters,
}: AdminUsersFiltersProps) {
  const extraFilterCount = [
    gender,
    emailVerified,
    profileCompleted,
    cityInput.trim(),
    countryInput.trim(),
  ].filter(Boolean).length;

  const [showMore, setShowMore] = useState(extraFilterCount > 0);

  return (
    <DashboardCard className="space-y-5">
      <header className="flex flex-wrap items-center justify-between gap-3">
        <h2 className="font-heading text-ink text-lg font-bold">Find a user</h2>
        <menu className="flex flex-wrap items-center gap-2">
          <li>
            <Button
              type="button"
              size="xs"
              variant="outline"
              aria-expanded={showMore}
              onClick={() => setShowMore((open) => !open)}
              className="gap-1.5"
            >
              <SlidersHorizontal size={13} aria-hidden="true" />
              {extraFilterCount > 0
                ? `More filters (${extraFilterCount})`
                : "More filters"}
              {showMore ? (
                <ChevronUp size={14} aria-hidden="true" />
              ) : (
                <ChevronDown size={14} aria-hidden="true" />
              )}
            </Button>
          </li>
          {hasFilters && (
            <li>
              <Button
                type="button"
                size="xs"
                variant="ghost"
                onClick={onClearFilters}
              >
                Clear filters
              </Button>
            </li>
          )}
        </menu>
      </header>

      <section className="grid items-center gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <search className="sm:col-span-2">
          <SearchBar
            value={searchInput}
            onChange={(event) => onSearchChange(event.target.value)}
            placeholder="Search by name, email, or phone..."
            className="border-border rounded-xl bg-white py-2.5 text-sm"
          />
        </search>
        <Select
          label="Role"
          value={role}
          isProfileSettingForm
          onChange={(event) => onFilterChange("role", event.target.value)}
        >
          <option value="">All roles</option>
          {roles.map((roleOption) => (
            <option key={roleOption} value={roleOption}>
              {formatLabel(roleOption)}
            </option>
          ))}
        </Select>
        <Select
          label="Profile status"
          value={status}
          isProfileSettingForm
          onChange={(event) => onFilterChange("status", event.target.value)}
        >
          <option value="">All statuses</option>
          {statuses.map((statusOption) => (
            <option key={statusOption} value={statusOption}>
              {formatLabel(statusOption)}
            </option>
          ))}
        </Select>
      </section>

      {showMore && (
        <section
          aria-label="Additional user filters"
          className="border-border grid gap-5 border-t pt-5 sm:grid-cols-2 xl:grid-cols-5"
        >
          <Select
            label="Gender"
            value={gender}
            isProfileSettingForm
            onChange={(event) => onFilterChange("gender", event.target.value)}
          >
            <option value="">All genders</option>
            <option value="FEMALE">Female</option>
            <option value="MALE">Male</option>
          </Select>
          <Select
            label="Email verified"
            value={emailVerified}
            isProfileSettingForm
            onChange={(event) =>
              onFilterChange("emailVerified", event.target.value)
            }
          >
            <option value="">Any</option>
            <option value="true">Yes</option>
            <option value="false">No</option>
          </Select>
          <Select
            label="Profile completed"
            value={profileCompleted}
            isProfileSettingForm
            onChange={(event) =>
              onFilterChange("profileCompleted", event.target.value)
            }
          >
            <option value="">Any</option>
            <option value="true">Yes</option>
            <option value="false">No</option>
          </Select>
          <Input
            label="City"
            value={cityInput}
            isProfileSettingForm
            onChange={(event) => onCityChange(event.target.value)}
          />
          <Input
            label="Country"
            value={countryInput}
            isProfileSettingForm
            onChange={(event) => onCountryChange(event.target.value)}
          />
        </section>
      )}
    </DashboardCard>
  );
}
