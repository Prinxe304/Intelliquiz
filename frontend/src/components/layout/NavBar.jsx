import { Link, useNavigate } from "react-router-dom";
import { clearToken, isLoggedIn } from "../../lib/auth";
import Container from "./Container";
import { Button } from "../ui/button";

export default function NavBar() {
  const navigate = useNavigate();
  const loggedIn = isLoggedIn();

  function onLogout() {
    clearToken();
    navigate("/login", { replace: true });
  }

  return (
    <header className="border-b bg-background">
      <Container className="flex h-14 items-center justify-between">
        <Link to="/generate" className="font-semibold tracking-tight">
          Quiz AI
        </Link>
        <nav className="flex items-center gap-2">
          {loggedIn ? (
            <>
              <Link className="text-sm text-muted-foreground hover:text-foreground" to="/generate">
                Generate
              </Link>
              <Link className="text-sm text-muted-foreground hover:text-foreground" to="/history">
                History
              </Link>
              <Button variant="outline" onClick={onLogout}>
                Logout
              </Button>
            </>
          ) : (
            <>
              <Link className="text-sm text-muted-foreground hover:text-foreground" to="/login">
                Login
              </Link>
              <Link className="text-sm text-muted-foreground hover:text-foreground" to="/register">
                Register
              </Link>
            </>
          )}
        </nav>
      </Container>
    </header>
  );
}

