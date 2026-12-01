import {
  BrowserRouter,
  Routes,
  Route,
  Navigate
} from "react-router-dom";

import Login from "./pages/Login";
import Dashboard from "./pages/Dashboard";

import {
  KoperasiProvider
} from "./context/KoperasiContext";

/* PROTEKSI HALAMAN ADMIN DEMO */

function ProtectedRoute({ children }) {

  const isLoggedIn =
    sessionStorage.getItem("adminDemo") === "true";

  return isLoggedIn
    ? children
    : <Navigate to="/" replace />;
}

/* HALAMAN UTAMA */

function App() {

  return (
    <BrowserRouter>

      <Routes>

        <Route
          path="/"
          element={<Login />}
        />

        <Route
          path="/dashboard"
          element={
            <ProtectedRoute>

              <KoperasiProvider>

                <Dashboard />

              </KoperasiProvider>

            </ProtectedRoute>
          }
        />

        <Route
          path="*"
          element={<Navigate to="/" replace />}
        />

      </Routes>

    </BrowserRouter>
  );
}

export default App;
