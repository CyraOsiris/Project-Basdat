
/* =========================
   DATA BARANG DARI DATABASE
========================= */

const daftarBarang = (
    window.daftarBarangDariServer || []
).map(barang => ({
    idBarang: barang.idBarang,
    namaBarang: barang.namaBarang,
    merek: barang.merek || "-",
    tipe: barang.tipe || "-",
    kategori: barang.kategori?.namaKategori || "Lainnya",
    kondisi: barang.kondisi || "-",
    stok: Number(barang.stok || 0),
    tarifPeminjaman: Number(barang.tarifPeminjaman || 0),
    gambar: "📦"
}));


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

/* =========================
   MODAL FORM PEMINJAMAN
========================= */

const loanModal = document.getElementById("loanModal");
const closeLoanModal = document.getElementById("closeLoanModal");

const loanForm = document.getElementById("loanForm");
const loanItemName = document.getElementById("loanItemName");
const loanOrganization = document.getElementById("loanOrganization");
const loanReturnDate = document.getElementById("loanReturnDate");
const loanQuantity = document.getElementById("loanQuantity");
const loanMessage = document.getElementById("loanMessage");
const submitLoanButton = document.getElementById("submitLoanButton");

let barangTerpilih = null;

/* =========================
   MEMBUKA FORM PEMINJAMAN
========================= */

function bukaFormPeminjaman(barang) {

    if (!barang || barang.stok <= 0) {
        return;
    }

    barangTerpilih = barang;

    // Tutup modal detail jika sedang terbuka
    detailModal.classList.remove("show");

    // Isi nama barang
    loanItemName.textContent = barang.namaBarang;

    // Atur batas jumlah barang
    loanQuantity.value = 1;
    loanQuantity.min = 1;
    loanQuantity.max = barang.stok;

    // Atur tanggal minimal menjadi hari ini
    const sekarang = new Date();
    const tahun = sekarang.getFullYear();
    const bulan = String(sekarang.getMonth() + 1).padStart(2, "0");
    const tanggal = String(sekarang.getDate()).padStart(2, "0");

    const hariIni = `${tahun}-${bulan}-${tanggal}`;

    loanReturnDate.min = hariIni;
    loanReturnDate.value = "";

    loanMessage.textContent = "";

    // Tampilkan form
    loanModal.classList.add("show");
}

/* =========================
   BORROW BUTTON DI KARTU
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
        bukaFormPeminjaman(barang);
    }

});

/* =========================
   BORROW BUTTON DI MODAL
========================= */

modalBorrowButton.addEventListener("click", () => {

    if (!barangTerpilih || barangTerpilih.stok === 0) {
        return;
    }

    bukaFormPeminjaman(barangTerpilih);

});

/* =========================
   MEMUAT ORGANISASI
========================= */

async function muatOrganisasi() {

    try {

        const response = await fetch(
            "/api/organisasi-peminjam"
        );

        if (!response.ok) {
            throw new Error("Gagal mengambil data organisasi");
        }

        const daftarOrganisasi = await response.json();

        loanOrganization.innerHTML = `
            <option value="">
                Pilih organisasi
            </option>
        `;

        daftarOrganisasi.forEach(organisasi => {

            const option = document.createElement("option");

            option.value = organisasi.idOrganisasi;
            option.textContent = organisasi.namaOrganisasi;

            loanOrganization.appendChild(option);

        });

    } catch (error) {

        loanOrganization.innerHTML = `
            <option value="">
                Gagal memuat organisasi
            </option>
        `;

        loanMessage.textContent =
            "Data organisasi gagal dimuat. Coba refresh halaman.";

        console.error(error);

    }

}

muatOrganisasi();

/* =========================
   SUBMIT FORM PEMINJAMAN
========================= */

loanForm.addEventListener("submit", async event => {

    event.preventDefault();

    if (!barangTerpilih) {
        return;
    }

    const idOrganisasi = Number(loanOrganization.value);
    const tanggalKembali = loanReturnDate.value;
    const jumlah = Number(loanQuantity.value);

    // Validasi jumlah
    if (
        jumlah < 1 ||
        jumlah > barangTerpilih.stok
    ) {
        loanMessage.textContent =
            `Jumlah harus antara 1 sampai ${barangTerpilih.stok}.`;

        return;
    }

    if (!idOrganisasi || !tanggalKembali) {
        loanMessage.textContent =
            "Organisasi dan tanggal kembali wajib diisi.";

        return;
    }

    const dataPengajuan = {
        idOrganisasi: idOrganisasi,
        tanggalRencanaKembali: tanggalKembali,
        daftarBarang: {
            [barangTerpilih.idBarang]: jumlah
        }
    };

    try {

        submitLoanButton.disabled = true;
        submitLoanButton.textContent = "Mengirim...";
        loanMessage.textContent = "";

        const response = await fetch(
            "/api/peminjaman/ajukan",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(dataPengajuan)
            }
        );

        const hasil = await response.text();

        if (!response.ok) {
            throw new Error(
                hasil || "Pengajuan peminjaman gagal."
            );
        }

        loanMessage.textContent =
            "Pengajuan peminjaman berhasil dikirim!";

        loanForm.reset();

        // Tutup form setelah berhasil
        loanModal.classList.remove("show");

        alert("Pengajuan peminjaman berhasil dikirim!");

    } catch (error) {

        loanMessage.textContent =
            error.message || "Terjadi kesalahan saat mengirim pengajuan.";

        console.error(error);

    } finally {

        submitLoanButton.disabled = false;
        submitLoanButton.textContent = "Kirim Pengajuan";

    }

});

/* =========================
   MENUTUP FORM PEMINJAMAN
========================= */

closeLoanModal.addEventListener("click", () => {
    loanModal.classList.remove("show");
});

loanModal.addEventListener("click", event => {

    if (event.target === loanModal) {
        loanModal.classList.remove("show");
    }

});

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

/* =========================
   INITIAL DISPLAY
========================= */

filterDanSortBarang();

document.addEventListener("keydown", event => {

    if (event.key === "Escape") {
        tutupModal();
        loanModal.classList.remove("show");
    }

});

