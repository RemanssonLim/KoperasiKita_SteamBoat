import { useState } from "react";
import {
  Bell,
  UserRound,
  ChevronDown,
  LogOut,
  Inbox
} from "lucide-react";

import { useNavigate } from "react-router-dom";
import { useKoperasi } from "../context/KoperasiContext";

export default function Header() {

  /* DATA PROFIL DARI CONTEXT */

  const {
    profile,
    tambahLog
  } = useKoperasi();

  /* STATE HEADER */

  const [showProfile, setShowProfile] =
    useState(false);

  const [showNotification, setShowNotification] =
    useState(false);

  const navigate = useNavigate();

  /* LOGOUT ADMIN */

  const handleLogout = () => {

    /* AUDIT LOG LOGOUT */

    tambahLog({
      modul: "Autentikasi",

      aktivitas: "Logout Admin",

      keterangan:
        `Admin demo ${profile.nama} ` +
        `keluar dari sistem KoperasiKita.`,

      status: "Berhasil"
    });

    /* HAPUS SESSION LOGIN */

    sessionStorage.removeItem("adminDemo");

    setShowProfile(false);
    setShowNotification(false);

    /* KEMBALI KE HALAMAN LOGIN */

    navigate("/", { replace: true });
  };

  return (
    <header className="admin-header">

      <div className="header-actions">

        {/* NOTIFIKASI */}

        <div className="header-wrapper">

          <button
            className="notification-button"
            aria-label="Notifikasi"
            aria-expanded={showNotification}
            onClick={() => {
              setShowNotification((prev) => !prev);
              setShowProfile(false);
            }}
          >
            <Bell size={23} />
          </button>

          {showNotification && (

            <div className="notification-dropdown">

              <h4>Notifikasi</h4>

              <div className="notification-empty">

                <Inbox size={30} />

                <p>Belum ada notifikasi</p>

              </div>

            </div>

          )}

        </div>

        <div className="header-divider" />

        {/* PROFIL ADMIN */}

        <div className="header-wrapper">

          <button
            className="admin-profile"
            aria-label="Profil Admin"
            aria-expanded={showProfile}
            onClick={() => {
              setShowProfile((prev) => !prev);
              setShowNotification(false);
            }}
          >

            <div className="profile-avatar">

              <UserRound size={25} fill="white" />

            </div>

            {/* NAMA DAN PERAN OTOMATIS */}

            <div className="profile-info">

              <strong>
                {profile.nama}
              </strong>

              <span>
                {profile.role}
              </span>

            </div>

            <ChevronDown size={19} />

          </button>

          {/* DROPDOWN PROFIL */}

          {showProfile && (

            <div className="profile-dropdown">

              <div className="dropdown-info">

                <strong>
                  {profile.nama}
                </strong>

                <p>
                  {profile.email}
                </p>

              </div>

              <button onClick={handleLogout}>

                <LogOut size={18} />

                Keluar

              </button>

            </div>

          )}

        </div>

      </div>

    </header>
  );
}