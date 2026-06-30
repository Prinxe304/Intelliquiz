import { Link, Route, Routes } from "react-router-dom";

function Home() {
  return (
    <main className="page">
      <section className="card hero">
        <p className="eyebrow">Step 1</p>
        <h1>Frontend practice space</h1>
        <p>
          This is a fresh React app where we can learn the frontend in small
          pieces without touching the original project.
        </p>
        <div className="actions">
          <Link className="button" to="/login">
            Try Login
          </Link>
          <Link className="button button-secondary" to="/register">
            Try Register
          </Link>
        </div>
      </section>
    </main>
  );
}

function Placeholder({ title }) {
  return (
    <main className="page">
      <section className="card">
        <p className="eyebrow">Practice page</p>
        <h1>{title}</h1>
        <p>This page will become a real form in the next step.</p>
        <Link className="text-link" to="/">
          Back home
        </Link>
      </section>
    </main>
  );
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Home />} />
      <Route path="/login" element={<Placeholder title="Login" />} />
      <Route path="/register" element={<Placeholder title="Register" />} />
    </Routes>
  );
}
