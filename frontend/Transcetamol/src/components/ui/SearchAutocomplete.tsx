import {
  useEffect,
  useId,
  useRef,
  useState,
  type KeyboardEvent,
  type ReactNode,
} from "react";
import { useQuery } from "@tanstack/react-query";
import { useDebouncedValue } from "../../hooks/useDebouncedValue";
import { ApiError, secureFetch } from "../../services/api";
import Button from "./Button";
import { SearchBar } from "./SearchBar";

interface SearchAutocompleteProps<T> {
  endpoint: string;
  paramName?: string;
  authenticated?: boolean;
  placeholder: string;
  label?: string;
  variant?: "hero" | "navbar";
  inputClassName?: string;
  maxSuggestions?: number;
  className?: string;
  extractItems?: (data: unknown) => T[];
  getOptionKey: (item: T) => string;
  renderOption: (item: T) => ReactNode;
  onSelect: (item: T) => void;
  onSubmit?: (query: string) => void;
}

export default function SearchAutocomplete<T>({
  endpoint,
  paramName = "name",
  authenticated = false,
  placeholder,
  label,
  variant = "navbar",
  inputClassName = "",
  maxSuggestions = 5,
  className = "",
  extractItems,
  getOptionKey,
  renderOption,
  onSelect,
  onSubmit,
}: SearchAutocompleteProps<T>) {
  const inputId = useId();
  const listboxId = useId();
  const containerRef = useRef<HTMLDivElement>(null);

  const [query, setQuery] = useState("");
  const debouncedQuery = useDebouncedValue(query.trim(), 250);
  const [isOpen, setIsOpen] = useState(false);
  const [activeIndex, setActiveIndex] = useState(-1);

  useEffect(() => {
    if (!isOpen) return;
    function handleOutsideClick(event: MouseEvent) {
      if (
        containerRef.current &&
        !containerRef.current.contains(event.target as Node)
      ) {
        setIsOpen(false);
      }
    }
    document.addEventListener("mousedown", handleOutsideClick);
    return () => document.removeEventListener("mousedown", handleOutsideClick);
  }, [isOpen]);

  const { data, isPending, isError } = useQuery<unknown>({
    queryKey: [
      "search-autocomplete",
      endpoint,
      paramName,
      authenticated,
      debouncedQuery,
    ],
    enabled: debouncedQuery.length > 0,
    queryFn: async ({ signal }) => {
      const params = new URLSearchParams({ [paramName]: debouncedQuery });
      const pathWithQuery = `${endpoint}${endpoint.includes("?") ? "&" : "?"}${params}`;
      if (authenticated) {
        return secureFetch(pathWithQuery, { signal });
      }
      const response = await fetch(
        `${import.meta.env.VITE_API_GATEWAY_URL}/api${pathWithQuery}`,
        { signal },
      );
      if (!response.ok) throw new ApiError(response);
      return response.json();
    },
  });

  const items = extractItems
    ? extractItems(data)
    : Array.isArray(data)
      ? (data as T[])
      : [];
  const suggestions = items.slice(0, maxSuggestions);
  const showDropdown = isOpen && debouncedQuery.length > 0;
  const clampedActiveIndex =
    activeIndex >= suggestions.length ? -1 : activeIndex;

  function handlePick(item: T) {
    setIsOpen(false);
    setActiveIndex(-1);
    onSelect(item);
  }

  function handleFormSubmit(event: React.FormEvent) {
    event.preventDefault();
    if (
      showDropdown &&
      clampedActiveIndex >= 0 &&
      suggestions[clampedActiveIndex]
    ) {
      handlePick(suggestions[clampedActiveIndex]);
      return;
    }
    setIsOpen(false);
    onSubmit?.(query.trim());
  }

  function handleKeyDown(event: KeyboardEvent<HTMLInputElement>) {
    if (event.key === "Escape") {
      setIsOpen(false);
      setActiveIndex(-1);
      return;
    }
    if (!showDropdown || suggestions.length === 0) return;

    if (event.key === "ArrowDown") {
      event.preventDefault();
      setActiveIndex((prev) => (prev + 1) % suggestions.length);
    } else if (event.key === "ArrowUp") {
      event.preventDefault();
      setActiveIndex((prev) => (prev <= 0 ? suggestions.length - 1 : prev - 1));
    }
  }

  const accessibleLabel = label ?? placeholder;

  return (
    <div ref={containerRef} className={`relative ${className}`}>
      <form
        onSubmit={handleFormSubmit}
        role="search"
        className={
          variant === "hero"
            ? "flex w-full flex-col items-center gap-2 rounded-3xl bg-white p-2 shadow-xl sm:flex-row sm:rounded-full"
            : "relative w-full"
        }
      >
        {variant === "hero" ? (
          <>
            <div className="border-border flex w-full flex-1 items-center border-b px-4 py-2 sm:border-r sm:border-b-0">
              <label htmlFor={inputId} className="sr-only">
                {accessibleLabel}
              </label>
              <input
                id={inputId}
                type="search"
                role="combobox"
                aria-expanded={showDropdown}
                aria-controls={listboxId}
                aria-autocomplete="list"
                autoComplete="off"
                placeholder={placeholder}
                value={query}
                onFocus={() => setIsOpen(true)}
                onChange={(e) => {
                  setQuery(e.target.value);
                  setIsOpen(true);
                  setActiveIndex(-1);
                }}
                onKeyDown={handleKeyDown}
                className={`text-ink placeholder:text-ink/50 w-full bg-transparent outline-none ${inputClassName}`}
              />
            </div>
            <Button
              type="submit"
              variant="primary"
              size="md"
              className="w-full sm:w-auto sm:px-8"
            >
              Search
            </Button>
          </>
        ) : (
          <SearchBar
            id={inputId}
            type="search"
            role="combobox"
            aria-expanded={showDropdown}
            aria-controls={listboxId}
            aria-autocomplete="list"
            autoComplete="off"
            placeholder={placeholder}
            className={inputClassName}
            value={query}
            onFocus={() => setIsOpen(true)}
            onChange={(e) => {
              setQuery(e.target.value);
              setIsOpen(true);
              setActiveIndex(-1);
            }}
            onKeyDown={handleKeyDown}
          />
        )}
      </form>

      {showDropdown && (
        <div
          id={listboxId}
          role="listbox"
          className="border-border absolute top-full right-0 left-0 z-30 mt-2 overflow-hidden rounded-2xl border bg-white shadow-xl"
        >
          {isPending ? (
            <p className="text-ink/60 px-4 py-3 text-sm">Searching...</p>
          ) : isError ? (
            <p role="alert" className="text-ink/60 px-4 py-3 text-sm">
              Couldn&apos;t load suggestions.
            </p>
          ) : suggestions.length === 0 ? (
            <p className="text-ink/60 px-4 py-3 text-sm">No results found.</p>
          ) : (
            <ul className="divide-y divide-gray-100">
              {suggestions.map((item, index) => (
                <li
                  key={getOptionKey(item)}
                  role="option"
                  aria-selected={index === clampedActiveIndex}
                >
                  <button
                    type="button"
                    onMouseDown={(e) => e.preventDefault()}
                    onClick={() => handlePick(item)}
                    className={`hover:bg-canvas flex w-full cursor-pointer items-center justify-between gap-3 px-4 py-3 text-left transition-colors ${
                      index === clampedActiveIndex ? "bg-canvas" : ""
                    }`}
                  >
                    {renderOption(item)}
                  </button>
                </li>
              ))}
            </ul>
          )}
        </div>
      )}
    </div>
  );
}
