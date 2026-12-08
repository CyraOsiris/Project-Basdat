package com.sistem.inventaris.controller;

import java.util.Set;
import java.math.BigDecimal;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sistem.inventaris.config.PetugasAuthInterceptor;
import com.sistem.inventaris.model.Barang;
import com.sistem.inventaris.service.BarangService;
import com.sistem.inventaris.service.KategoriBarangService;

@Controller
public class PetugasBarangController {

    private static final Set<String> KONDISI_VALID = Set.of(
            "Baik",
            "Perlu Perbaikan",
            "Rusak Ringan",
            "Rusak Berat",
            "Tidak Lengkap",
            "Rusak"
    );

    private final BarangService barangService;
    private final KategoriBarangService kategoriBarangService;

    public PetugasBarangController(
            BarangService barangService,
            KategoriBarangService kategoriBarangService) {
        this.barangService = barangService;
        this.kategoriBarangService = kategoriBarangService;
    }

    @GetMapping({"/petugas/barang", "/petugas/inventarisHMJTI"})
    public String daftarBarang(Model model, HttpSession session) {
        model.addAttribute("daftarBarang", barangService.getAllBarang());
        model.addAttribute("namaPetugas",
                session.getAttribute(PetugasAuthInterceptor.SESSION_NAMA));
        return "petugas/barang";
    }


    @PostMapping("/petugas/inventarisHMJTI/kategori/tambah")
    public String tambahKategori(@RequestParam String namaKategori,
                                 RedirectAttributes redirectAttributes) {
        try {
            var kategori = kategoriBarangService.tambahKategori(namaKategori);
            redirectAttributes.addFlashAttribute("pesanKategoriSukses",
                    "Kategori \"" + kategori.getNamaKategori()
                            + "\" berhasil ditambahkan. Silakan pilih pada daftar kategori.");
            return "redirect:/inventarisHMJTI/tambah?kategoriId=" + kategori.getIdKategori();
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("pesanKategoriError", ex.getMessage());
            return "redirect:/inventarisHMJTI/tambah";
        }
    }

    @PostMapping({"/petugas/barang/{id}/kondisi", "/petugas/inventarisHMJTI/{id}/kondisi"})
    public String updateKondisi(@PathVariable Integer id,
                               @RequestParam String kondisi,
                               RedirectAttributes redirectAttributes) {
        if (!KONDISI_VALID.contains(kondisi)) {
            redirectAttributes.addFlashAttribute("pesanError",
                    "Pilihan kondisi barang tidak valid.");
            return "redirect:/petugas/inventarisHMJTI";
        }

        Barang barang = barangService.getBarangById(id);
        barang.setKondisi(kondisi);
        barangService.saveBarang(barang);

        redirectAttributes.addFlashAttribute("pesanSukses",
                "Kondisi " + barang.getNamaBarang() + " berhasil diperbarui.");
        return "redirect:/petugas/inventarisHMJTI";
    }


    @PostMapping({"/petugas/barang/{id}/tambah-stok", "/petugas/inventarisHMJTI/{id}/tambah-stok"})
    public String tambahStok(@PathVariable Integer id,
                             @RequestParam(required = false) Integer jumlahTambahan,
                             RedirectAttributes redirectAttributes) {
        if (jumlahTambahan == null || jumlahTambahan <= 0) {
            redirectAttributes.addFlashAttribute("pesanError",
                    "Jumlah tambahan stok harus berupa bilangan bulat lebih dari 0.");
            return "redirect:/petugas/inventarisHMJTI";
        }

        Barang barang = barangService.getBarangById(id);
        int stokSaatIni = barang.getStok() == null ? 0 : barang.getStok();
        final int stokBaru;
        try {
            stokBaru = Math.addExact(stokSaatIni, jumlahTambahan);
        } catch (ArithmeticException ex) {
            redirectAttributes.addFlashAttribute("pesanError",
                    "Jumlah stok terlalu besar.");
            return "redirect:/petugas/inventarisHMJTI";
        }

        barang.setStok(stokBaru);
        barangService.saveBarang(barang);

        redirectAttributes.addFlashAttribute("pesanSukses",
                "Stok " + barang.getNamaBarang() + " berhasil ditambah "
                        + jumlahTambahan + " unit. Stok sekarang " + stokBaru + " unit.");
        return "redirect:/petugas/inventarisHMJTI";
    }

    @PostMapping({"/petugas/barang/{id}/tarif", "/petugas/inventarisHMJTI/{id}/tarif"})
    public String updateTarif(@PathVariable Integer id,
                             @RequestParam BigDecimal tarifPeminjaman,
                             RedirectAttributes redirectAttributes) {
        if (tarifPeminjaman == null || tarifPeminjaman.compareTo(BigDecimal.ZERO) < 0) {
            redirectAttributes.addFlashAttribute("pesanError",
                    "Tarif peminjaman tidak boleh kurang dari Rp0.");
            return "redirect:/petugas/inventarisHMJTI";
        }

        Barang barang = barangService.getBarangById(id);
        barang.setTarifPeminjaman(tarifPeminjaman);
        barangService.saveBarang(barang);

        redirectAttributes.addFlashAttribute("pesanSukses",
                "Tarif " + barang.getNamaBarang() + " berhasil diperbarui. Riwayat peminjaman tetap menggunakan tarif saat transaksi.");
        return "redirect:/petugas/inventarisHMJTI";
    }

}
