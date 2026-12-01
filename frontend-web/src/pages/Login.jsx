import { useState, useEffect } from "react";

import {
  Mail,
  LockKeyhole,
  Eye,
  EyeOff,
  X,
  ArrowLeft,
  ShieldCheck,
  KeyRound,
  CheckCircle
} from "lucide-react";

import { useNavigate } from "react-router-dom";

import RegisterModal from "../components/RegisterModal";

import "./Login.css";

export default function Login() {

  const navigate = useNavigate();

  /* =========================
     STATE LOGIN
  ========================= */

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);

  /* =========================
     STATE REGISTRASI
  ========================= */

  const [showRegister, setShowRegister] = useState(false);

  /* =========================
     STATE LUPA KATA SANDI
  ========================= */

  const [showForgot, setShowForgot] = useState(false);
  const [forgotStep, setForgotStep] = useState(1);

  const [resetEmail, setResetEmail] = useState("");
  const [otp, setOtp] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");

  const [showNewPassword, setShowNewPassword] =
    useState(false);

  const [showConfirmPassword, setShowConfirmPassword] =
    useState(false);

  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  /* =========================
     LOGIN ADMIN DEMO
  ========================= */

  const handleLogin = (e) => {

    e.preventDefault();

    if (
      email === "admin@koperasikita.id" &&
      password === "admin123"
    ) {

      sessionStorage.setItem("adminDemo", "true");

      navigate("/dashboard", { replace: true });

    } else {

      alert("Email atau kata sandi salah.");

    }
  };

  /* =========================
     BUKA REGISTRASI
  ========================= */

  const openRegister = () => {

    setShowForgot(false);
    setShowRegister(true);

  };

  /* TUTUP REGISTRASI */

  const closeRegister = () => {

    setShowRegister(false);

  };

  /* =========================
     BUKA LUPA KATA SANDI
  ========================= */

  const openForgot = () => {

    setShowRegister(false);
    setForgotStep(1);
    setResetEmail(email);
    setOtp("");
    setNewPassword("");
    setConfirmPassword("");
    setShowNewPassword(false);
    setShowConfirmPassword(false);
    setError("");
    setMessage("");
    setShowForgot(true);

  };

  /* TUTUP POP-UP */

  const closeForgot = () => {

    setShowForgot(false);
    setForgotStep(1);
    setResetEmail("");
    setOtp("");
    setNewPassword("");
    setConfirmPassword("");
    setShowNewPassword(false);
    setShowConfirmPassword(false);
    setError("");
    setMessage("");

  };

  /* TUTUP DENGAN TOMBOL ESC */

  useEffect(() => {

    if (!showForgot) return;

    const handleEscape = (e) => {

      if (e.key === "Escape") {

        closeForgot();

      }

    };

    window.addEventListener("keydown", handleEscape);

    return () => {

      window.removeEventListener("keydown", handleEscape);

    };

  }, [showForgot]);

  /* =========================
     STEP 1: EMAIL DEMO
  ========================= */

  const handleSendOtp = (e) => {

    e.preventDefault();

    setError("");
    setMessage("");

    if (
      resetEmail.trim().toLowerCase() !==
      "admin@koperasikita.id"
    ) {

      setError("Gunakan alamat email admin demo.");
      return;

    }

    setOtp("");
    setForgotStep(2);

  };

  /* =========================
     STEP 2: VERIFIKASI OTP
  ========================= */

  const handleVerifyOtp = (e) => {

    e.preventDefault();

    setError("");
    setMessage("");

    if (otp.length !== 6) {

      setError("Masukkan 6 digit kode verifikasi.");
      return;

    }

    if (otp !== "123456") {

      setError("Kode verifikasi demo tidak sesuai.");
      return;

    }

    setForgotStep(3);

  };

  /* KIRIM ULANG OTP */

  const handleResendOtp = () => {

    setOtp("");
    setError("");
    setMessage("Kode simulasi tersedia kembali: 123456.");

  };

  /* =========================
     STEP 3: RESET PASSWORD
  ========================= */

  const handleResetPassword = (e) => {

    e.preventDefault();

    setError("");

    if (newPassword.length < 8) {

      setError("Kata sandi minimal 8 karakter.");
      return;

    }

    if (newPassword !== confirmPassword) {

      setError("Konfirmasi kata sandi tidak sesuai.");
      return;

    }

    /*
      SIMULASI FRONTEND.
      Kata sandi tidak disimpan ke localStorage.
      Reset sebenarnya membutuhkan backend.
    */

    setNewPassword("");
    setConfirmPassword("");
    setForgotStep(4);

  };

  /* =========================
     KEMBALI KE STEP SEBELUMNYA
  ========================= */

  const handleBack = () => {

    setError("");
    setMessage("");

    if (forgotStep === 1) {

      closeForgot();

    } else {

      if (forgotStep === 3) {

        setNewPassword("");
        setConfirmPassword("");
        setOtp("");

      }

      setForgotStep((prev) => prev - 1);

    }

  };

  return (

    <main className="login-page">

      <div
        className="login-container"
        inert={showForgot || showRegister ? true : undefined}
      >

        {/* =========================
            PANEL KIRI
        ========================= */}

        <section className="brand-panel">

          <div className="brand-content">

            <svg
              className="brand-logo"
              viewBox="0 0 100 115"
            >

              <defs>

                <linearGradient
                  id="shieldGradient"
                  x1="0"
                  y1="0"
                  x2="1"
                  y2="1"
                >

                  <stop
                    offset="0%"
                    stopColor="#00D5B8"
                  />

                  <stop
                    offset="100%"
                    stopColor="#007F78"
                  />

                </linearGradient>

              </defs>

              <path
                d="M50 5 Q70 17 94 20 L94 55
                   Q94 85 50 109
                   Q6 85 6 55 L6 20 Q30 17 50 5Z"
                fill="url(#shieldGradient)"
                stroke="white"
                strokeWidth="5"
              />

              <path
                d="M28 55 L44 71 L73 41"
                fill="none"
                stroke="white"
                strokeWidth="8"
                strokeLinejoin="round"
              />

            </svg>

            <div className="brand-text">

              <h1>KoperasiKita</h1>

              <p>

                Koperasi Mahasiswa &amp;

                <br />

                Ekosistem Kampus

              </p>

            </div>

          </div>

          {/* GELOMBANG HIJAU */}

          <svg
            className="brand-wave"
            viewBox="0 0 600 240"
            preserveAspectRatio="none"
          >

            <path
              d="M0 160 C150 20 220 230 370 110
                 S530 0 600 10 V240 H0Z"
              fill="#208C8B"
              opacity="0.65"
            />

            <path
              d="M0 185 C150 70 240 250 400 145
                 S550 75 600 65 V240 H0Z"
              fill="#38B4AB"
              opacity="0.5"
            />

          </svg>

        </section>

        {/* =========================
            PANEL LOGIN KANAN
        ========================= */}

        <section className="form-panel">

          <h2>Login Admin</h2>

          <p className="login-subtitle">

            Masuk untuk mengelola sistem koperasi.

          </p>

          <form onSubmit={handleLogin}>

            {/* EMAIL ADMIN */}

            <label
              htmlFor="email"
              className="field-label"
            >

              <Mail size={20} />

              Email Admin

            </label>

            <input
              id="email"
              type="email"
              placeholder="admin@koperasikita.id"
              value={email}
              onChange={(e) =>
                setEmail(e.target.value)
              }
              autoComplete="username"
              required
            />

            {/* KATA SANDI */}

            <label
              htmlFor="password"
              className="field-label"
            >

              <LockKeyhole size={20} />

              Kata Sandi

            </label>

            <div className="password-wrapper">

              <input
                id="password"
                type={showPassword ? "text" : "password"}
                placeholder="Masukkan kata sandi"
                value={password}
                onChange={(e) =>
                  setPassword(e.target.value)
                }
                autoComplete="current-password"
                required
              />

              <button
                type="button"
                className="password-toggle"
                aria-label={
                  showPassword
                    ? "Sembunyikan kata sandi"
                    : "Tampilkan kata sandi"
                }
                onClick={() =>
                  setShowPassword(!showPassword)
                }
              >

                {showPassword
                  ? <EyeOff size={22} />
                  : <Eye size={22} />
                }

              </button>

            </div>

            {/* INGAT SAYA DAN LUPA PASSWORD */}

            <div className="login-options">

              <label className="remember-me">

                <input type="checkbox" />

                Ingat saya

              </label>

              <button
                type="button"
                className="forgot-password"
                onClick={openForgot}
              >

                Lupa kata sandi?

              </button>

            </div>

            {/* TOMBOL MASUK */}

            <button
              type="submit"
              className="login-button"
            >

              Masuk

            </button>

            {/* =========================
                BELUM PUNYA AKUN
            ========================= */}

            <div className="login-register">

              <span>Belum punya akun?</span>

              <button
                type="button"
                onClick={openRegister}
              >

                Buat akun

              </button>

            </div>

          </form>

        </section>

      </div>

      {/* =========================
          POP-UP LUPA KATA SANDI
      ========================= */}

      {showForgot && (

        <div
          className="forgot-overlay"
          onClick={closeForgot}
        >

          <section
            className="forgot-modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="forgot-title"
            onClick={(e) => e.stopPropagation()}
          >

            {/* TOMBOL TUTUP */}

            <button
              type="button"
              className="forgot-close"
              aria-label="Tutup pop-up"
              onClick={closeForgot}
            >

              <X size={23} />

            </button>

            {/* INDIKATOR STEP */}

            {forgotStep < 4 && (

              <div className="forgot-progress">

                {[1, 2, 3].map((step) => (

                  <span
                    key={step}
                    className={
                      step <= forgotStep ? "active" : ""
                    }
                  />

                ))}

              </div>

            )}

            {/* =========================
                STEP 1: MASUKKAN EMAIL
            ========================= */}

            {forgotStep === 1 && (

              <>

                <div className="forgot-icon">

                  <LockKeyhole size={34} />

                </div>

                <h2 id="forgot-title">

                  Lupa Kata Sandi?

                </h2>

                <p className="forgot-subtitle">

                  Masukkan alamat email akun Anda
                  untuk mengatur ulang kata sandi.

                </p>

                <form
                  className="forgot-form"
                  onSubmit={handleSendOtp}
                >

                  <label htmlFor="reset-email">

                    <Mail size={18} />

                    Alamat Email

                  </label>

                  <input
                    id="reset-email"
                    type="email"
                    placeholder="admin@koperasikita.id"
                    value={resetEmail}
                    onChange={(e) => {

                      setResetEmail(e.target.value);
                      setError("");

                    }}
                    autoFocus
                    required
                  />

                  {error && (

                    <p
                      className="forgot-error"
                      role="alert"
                    >

                      {error}

                    </p>

                  )}

                  <button
                    type="submit"
                    className="forgot-primary"
                  >

                    Kirim Kode Verifikasi

                  </button>

                </form>

              </>

            )}

            {/* =========================
                STEP 2: VERIFIKASI OTP
            ========================= */}

            {forgotStep === 2 && (

              <>

                <div className="forgot-icon">

                  <ShieldCheck size={36} />

                </div>

                <h2 id="forgot-title">

                  Verifikasi Kode OTP

                </h2>

                <p className="forgot-subtitle">

                  Masukkan 6 digit kode verifikasi
                  untuk akun:

                </p>

                <p className="forgot-email">

                  {resetEmail}

                </p>

                <div className="forgot-demo-note">

                  Kode OTP demo: <strong>123456</strong>

                  <br />

                  Tidak ada email yang benar-benar dikirim.

                </div>

                <form
                  className="forgot-form"
                  onSubmit={handleVerifyOtp}
                >

                  <label htmlFor="forgot-otp">

                    Kode Verifikasi

                  </label>

                  <input
                    id="forgot-otp"
                    className="forgot-otp"
                    type="text"
                    inputMode="numeric"
                    maxLength={6}
                    placeholder="000000"
                    value={otp}
                    onChange={(e) => {

                      setOtp(
                        e.target.value.replace(/\D/g, "")
                      );

                      setError("");

                    }}
                    autoFocus
                    required
                  />

                  {error && (

                    <p
                      className="forgot-error"
                      role="alert"
                    >

                      {error}

                    </p>

                  )}

                  {message && (

                    <p
                      className="forgot-message"
                      role="status"
                    >

                      {message}

                    </p>

                  )}

                  <button
                    type="button"
                    className="forgot-resend"
                    onClick={handleResendOtp}
                  >

                    Kirim ulang kode

                  </button>

                  <button
                    type="submit"
                    className="forgot-primary"
                  >

                    Verifikasi

                  </button>

                </form>

              </>

            )}

            {/* =========================
                STEP 3: KATA SANDI BARU
            ========================= */}

            {forgotStep === 3 && (

              <>

                <div className="forgot-icon">

                  <KeyRound size={34} />

                </div>

                <h2 id="forgot-title">

                  Atur Ulang Kata Sandi

                </h2>

                <p className="forgot-subtitle">

                  Buat contoh kata sandi baru
                  dengan minimal 8 karakter.

                </p>

                <form
                  className="forgot-form"
                  onSubmit={handleResetPassword}
                >

                  <label htmlFor="new-password">

                    <LockKeyhole size={18} />

                    Kata Sandi Baru

                  </label>

                  <div className="forgot-password-wrapper">

                    <input
                      id="new-password"
                      type={
                        showNewPassword
                          ? "text"
                          : "password"
                      }
                      placeholder="Minimal 8 karakter"
                      value={newPassword}
                      onChange={(e) => {

                        setNewPassword(e.target.value);
                        setError("");

                      }}
                      autoComplete="new-password"
                      autoFocus
                      required
                    />

                    <button
                      type="button"
                      className="forgot-eye"
                      aria-label={
                        showNewPassword
                          ? "Sembunyikan kata sandi"
                          : "Tampilkan kata sandi"
                      }
                      onClick={() =>
                        setShowNewPassword(
                          !showNewPassword
                        )
                      }
                    >

                      {showNewPassword
                        ? <EyeOff size={20} />
                        : <Eye size={20} />
                      }

                    </button>

                  </div>

                  <label htmlFor="confirm-password">

                    <LockKeyhole size={18} />

                    Konfirmasi Kata Sandi

                  </label>

                  <div className="forgot-password-wrapper">

                    <input
                      id="confirm-password"
                      type={
                        showConfirmPassword
                          ? "text"
                          : "password"
                      }
                      placeholder="Ulangi kata sandi baru"
                      value={confirmPassword}
                      onChange={(e) => {

                        setConfirmPassword(e.target.value);
                        setError("");

                      }}
                      autoComplete="new-password"
                      required
                    />

                    <button
                      type="button"
                      className="forgot-eye"
                      aria-label={
                        showConfirmPassword
                          ? "Sembunyikan kata sandi"
                          : "Tampilkan kata sandi"
                      }
                      onClick={() =>
                        setShowConfirmPassword(
                          !showConfirmPassword
                        )
                      }
                    >

                      {showConfirmPassword
                        ? <EyeOff size={20} />
                        : <Eye size={20} />
                      }

                    </button>

                  </div>

                  {error && (

                    <p
                      className="forgot-error"
                      role="alert"
                    >

                      {error}

                    </p>

                  )}

                  <button
                    type="submit"
                    className="forgot-primary"
                  >

                    Reset Kata Sandi

                  </button>

                </form>

              </>

            )}

            {/* =========================
                STEP 4: KONFIRMASI
            ========================= */}

            {forgotStep === 4 && (

              <>

                <div className="forgot-icon success">

                  <CheckCircle size={45} />

                </div>

                <h2 id="forgot-title">

                  Simulasi Berhasil!

                </h2>

                <p className="forgot-subtitle">

                  Alur pengaturan ulang kata sandi
                  berhasil diselesaikan.

                </p>

                <div className="forgot-demo-note">

                  Kata sandi login sebenarnya belum
                  berubah karena backend autentikasi
                  belum terhubung.

                </div>

                <button
                  type="button"
                  className="forgot-primary"
                  onClick={closeForgot}
                >

                  Kembali ke Login

                </button>

              </>

            )}

            {/* TOMBOL KEMBALI */}

            {forgotStep < 4 && (

              <button
                type="button"
                className="forgot-back"
                onClick={handleBack}
              >

                <ArrowLeft size={17} />

                {forgotStep === 1
                  ? "Kembali ke Login"
                  : "Kembali"
                }

              </button>

            )}

          </section>

        </div>

      )}

      {/* =========================
          POP-UP REGISTRASI AKUN
      ========================= */}

      {showRegister && (

        <RegisterModal
          onClose={closeRegister}
        />

      )}

    </main>

  );

}