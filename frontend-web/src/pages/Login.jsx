import { useEffect, useState } from "react";
import { Eye, EyeOff, LockKeyhole, Mail } from "lucide-react";
import { useNavigate } from "react-router-dom";

import { loginAdmin } from "../utils/auth";

import "./Login.css";

export default function Login() {
  const navigate = useNavigate();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [rememberMe, setRememberMe] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  useEffect(() => {
    try {
      const saved = localStorage.getItem("koperasiRememberedEmail");
      if (saved) {
        setEmail(saved);
        setRememberMe(true);
      }
    } catch {
      /* localStorage tidak tersedia */
    }
  }, []);

  const handleLogin = async (e) => {
    e.preventDefault();
    if (isSubmitting) return;

    setError("");
    setMessage("");
    setIsSubmitting(true);

    try {
      const result = await loginAdmin(email, password);

      if (result.ok) {
        try {
          if (rememberMe) {
            localStorage.setItem("koperasiRememberedEmail", email.trim());
          } else {
            localStorage.removeItem("koperasiRememberedEmail");
          }
        } catch {
          /* abaikan bila localStorage diblokir */
        }
        navigate("/admin/dashboard", { replace: true });
      } else {
        setMessage(result.message);
      }
    } catch (err) {
      console.error("Gagal login:", err);
      setError("Terjadi kesalahan saat login. Coba lagi.");
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <main className="login-page">
      <div className="login-container">
        <section className="brand-panel">
          <div className="brand-content">
            <img className="brand-logo" src="/logo-mark.png" alt="KoperasiKita" />
            <div className="brand-text">
              <h1>KoperasiKita</h1>
              <p>
                Koperasi Mahasiswa &amp;
                <br />
                Ekosistem Kampus
              </p>
            </div>
          </div>

          <svg className="brand-wave" viewBox="0 0 600 240" preserveAspectRatio="none">
            <path
              d="M0 160 C150 20 220 230 370 110 S530 0 600 10 V240 H0Z"
              fill="#208C8B"
              opacity="0.65"
            />
            <path
              d="M0 185 C150 70 240 250 400 145 S550 75 600 65 V240 H0Z"
              fill="#38B4AB"
              opacity="0.5"
            />
          </svg>
        </section>

        <section className="form-panel">
          <h2>Login Admin</h2>
          <p className="login-subtitle">Masuk untuk mengelola sistem koperasi.</p>

          <form onSubmit={handleLogin}>
            <label htmlFor="email" className="field-label">
              <Mail size={20} />
              Email Admin
            </label>
            <input
              id="email"
              type="email"
              placeholder="admin@koperasikita.id"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              autoComplete="username"
              inputMode="email"
              maxLength={150}
              spellCheck={false}
              required
            />

            <label htmlFor="password" className="field-label">
              <LockKeyhole size={20} />
              Kata Sandi
            </label>
            <div className="password-wrapper">
              <input
                id="password"
                type={showPassword ? "text" : "password"}
                placeholder="Masukkan kata sandi"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                autoComplete="current-password"
                required
              />
              <button
                type="button"
                className="password-toggle"
                aria-label={showPassword ? "Sembunyikan kata sandi" : "Tampilkan kata sandi"}
                onClick={() => setShowPassword(!showPassword)}
              >
                {showPassword ? <EyeOff size={22} /> : <Eye size={22} />}
              </button>
            </div>

            <div className="login-options">
              <label className="remember-me">
                <input
                  type="checkbox"
                  name="rememberMe"
                  checked={rememberMe}
                  onChange={(e) => setRememberMe(e.target.checked)}
                />
                Ingat saya
              </label>
            </div>

            {error && (
              <p className="login-inline-error" role="alert">
                {error}
              </p>
            )}
            {message && (
              <p className="login-inline-error" role="status">
                {message}
              </p>
            )}

            <button type="submit" className="login-button" disabled={isSubmitting}>
              {isSubmitting ? "Memproses..." : "Masuk"}
            </button>
          </form>
        </section>
      </div>
    </main>
  );
}
