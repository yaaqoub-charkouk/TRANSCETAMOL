import { keepPreviousData, useQuery } from "@tanstack/react-query";
import { useState } from "react";
import { useParams, useSearchParams } from "react-router";
import DashboardCard from "../../components/cards/DashboardCard";
import { useAuth } from "../../context/AuthContext";
import { useDebouncedValue } from "../../hooks/useDebouncedValue";
import type { Page } from "../../hooks/usePagination";
import { secureFetch } from "../../services/api";
import { ROLES, type User } from "../../types";
import AdminUserDetail from "./AdminUserDetail";
import AdminUsersFilters from "./AdminUsersFilters";
import AdminUsersTable from "./AdminUsersTable";
import { ReviewPanel, ReviewState } from "./ReviewControls";

const usersPath = "/user/admin/users";

export default function AdminUsers() {
  const { id } = useParams();
  const { user, isAuthenticated, role } = useAuth();
  const [params, setParams] = useSearchParams();

  const urlQ = params.get("q") ?? "";
  const urlCity = params.get("city") ?? "";
  const urlCountry = params.get("country") ?? "";

  const [prevUrlQ, setPrevUrlQ] = useState(urlQ);
  const [prevUrlCity, setPrevUrlCity] = useState(urlCity);
  const [prevUrlCountry, setPrevUrlCountry] = useState(urlCountry);
  const [searchInput, setSearchInput] = useState(urlQ);
  const [cityInput, setCityInput] = useState(urlCity);
  const [countryInput, setCountryInput] = useState(urlCountry);

  if (urlQ !== prevUrlQ) {
    setPrevUrlQ(urlQ);
    setSearchInput(urlQ);
  }
  if (urlCity !== prevUrlCity) {
    setPrevUrlCity(urlCity);
    setCityInput(urlCity);
  }
  if (urlCountry !== prevUrlCountry) {
    setPrevUrlCountry(urlCountry);
    setCountryInput(urlCountry);
  }

  const debouncedQ = useDebouncedValue(searchInput.trim(), 300);
  const debouncedCity = useDebouncedValue(cityInput.trim(), 300);
  const debouncedCountry = useDebouncedValue(countryInput.trim(), 300);
  const page = Math.max(0, Number(params.get("page")) || 0);

  const queryParams = new URLSearchParams();
  queryParams.set("page", String(page));
  queryParams.set("size", "10");
  if (debouncedQ) queryParams.set("q", debouncedQ);
  if (debouncedCity) queryParams.set("city", debouncedCity);
  if (debouncedCountry) queryParams.set("country", debouncedCountry);
  for (const key of [
    "role",
    "status",
    "gender",
    "emailVerified",
    "profileCompleted",
  ]) {
    const val = params.get(key);
    if (val) queryParams.set(key, val);
  }

  const query = useQuery<Page<User>>({
    queryKey: ["admin-users", user?.id, queryParams.toString()],
    queryFn: ({ signal }) =>
      secureFetch(`${usersPath}?${queryParams}`, { signal }),
    enabled:
      !id && isAuthenticated && role === ROLES.ADMIN && Boolean(user?.id),
    placeholderData: keepPreviousData,
  });

  const hasFilters = Boolean(
    searchInput.trim() ||
    cityInput.trim() ||
    countryInput.trim() ||
    params.get("role") ||
    params.get("status") ||
    params.get("gender") ||
    params.get("emailVerified") ||
    params.get("profileCompleted"),
  );

  function handleFilterChange(key: string, value: string) {
    const next = new URLSearchParams(params);
    next.delete("page");
    if (value) next.set(key, value);
    else next.delete(key);
    setParams(next);
  }

  function resetPage() {
    if (!params.has("page")) return;
    const next = new URLSearchParams(params);
    next.delete("page");
    setParams(next);
  }

  function handlePageChange(nextPage: number) {
    const next = new URLSearchParams(params);
    next.set("page", String(nextPage));
    setParams(next);
  }

  function handleClearFilters() {
    setSearchInput("");
    setCityInput("");
    setCountryInput("");
    setParams({});
  }

  const detailSearch = queryParams.toString();

  return (
    <ReviewPanel
      title="Users"
      back={id ? `/admin/users${params.size ? `?${params}` : ""}` : undefined}
    >
      {id ? (
        <AdminUserDetail id={id} />
      ) : (
        <>
          <AdminUsersFilters
            searchInput={searchInput}
            onSearchChange={(value) => {
              setSearchInput(value);
              resetPage();
            }}
            role={params.get("role") || ""}
            status={params.get("status") || ""}
            gender={params.get("gender") || ""}
            emailVerified={params.get("emailVerified") || ""}
            profileCompleted={params.get("profileCompleted") || ""}
            cityInput={cityInput}
            onCityChange={(value) => {
              setCityInput(value);
              resetPage();
            }}
            countryInput={countryInput}
            onCountryChange={(value) => {
              setCountryInput(value);
              resetPage();
            }}
            onFilterChange={handleFilterChange}
            onClearFilters={handleClearFilters}
            hasFilters={hasFilters}
          />
          {!query.data || query.isError ? (
            <DashboardCard>
              <ReviewState query={query} />
            </DashboardCard>
          ) : (
            <AdminUsersTable
              users={query.data.content}
              detailSearch={detailSearch}
              isBusy={query.isFetching}
              page={query.data.number}
              size={query.data.size}
              totalElements={query.data.totalElements}
              totalPages={query.data.totalPages}
              onPageChange={handlePageChange}
            />
          )}
        </>
      )}
    </ReviewPanel>
  );
}
