import { countries } from "countries-list";
import { getFlagEmoji } from "./getFlagEmoji";

export const getCountriesSorted = () =>
  Object.entries(countries)
    .map(([code, country]) => ({
      code,
      name: country.name,
      emoji: getFlagEmoji(code),
    }))
    .sort((a, b) => a.name.localeCompare(b.name));
