import { Navigate } from "react-router-dom";
import { isLoggedIn } from "../../lib/auth";
import NavBar from "./NavBar";
import Container from "./Container";

export default function PrivateRoute({ children }) {
  if (!isLoggedIn()) return <Navigate to="/login" replace />;

  return (
    <div className="min-h-screen bg-background text-foreground">
      <NavBar />
      <main className="py-6">
        <Container>{children}</Container>
      </main>
    </div>
  );
}

