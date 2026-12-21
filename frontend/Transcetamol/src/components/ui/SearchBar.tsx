import type { InputHTMLAttributes } from "react";
import { Search } from "lucide-react";

interface SearchBarProps extends InputHTMLAttributes<HTMLInputElement> {
  placeholder: string;
}

export function SearchBar({
  placeholder,
  className = "",
  ...inputProps
}: SearchBarProps) {
  return (
    <div className="relative">
      <Search className="hover:text-primary focus:text-primary absolute top-3 left-3 h-5 w-5 text-gray-400 transition-colors focus:border-transparent" />
      <input
        type="text"
        placeholder={placeholder}
        className={`focus:ring-primary w-full rounded-lg border border-gray-300 py-2 pe-4 ps-10 focus:border-transparent focus:ring-2 focus:outline-none ${className}`}
        aria-label={placeholder}
        aria-placeholder={placeholder}
        {...inputProps}
      />
    </div>
  );
}
