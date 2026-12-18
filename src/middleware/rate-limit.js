/* Pembatas percobaan sederhana berbasis memori untuk endpoint autentikasi. */
function buatPembatas({ windowMs = 5 * 60 * 1000, max = 20, message = "Terlalu banyak percobaan. Coba lagi nanti." } = {}) {
  const catatan = new Map();

  const pembersih = setInterval(() => {
    const sekarang = Date.now();
    for (const [kunci, nilai] of catatan) {
      if (nilai.resetPada <= sekarang) catatan.delete(kunci);
    }
  }, Math.min(windowMs, 60 * 1000));
  if (typeof pembersih.unref === "function") pembersih.unref();

  function kunciKlien(req) {
    if (req.ip) return req.ip;
    const forwarded = String(req.headers["x-forwarded-for"] || "").split(",").pop().trim();
    return forwarded || req.socket?.remoteAddress || "unknown";
  }

  return function pembatas(req, res, next) {
    const kunci = kunciKlien(req);
    const sekarang = Date.now();
    let data = catatan.get(kunci);
    if (!data || data.resetPada <= sekarang) {
      data = { jumlah: 0, resetPada: sekarang + windowMs };
      catatan.set(kunci, data);
    }
    data.jumlah += 1;

    if (data.jumlah > max) {
      res.setHeader("Retry-After", String(Math.ceil((data.resetPada - sekarang) / 1000)));
      return res.status(429).json({ error: message });
    }
    return next();
  };
}

module.exports = { buatPembatas };
