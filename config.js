// Tetapan paparan pelanggan Atom Egg Shop (Android 2)
window.CDS_CONFIG = {
  slideSeconds: 20,        // masa setiap slide promosi
  refreshMinutes: 5,       // semak gambar baru/diganti setiap berapa minit
  shopName: "Atom Egg Shop",
  logo: "assets/logo.jpg", // letak logo di sini
  qr: "assets/qr.png",     // letak QR di sini
  promoSource: "manifest", // "manifest" = promo/manifest.json, "github" = senarai terus dari folder GitHub
  github: { owner: "", repo: "", folder: "promo", branch: "main" },
  ws: "",                  // alamat Android 1, contoh "192.168.1.50:8080". Kosong = mod demo
  welcome: "Selamat datang ke Atom Egg Shop"
};
