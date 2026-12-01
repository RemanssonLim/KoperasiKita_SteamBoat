import { useState, useEffect } from "react";
import {
  UserPlus,
  User,
  Mail,
  Phone,
  LockKeyhole,
  Eye,
  EyeOff,
  X,
  Clock,
  ArrowLeft
} from "lucide-react";

import "./RegisterModal.css";

export default function RegisterModal({ onClose }) {

  const [form, setForm] = useState({
    nama: "",
    email: "",
    telepon: "",
    password: "",
    confirmPassword: ""
  });

  const [showPassword, setShowPassword] =
    useState(false);

  const [showConfirmPassword, setShowConfirmPassword] =
    useState(false);

  const [error, setError] = useState("");
  const [success, setSuccess] = useState(false);

  /* TUTUP POP-UP DENGAN ESC */

  useEffect(() => {

    const handleEscape = (e) => {
      if (e.key === "Escape") {
        onClose();
      }
    };

    window.addEventListener("keydown", handleEscape);

    return () => {
      window.removeEventListener("keydown", handleEscape);
    };

  }, [onClose]);

  /* INPUT FORM */

  const handleChange = (e) => {

    const { name, value } = e.target;

    setForm((prev) => ({
      ...prev,
      [name]: value
    }));

    setError("");

  };

  /* REGISTRASI DEMO */

  const handleRegister = (e) => {

    e.preventDefault();
    setError("");

    if (!form.nama.trim()) {
      setError("Nama lengkap wajib diisi.");
      return;
    }

    if (!form.email.trim()) {
      setError("Alamat email wajib diisi.");
      return;
    }

    if (
      form.email.trim().toLowerCase() ===
      "admin@koperasikita.id"
    ) {
      setError("Email tersebut sudah digunakan.");
      return;
    }

    if (!/^\+?[0-9]{8,15}$/.test(form.telepon.trim())) {
      setError("Nomor telepon tidak valid.");
      return;
    }

    if (form.password.length < 8) {
      setError("Kata sandi minimal 8 karakter.");
      return;
    }

    if (form.password !== form.confirmPassword) {
      setError("Konfirmasi kata sandi tidak sesuai.");
      return;
    }

    /*
      REGISTRASI SIMULASI FRONTEND.

      Tidak membuat akun admin sebenarnya.
      Tidak menyimpan kata sandi ke localStorage.
      Tidak memberikan akses ke dashboard.
    */

    setForm((prev) => ({
      ...prev,
      password: "",
      confirmPassword: ""
    }));

    setSuccess(true);

  };

  return (

    <div
      className="register-overlay"
      onClick={onClose}
    >

      <section
        className="register-modal"
        role="dialog"
        aria-modal="true"
        aria-labelledby="register-title"
        onClick={(e) => e.stopPropagation()}
      >

        {/* TOMBOL TUTUP */}

        <button
          type="button"
          className="register-close"
          onClick={onClose}
          aria-label="Tutup registrasi"
        >
          <X size={23} />
        </button>

        {!success ? (

          <>

            {/* JUDUL REGISTRASI */}

            <div className="register-icon">
              <UserPlus size={32} />
            </div>

            <h2 id="register-title">
              Buat Akun
            </h2>

            <p className="register-subtitle">
              Ajukan pendaftaran akun untuk
              mengakses KoperasiKita.
            </p>

            <form
              className="register-form"
              onSubmit={handleRegister}
            >

              {/* NAMA LENGKAP */}

              <label htmlFor="register-name">
                <User size={17} />
                Nama Lengkap
              </label>

              <input
                id="register-name"
                name="nama"
                type="text"
                placeholder="Masukkan nama lengkap"
                value={form.nama}
                onChange={handleChange}
                autoComplete="name"
                autoFocus
                required
              />

              {/* EMAIL */}

              <label htmlFor="register-email">
                <Mail size={17} />
                Alamat Email
              </label>

              <input
                id="register-email"
                name="email"
                type="email"
                placeholder="Masukkan alamat email"
                value={form.email}
                onChange={handleChange}
                autoComplete="email"
                required
              />

              {/* NOMOR TELEPON */}

              <label htmlFor="register-phone">
                <Phone size={17} />
                Nomor Telepon
              </label>

              <input
                id="register-phone"
                name="telepon"
                type="tel"
                placeholder="08xxxxxxxxxx"
                value={form.telepon}
                onChange={handleChange}
                autoComplete="tel"
                required
              />

              {/* KATA SANDI */}

              <label htmlFor="register-password">
                <LockKeyhole size={17} />
                Kata Sandi
              </label>

              <div className="register-password-wrapper">

                <input
                  id="register-password"
                  name="password"
                  type={showPassword ? "text" : "password"}
                  placeholder="Minimal 8 karakter"
                  value={form.password}
                  onChange={handleChange}
                  autoComplete="new-password"
                  required
                />

                <button
                  type="button"
                  className="register-eye"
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
                    ? <EyeOff size={20} />
                    : <Eye size={20} />
                  }
                </button>

              </div>

              {/* KONFIRMASI KATA SANDI */}

              <label htmlFor="register-confirm-password">
                <LockKeyhole size={17} />
                Konfirmasi Kata Sandi
              </label>

              <div className="register-password-wrapper">

                <input
                  id="register-confirm-password"
                  name="confirmPassword"
                  type={
                    showConfirmPassword
                      ? "text"
                      : "password"
                  }
                  placeholder="Ulangi kata sandi"
                  value={form.confirmPassword}
                  onChange={handleChange}
                  autoComplete="new-password"
                  required
                />

                <button
                  type="button"
                  className="register-eye"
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

              {/* PESAN ERROR */}

              {error && (
                <p className="register-error" role="alert">
                  {error}
                </p>
              )}

              {/* INFORMASI PERSETUJUAN */}

              <div className="register-notice">

                <Clock size={19} />

                <p>
                  Akun pengurus memerlukan persetujuan
                  sebelum dapat mengakses sistem.
                </p>

              </div>

              {/* TOMBOL DAFTAR */}

              <button
                type="submit"
                className="register-primary"
              >
                Buat Akun
              </button>

            </form>

            <div className="register-footer">

              <span>Sudah punya akun?</span>

              <button
                type="button"
                onClick={onClose}
              >
                Masuk
              </button>

            </div>

          </>

        ) : (

          /* KONFIRMASI REGISTRASI */

          <div className="register-success">

            <div className="register-icon pending">
              <Clock size={40} />
            </div>

            <h2 id="register-title">
              Menunggu Persetujuan
            </h2>

            <p className="register-subtitle">
              Simulasi pendaftaran berhasil diselesaikan.
            </p>

            <div className="register-account-info">

              <span>Nama Lengkap</span>
              <strong>{form.nama}</strong>

              <span>Alamat Email</span>
              <strong>{form.email}</strong>

              <span>Status</span>

              <div className="register-status">
                Menunggu Persetujuan
              </div>

            </div>

            <p className="register-demo-note">
              Ini merupakan simulasi frontend.
              Akun belum dikirim ke server dan belum
              dapat digunakan untuk login.
            </p>

            <button
              type="button"
              className="register-primary"
              onClick={onClose}
            >
              <ArrowLeft size={18} />
              Kembali ke Login
            </button>

          </div>

        )}

      </section>

    </div>

  );
}