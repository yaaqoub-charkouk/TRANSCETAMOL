import { useCallback, useRef, useState } from "react";

export function useSectionScroll<T extends string>(initialSection: T) {
  const [activeSection, setActiveSection] = useState<T>(initialSection);
  const mapRef = useRef<Partial<Record<T, HTMLElement | null>>>({});

  const registerSection = useCallback((id: T) => {
    return (element: HTMLElement | null) => {
      mapRef.current[id] = element;
    };
  }, []);

  const scrollToSection = (id: T) => {
    const element = mapRef.current[id];

    if (element) {
      element.scrollIntoView({ behavior: "smooth", block: "start" });
      setActiveSection(id);
    }
  };

  return { activeSection, registerSection, scrollToSection };
}
