
/* =========================
   DATA BARANG (DUMMY)
========================= */

const daftarBarang = [
    {
        idBarang: 1,
        namaBarang: "Laptop ASUS TUF Gaming",
        merek: "ASUS",
        tipe: "TUF Gaming F15",
        kategori: "Elektronik",
        kondisi: "Baik",
        stok: 5,
        tarifPeminjaman: 50000,
        gambar: "💻"
    },
    {
        idBarang: 2,
        namaBarang: "Proyektor Epson EB-E01",
        merek: "Epson",
        tipe: "EB-E01",
        kategori: "Elektronik",
        kondisi: "Baik",
        stok: 3,
        tarifPeminjaman: 75000,
        gambar: "📽️"
    },
    {
        idBarang: 3,
        namaBarang: "Kursi Kantor",
        merek: "Futura",
        tipe: "Kursi Ergonomis",
        kategori: "Furniture",
        kondisi: "Baik",
        stok: 8,
        tarifPeminjaman: 10000,
        gambar: "🪑"
    },
    {
        idBarang: 4,
        namaBarang: "Printer Canon PIXMA",
        merek: "Canon",
        tipe: "PIXMA",
        kategori: "Elektronik",
        kondisi: "Baik",
        stok: 1,
        tarifPeminjaman: 25000,
        gambar: "🖨️"
    },
    {
        idBarang: 5,
        namaBarang: "Whiteboard",
        merek: "Krisbow",
        tipe: "Whiteboard Stand",
        kategori: "Peralatan Kantor",
        kondisi: "Baik",
        stok: 10,
        tarifPeminjaman: 15000,
        gambar: "📋"
    },
    {
        idBarang: 6,
        namaBarang: "Mic Condenser",
        merek: "Fifine",
        tipe: "K669B",
        kategori: "Elektronik",
        kondisi: "Baik",
        stok: 6,
        tarifPeminjaman: 30000,
        gambar: "🎤"
    },
    {
        idBarang: 7,
        namaBarang: "Speaker Bluetooth",
        merek: "JBL",
        tipe: "Portable Speaker",
        kategori: "Elektronik",
        kondisi: "Baik",
        stok: 2,
        tarifPeminjaman: 20000,
        gambar: "🔊"
    },
    {
        idBarang: 8,
        namaBarang: "Kabel Roll",
        merek: "Uticon",
        tipe: "Kabel Roll 10 Meter",
        kategori: "Lainnya",
        kondisi: "Baik",
        stok: 7,
        tarifPeminjaman: 10000,
        gambar: "🔌"
    }
];


/* =========================
   DOM ELEMENTS
========================= */

const productGrid = document.getElementById("productGrid");
const searchInput = document.getElementById("searchInput");
const sortSelect = document.getElementById("sortSelect");
const categoryButtons = document.querySelectorAll(".category-btn");
const filterButton = document.getElementById("filterButton");


/* =========================
   STATE
========================= */

let kategoriAktif = "Semua";
let hanyaTersedia = false;


/* =========================
   FORMAT RUPIAH
========================= */

function formatRupiah(nominal) {
    return new Intl.NumberFormat("id-ID", {
        style: "currency",
        currency: "IDR",
        maximumFractionDigits: 0
    }).format(nominal);
}


/* =========================
   STATUS STOK
========================= */

function getStatusStok(stok) {

    if (stok === 0) {
        return {
            teks: "Stok Habis",
            className: "status-empty",
            stockClass: "stock-empty"
        };
    }

    if (stok <= 2) {
        return {
            teks: "Stok Terbatas",
            className: "status-limited",
            stockClass: "stock-low"
        };
    }

    return {
        teks: "Tersedia",
        className: "status-available",
        stockClass: ""
    };
}


/* =========================
   MENAMPILKAN BARANG
========================= */

function tampilkanBarang(data) {

    productGrid.innerHTML = "";

    if (data.length === 0) {

        productGrid.innerHTML = `
            <div class="empty-result">
                <h3>Barang tidak ditemukan</h3>
                <p>Coba gunakan kata kunci atau kategori lain.</p>
            </div>
        `;

        return;
    }

    data.forEach(barang => {

        const status = getStatusStok(barang.stok);

        const card = document.createElement("article");
        card.className = "product-card";

        card.innerHTML = `
            <div class="product-image">
                <span class="image-placeholder">
                    ${barang.gambar}
                </span>
            </div>

            <div class="product-status ${status.className}">
                ${status.teks}
            </div>

            <h3 class="product-name">
                ${barang.namaBarang}
            </h3>

            <div class="product-detail">
                <p>
                    Merek:
                    <strong>${barang.merek}</strong>
                </p>

                <p>
                    Tipe:
                    <strong>${barang.tipe}</strong>
                </p>

                <p>
                    Kondisi:
                    <strong>${barang.kondisi}</strong>
                </p>
            </div>

            <div class="stock-info">
                <span>Stok:</span>

                <strong class="${status.stockClass}">
                    ${barang.stok} unit
                </strong>
            </div>

            <div class="product-detail">
                <p>
                    Tarif:
                    <strong>
                        ${formatRupiah(barang.tarifPeminjaman)}
                    </strong>
                </p>
            </div>

            <button
                class="borrow-button"
                data-id="${barang.idBarang}"
                ${barang.stok === 0 ? "disabled" : ""}
            >
                ${barang.stok === 0
                    ? "Stok Habis"
                    : "Ajukan Peminjaman"}
            </button>
        `;

        productGrid.appendChild(card);

    });

}


/* =========================
   SEARCH, CATEGORY & SORT
========================= */

function filterDanSortBarang() {

    const keyword = searchInput.value.toLowerCase().trim();

    let hasil = daftarBarang.filter(barang => {

        const cocokKategori =
            kategoriAktif === "Semua" ||
            barang.kategori === kategoriAktif;

        const cocokPencarian =
            barang.namaBarang.toLowerCase().includes(keyword) ||
            barang.merek.toLowerCase().includes(keyword) ||
            barang.tipe.toLowerCase().includes(keyword) ||
            barang.kategori.toLowerCase().includes(keyword);

        const cocokStok =
            !hanyaTersedia || barang.stok > 0;

        return cocokKategori &&
               cocokPencarian &&
               cocokStok;

    });


    /* SORTING */

    const jenisSort = sortSelect.value;

    if (jenisSort === "stock-high") {

        hasil.sort((a, b) => b.stok - a.stok);

    } else if (jenisSort === "stock-low") {

        hasil.sort((a, b) => a.stok - b.stok);

    } else if (jenisSort === "name") {

        hasil.sort((a, b) =>
            a.namaBarang.localeCompare(b.namaBarang)
        );

    }


    tampilkanBarang(hasil);

}


/* =========================
   CATEGORY BUTTON
========================= */

categoryButtons.forEach(button => {

    button.addEventListener("click", () => {

        categoryButtons.forEach(btn => {
            btn.classList.remove("active");
        });

        button.classList.add("active");

        kategoriAktif = button.dataset.category;

        filterDanSortBarang();

    });

});


/* =========================
   SEARCH EVENT
========================= */

searchInput.addEventListener("input", () => {
    filterDanSortBarang();
});


/* =========================
   SORT EVENT
========================= */

sortSelect.addEventListener("change", () => {
    filterDanSortBarang();
});


/* =========================
   STOCK FILTER BUTTON
========================= */

filterButton.addEventListener("click", () => {

    hanyaTersedia = !hanyaTersedia;

    filterButton.textContent = hanyaTersedia
        ? "☷ Filter: Tersedia"
        : "☷ Filter";

    filterButton.classList.toggle("active", hanyaTersedia);

    filterDanSortBarang();

});


/* =========================
   BORROW BUTTON
========================= */

productGrid.addEventListener("click", event => {

    const button = event.target.closest(".borrow-button");

    if (!button || button.disabled) {
        return;
    }

    const idBarang = Number(button.dataset.id);

    const barang = daftarBarang.find(
        item => item.idBarang === idBarang
    );

    if (barang) {

        alert(
            `Anda memilih ${barang.namaBarang}.\n\n` +
            `Pengajuan peminjaman akan diintegrasikan ` +
            `dengan backend pada tahap berikutnya.`
        );

    }

});


/* =========================
   INITIAL DISPLAY
========================= */

filterDanSortBarang();
/* =========================
   MODAL DETAIL BARANG
========================= */

const detailModal = document.getElementById("detailModal");
const closeModal = document.getElementById("closeModal");

const modalImage = document.getElementById("modalImage");
const modalStatus = document.getElementById("modalStatus");
const modalName = document.getElementById("modalName");
const modalBrand = document.getElementById("modalBrand");
const modalType = document.getElementById("modalType");
const modalCategory = document.getElementById("modalCategory");
const modalCondition = document.getElementById("modalCondition");
const modalStock = document.getElementById("modalStock");
const modalPrice = document.getElementById("modalPrice");
const modalBorrowButton = document.getElementById("modalBorrowButton");

let barangTerpilih = null;


/* MEMBUKA DETAIL BARANG */

productGrid.addEventListener("click", event => {

    // Jika tombol peminjaman yang diklik, jangan buka modal detail
    if (event.target.closest(".borrow-button")) {
        return;
    }

    const card = event.target.closest(".product-card");

    if (!card) {
        return;
    }

    // Ambil ID barang dari tombol dalam kartu
    const button = card.querySelector(".borrow-button");

    if (!button) {
        return;
    }

    const idBarang = Number(button.dataset.id);

    barangTerpilih = daftarBarang.find(
        barang => barang.idBarang === idBarang
    );

    if (!barangTerpilih) {
        return;
    }

    const status = getStatusStok(barangTerpilih.stok);

    // Isi informasi modal
    modalImage.textContent = barangTerpilih.gambar;
    modalStatus.textContent = status.teks;
    modalStatus.className = `product-status ${status.className}`;

    modalName.textContent = barangTerpilih.namaBarang;
    modalBrand.textContent = barangTerpilih.merek;
    modalType.textContent = barangTerpilih.tipe;
    modalCategory.textContent = barangTerpilih.kategori;
    modalCondition.textContent = barangTerpilih.kondisi;
    modalStock.textContent = `${barangTerpilih.stok} unit`;
    modalPrice.textContent = formatRupiah(
        barangTerpilih.tarifPeminjaman
    );

    // Atur tombol peminjaman
    modalBorrowButton.disabled = barangTerpilih.stok === 0;

    modalBorrowButton.textContent =
        barangTerpilih.stok === 0
            ? "Stok Habis"
            : "Ajukan Peminjaman";

    // Tampilkan modal
    detailModal.classList.add("show");

});


/* MENUTUP MODAL */

function tutupModal() {
    detailModal.classList.remove("show");
}

closeModal.addEventListener("click", tutupModal);


/* KLIK AREA LUAR MODAL */

detailModal.addEventListener("click", event => {

    if (event.target === detailModal) {
        tutupModal();
    }

});


/* TOMBOL ESC */

document.addEventListener("keydown", event => {

    if (event.key === "Escape") {
        tutupModal();
    }

});


/* TOMBOL PEMINJAMAN DI MODAL */

modalBorrowButton.addEventListener("click", () => {

    if (!barangTerpilih || barangTerpilih.stok === 0) {
        return;
    }

    alert(
        `Anda memilih ${barangTerpilih.namaBarang}.\n\n` +
        `Form pengajuan peminjaman akan dibuat pada tahap berikutnya.`
    );

    tutupModal();

});