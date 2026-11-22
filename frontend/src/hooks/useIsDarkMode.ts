import { useSyncExternalStore } from "react";

const subscribe = (onChange: () => void) => {
  const observer = new MutationObserver(onChange);
  observer.observe(document.documentElement, {
    attributes: true,
    attributeFilter: ["class"],
  });
  return () => observer.disconnect();
};

const getSnapshot = () => document.documentElement.classList.contains("dark");

/** Reactively tracks the resolved theme (the `dark` class on <html>). */
export function useIsDarkMode() {
  return useSyncExternalStore(subscribe, getSnapshot, () => true);
}
