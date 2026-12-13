import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import {
  CheckCircle2,
  MapPin,
  Clock,
  Store,
  ShieldCheck,
  Package,
  X
} from "lucide-react";

import { rupiah } from "../utils/format";

import { apiRequest } from "../api/client";

import "./PublicPayment.css";



export default function PublicPayment() {
  const { token } = useParams();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [paid, setPaid] = useState(false);
  const [receipt, setReceipt] = useState(null);

  useEffect(() => {
    let aktif = true;

    apiRequest(`/v2/public/qris/${encodeURIComponent(token)}`, { auth: false })
      .then((data) => {
        if (aktif) {
          setOrder(data);
          if (["confirmed", "completed"].includes(data.status)) {
            setPaid(true);
            setReceipt({
              kode: data.kode,
              total: data.total,
              referensi: data.referensi || "Sudah dibayar"
            });
          }
        }
      })
      .catch((err) => {
        if (aktif) setError(err?.message || "QRIS tidak ditemukan.");
      })
      .finally(() => {
        if (aktif) setLoading(false);
      });

    return () => {
      aktif = false;
    };
  }, [token]);

  /* Pantau status pembayaran otomatis. */
  useEffect(() => {
    if (paid) return undefined;

    const timer = setInterval(async () => {
      try {
        const data = await apiRequest(
          `/v2/public/qris/${encodeURIComponent(token)}`,
          { auth: false }
        );

        setOrder(data);

        if (["confirmed", "completed"].includes(data.status)) {
          setPaid(true);
          setReceipt({
            kode: data.kode,
            total: data.total,
            referensi: data.referensi || "Sudah dibayar"
          });
        }
      } catch {
        /* coba lagi */
      }
    }, 4000);

    return () => clearInterval(timer);
  }, [token, paid]);

  if (loading) {
    return (
      <div className="public-pay-page">
        <div className="public-pay-loading">Memuat QRIS...</div>
      </div>
    );
  }

  if (error && !order) {
    return (
      <div className="public-pay-page">
        <section className="public-pay-card public-pay-error">
          <X size={42} />
          <h1>QRIS tidak valid</h1>
          <p>{error}</p>
        </section>
      </div>
    );
  }

  return (
    <div className="public-pay-page">
      <section className="public-pay-card">
        <div className="public-pay-brand">
          <div className="public-pay-logo">
            <ShieldCheck size={30} />
          </div>
          <div>
            <strong>KoperasiKita</strong>
            <span>Pembayaran QRIS · Simulasi internal</span>
          </div>
        </div>

        {!paid ? (
          <>
            <div className="public-pay-title">
              <span>Total Pembayaran</span>
              <h1>{rupiah(order.total)}</h1>
              <p>{order.kode}</p>
            </div>

            <div className="public-pay-store">
              <Store size={18} />
              <div>
                <strong>{order.lapak || "Lapak KoperasiKita"}</strong>
                <span>{order.penjual}</span>
              </div>
            </div>

            <div className="public-pay-items">
              {order.items.map((item, index) => (
                <div className="public-pay-item" key={`${item.nama}-${index}`}>
                  <div className="public-pay-thumb">
                    {item.gambarUrl ? (
                      <img src={item.gambarUrl} alt={item.nama} />
                    ) : (
                      <Package size={20} />
                    )}
                  </div>
                  <div>
                    <strong>{item.nama}</strong>
                    <span>
                      {item.jumlah}× {rupiah(item.harga)}
                    </span>
                  </div>
                  <strong>{rupiah(item.subtotal)}</strong>
                </div>
              ))}
            </div>

            <div className="public-pay-meta">
              <div>
                <MapPin size={15} />
                <span>{order.lokasiAmbil || order.lapak || "-"}</span>
              </div>
              <div>
                <Clock size={15} />
                <span>{order.jamAmbil || "Sesuai kesepakatan"}</span>
              </div>
              <div>
                <ShieldCheck size={15} />
                <span>{order.pengambilan || "Ambil di lapak"}</span>
              </div>
            </div>

            {order.catatan && (
              <p className="public-pay-note">Catatan: {order.catatan}</p>
            )}

            {error && <p className="public-pay-alert">{error}</p>}

            {order.bisaDibayar === false ? (
              <p className="public-pay-alert">
                Pesanan ini sudah dibayar atau tidak dapat dibayar lagi.
              </p>
            ) : (
              <div className="public-pay-qris-note">
                <strong>Pembayaran QRIS</strong>
                <p>
                  Pindai QR ini dari menu <b>Bayar QRIS</b> di aplikasi
                  KoperasiKita. Pembayaran tercatat otomatis setelah dikonfirmasi
                  lewat aplikasi.
                </p>
              </div>
            )}

            <p className="public-pay-hint">
              QRIS ini adalah simulasi internal KoperasiKita, bukan QRIS berlisensi.
            </p>
          </>
        ) : (
          <div className="public-pay-success">
            <div className="public-pay-success-icon">
              <CheckCircle2 size={44} />
            </div>
            <h1>Pembayaran Berhasil</h1>
            <p>Terima kasih. Pembayaran sudah dikonfirmasi.</p>

            <div className="public-pay-receipt">
              <div><span>Kode</span><strong>{receipt?.kode || order.kode}</strong></div>
              <div><span>Total</span><strong>{rupiah(receipt?.total || order.total)}</strong></div>
              <div><span>Penjual</span><strong>{order.penjual}</strong></div>
              <div><span>Referensi</span><strong>{receipt?.referensi || "-"}</strong></div>
            </div>

            <p className="public-pay-hint">
              Nota ini dapat ditunjukkan kepada penjual saat mengambil pesanan.
            </p>
          </div>
        )}
      </section>
    </div>
  );
}
