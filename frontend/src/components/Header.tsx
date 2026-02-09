import { Link } from "react-router";
import { Button } from "./ui/button";
import { getAuthUser } from "@/lib/auth";

export default function Header() {
  const curUser = getAuthUser();
  console.log(curUser);

  return (
    <header className="sticky z-50 w-full border-b h-[10vh] flex items-center justify-between">
      <div className="p-4 flex h-16 items-center justify-between w-full">
        <div className="font-bold text-xl">
          <Link to="/">EventTix</Link>
        </div>
        <nav className="flex items-center gap-6">
          {!curUser ? (
            <Button>
              <Link to="/login">Log in</Link>
            </Button>
          ) : (
            <h2>{curUser.username}</h2>
          )}
        </nav>
      </div>
    </header>
  );
}
