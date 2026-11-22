import { Moon, Sun } from "lucide-react";
import FunctionalButton from "./FunctionalButton";
import { useTheme } from "@/components/ui/theme-provider";

/** Simple sun/moon button; icons switch via the `dark` class on <html>. */
export default function ThemeToggle() {
  const { setTheme } = useTheme();

  const toggle = () => {
    const isDark = document.documentElement.classList.contains("dark");
    setTheme(isDark ? "light" : "dark");
  };

  return (
    <FunctionalButton
      variant="ghost"
      size="icon"
      aria-label="Toggle light/dark theme"
      onClick={toggle}
    >
      <Sun className="h-5 w-5 dark:hidden" />
      <Moon className="hidden h-5 w-5 dark:block" />
    </FunctionalButton>
  );
}
