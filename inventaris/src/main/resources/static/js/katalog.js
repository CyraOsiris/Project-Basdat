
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
   FORM & KERANJANG PENGAJUAN MULTI-BARANG
   Satu submit = satu PEMINJAMAN + beberapa DETAIL_PEMINJAMAN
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
const addLoanItemButton = document.getElementById("addLoanItemButton");
const loanCartList = document.getElementById("loanCartList");
const loanCartEmpty = document.getElementById("loanCartEmpty");
const loanCartSummary = document.getElementById("loanCartSummary");
const openLoanCartButton = document.getElementById("openLoanCartButton");

let barangTerpilih = null;
// Key = idBarang; value menyimpan objek barang dan jumlah yang diminta.
// Keranjang dipisahkan per organisasi agar barang dari organisasi berbeda
// tidak tercampur dalam satu pengajuan.
const keranjangPerOrganisasi = new Map();
let idOrganisasiAktif = "";
let keranjangPengajuan = new Map();

function gantiOrganisasiKeranjang(idOrganisasi) {
    const idBaru = String(idOrganisasi || "");

    if (idOrganisasiAktif) {
        keranjangPerOrganisasi.set(idOrganisasiAktif, keranjangPengajuan);
    }

    idOrganisasiAktif = idBaru;
    keranjangPengajuan = idBaru
        ? (keranjangPerOrganisasi.get(idBaru) || new Map())
        : new Map();

    if (barangTerpilih) {
        const jumlahDalamKeranjang =
            keranjangPengajuan.get(barangTerpilih.idBarang)?.jumlah || 0;
        const sisaStok = Math.max(0, barangTerpilih.stok - jumlahDalamKeranjang);

        loanItemName.textContent = `Barang dipilih: ${barangTerpilih.namaBarang}`;
        loanQuantity.value = 1;
        loanQuantity.min = 1;
        loanQuantity.max = String(sisaStok);
        addLoanItemButton.disabled = sisaStok < 1;
        if (sisaStok < 1) {
            loanItemName.textContent += " (stok sudah masuk semua ke keranjang organisasi ini)";
        }
    } else {
        loanItemName.textContent = idBaru
            ? "Pilih barang dari katalog untuk ditambahkan ke keranjang organisasi ini."
            : "Pilih organisasi terlebih dahulu, lalu pilih barang dari katalog.";
        addLoanItemButton.disabled = true;
    }

    loanMessage.textContent = "";
    renderKeranjangPengajuan();
}

function setTanggalMinimalKembali() {
    const now = new Date();
    const today = `${now.getFullYear()}-${String(now.getMonth()+1).padStart(2,"0")}-${String(now.getDate()).padStart(2,"0")}`;
    loanReturnDate.min = today;
}

function bukaFormPeminjaman(barang = null) {
    barangTerpilih = barang;
    if (barang && barang.stok <= 0) return;

    if (barang) {
        loanItemName.textContent = `Barang dipilih: ${barang.namaBarang}`;
        loanQuantity.value = 1;
        loanQuantity.min = 1;
        const jumlahDiKeranjang = keranjangPengajuan.get(barang.idBarang)?.jumlah || 0;
        loanQuantity.max = Math.max(0, barang.stok - jumlahDiKeranjang);
        addLoanItemButton.disabled = Number(loanQuantity.max) < 1;
        if (addLoanItemButton.disabled) {
            loanItemName.textContent += " (jumlah stok sudah masuk semua ke keranjang)";
        }
    } else {
        loanItemName.textContent = "Keranjang pengajuan. Pilih barang di katalog untuk menambah jenis barang.";
        loanQuantity.value = 1;
        loanQuantity.min = 1;
        loanQuantity.removeAttribute("max");
        addLoanItemButton.disabled = true;
    }

    setTanggalMinimalKembali();
    loanMessage.textContent = "";
    renderKeranjangPengajuan();
    detailModal.classList.remove("show");
    loanModal.classList.add("show");
}

function renderKeranjangPengajuan() {
    loanCartList.replaceChildren();
    let totalUnit = 0;

    if (keranjangPengajuan.size === 0) {
        loanCartEmpty.hidden = false;
        loanCartSummary.textContent = "";
        return;
    }

    loanCartEmpty.hidden = true;
    keranjangPengajuan.forEach((entry, idBarang) => {
        totalUnit += entry.jumlah;
        const row = document.createElement("div");
        row.className = "loan-cart-row";

        const name = document.createElement("span");
        name.textContent = `${entry.barang.namaBarang} (stok ${entry.barang.stok})`;

        const qty = document.createElement("input");
        qty.type = "number";
        qty.min = "1";
        qty.max = String(entry.barang.stok);
        qty.value = String(entry.jumlah);
        qty.setAttribute("aria-label", `Jumlah ${entry.barang.namaBarang}`);
        qty.addEventListener("change", () => {
            const next = Number(qty.value);
            if (!Number.isInteger(next) || next < 1 || next > entry.barang.stok) {
                qty.value = String(entry.jumlah);
                loanMessage.textContent = `Jumlah ${entry.barang.namaBarang} harus 1 sampai ${entry.barang.stok}.`;
                return;
            }
            entry.jumlah = next;
            loanMessage.textContent = "";
            renderKeranjangPengajuan();
        });

        const remove = document.createElement("button");
        remove.type = "button";
        remove.className = "loan-cart-remove";
        remove.textContent = "×";
        remove.title = `Hapus ${entry.barang.namaBarang}`;
        remove.addEventListener("click", () => {
            keranjangPengajuan.delete(Number(idBarang));
            if (barangTerpilih && barangTerpilih.idBarang === Number(idBarang)) {
                barangTerpilih = null;
                loanItemName.textContent = "Pilih barang lain dari katalog untuk menambah jenis barang.";
                addLoanItemButton.disabled = true;
            }
            loanMessage.textContent = "";
            renderKeranjangPengajuan();
        });

        row.append(name, qty, remove);
        loanCartList.appendChild(row);
    });

    loanCartSummary.textContent = `${keranjangPengajuan.size} jenis barang • ${totalUnit} unit total`;
}

addLoanItemButton.addEventListener("click", () => {
    if (!loanOrganization.value) {
        loanMessage.textContent = "Pilih organisasi terlebih dahulu agar keranjang tidak tercampur.";
        return;
    }
    if (!barangTerpilih) return;

    const jumlah = Number(loanQuantity.value);
    const sudahAda = keranjangPengajuan.get(barangTerpilih.idBarang)?.jumlah || 0;
    const sisaStok = barangTerpilih.stok - sudahAda;

    if (!Number.isInteger(jumlah) || jumlah < 1 || jumlah > sisaStok) {
        loanMessage.textContent = `Jumlah tambahan harus 1 sampai ${Math.max(0, sisaStok)} unit.`;
        return;
    }

    const current = keranjangPengajuan.get(barangTerpilih.idBarang);
    keranjangPengajuan.set(barangTerpilih.idBarang, {
        barang: barangTerpilih,
        jumlah: (current?.jumlah || 0) + jumlah
    });
    loanMessage.textContent = `${barangTerpilih.namaBarang} ditambahkan ke pengajuan.`;
    renderKeranjangPengajuan();

    // Refresh batas jumlah jika barang yang sama akan ditambahkan lagi.
    loanQuantity.value = 1;
    loanQuantity.max = String(Math.max(0, barangTerpilih.stok - keranjangPengajuan.get(barangTerpilih.idBarang).jumlah));
    addLoanItemButton.disabled = Number(loanQuantity.max) < 1;
});

productGrid.addEventListener("click", event => {
    const button = event.target.closest(".borrow-button");
    if (!button || button.disabled) return;
    const idBarang = Number(button.dataset.id);
    const barang = daftarBarang.find(item => item.idBarang === idBarang);
    if (barang) bukaFormPeminjaman(barang);
});

modalBorrowButton.addEventListener("click", () => {
    if (barangTerpilih && barangTerpilih.stok > 0) bukaFormPeminjaman(barangTerpilih);
});

openLoanCartButton.addEventListener("click", () => bukaFormPeminjaman(null));

async function muatOrganisasi() {
    try {
        const response = await fetch("/api/organisasi-peminjam");
        if (!response.ok) throw new Error("Gagal mengambil data organisasi");
        const daftarOrganisasi = await response.json();
        loanOrganization.innerHTML = '<option value="">Pilih organisasi</option>';
        daftarOrganisasi.forEach(organisasi => {
            const option = document.createElement("option");
            option.value = organisasi.idOrganisasi;
            option.textContent = organisasi.namaOrganisasi;
            loanOrganization.appendChild(option);
        });
    } catch (error) {
        loanOrganization.innerHTML = '<option value="">Gagal memuat organisasi</option>';
        loanMessage.textContent = "Data organisasi gagal dimuat. Coba refresh halaman.";
        console.error(error);
    }
}

loanOrganization.addEventListener("change", () => {
    gantiOrganisasiKeranjang(loanOrganization.value);
});

muatOrganisasi();

loanForm.addEventListener("submit", async event => {
    event.preventDefault();

    if (keranjangPengajuan.size === 0) {
        loanMessage.textContent = "Tambahkan minimal satu jenis barang ke pengajuan.";
        return;
    }

    const idOrganisasi = Number(loanOrganization.value);
    if (!idOrganisasi || String(idOrganisasi) !== idOrganisasiAktif) {
        loanMessage.textContent = "Pilih organisasi yang sesuai dengan keranjang pengajuan.";
        return;
    }

    const tanggalKembali = loanReturnDate.value;
    if (!idOrganisasi || !tanggalKembali) {
        loanMessage.textContent = "Organisasi dan tanggal kembali wajib diisi.";
        return;
    }

    const daftarBarangPayload = {};
    for (const [idBarang, entry] of keranjangPengajuan.entries()) {
        if (!Number.isInteger(entry.jumlah) || entry.jumlah < 1 || entry.jumlah > entry.barang.stok) {
            loanMessage.textContent = `Jumlah ${entry.barang.namaBarang} tidak valid atau melebihi stok.`;
            return;
        }
        daftarBarangPayload[idBarang] = entry.jumlah;
    }

    const dataPengajuan = {
        idOrganisasi,
        tanggalRencanaKembali: tanggalKembali,
        daftarBarang: daftarBarangPayload
    };

    try {
        submitLoanButton.disabled = true;
        submitLoanButton.textContent = "Mengirim...";
        loanMessage.textContent = "";
        const response = await fetch("/api/peminjaman/ajukan", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(dataPengajuan)
        });
        const hasil = await response.text();
        if (!response.ok) throw new Error(hasil || "Pengajuan peminjaman gagal.");

        alert("Satu pengajuan untuk semua barang berhasil dikirim!");
        keranjangPengajuan.clear();
        if (idOrganisasiAktif) {
            keranjangPerOrganisasi.set(idOrganisasiAktif, keranjangPengajuan);
        }
        barangTerpilih = null;
        loanForm.reset();
        loanModal.classList.remove("show");
        renderKeranjangPengajuan();
    } catch (error) {
        loanMessage.textContent = error.message || "Terjadi kesalahan saat mengirim pengajuan.";
        console.error(error);
    } finally {
        submitLoanButton.disabled = false;
        submitLoanButton.textContent = "Kirim satu pengajuan";
    }
});

closeLoanModal.addEventListener("click", () => loanModal.classList.remove("show"));
loanModal.addEventListener("click", event => {
    if (event.target === loanModal) loanModal.classList.remove("show");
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

