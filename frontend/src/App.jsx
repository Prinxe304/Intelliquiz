import { Navigate, Route, Routes } from "react-router-dom";
import PrivateRoute from "./components/layout/PrivateRoute";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Generate from "./pages/Generate";
import Attempt from "./pages/Attempt";
import Solutions from "./pages/Solutions";
import History from "./pages/History";

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />

      <Route
        path="/generate"
        element={
          <PrivateRoute>
            <Generate />
          </PrivateRoute>
        }
      />
      <Route
        path="/attempt/:quizSessionId"
        element={
          <PrivateRoute>
            <Attempt />
          </PrivateRoute>
        }
      />
      <Route
        path="/solutions/:quizSessionId"
        element={
          <PrivateRoute>
            <Solutions />
          </PrivateRoute>
        }
      />
      <Route
        path="/history"
        element={
          <PrivateRoute>
            <History />
          </PrivateRoute>
        }
      />

      <Route path="/" element={<Navigate to="/generate" replace />} />
      <Route path="*" element={<Navigate to="/generate" replace />} />
    </Routes>
  );
}

