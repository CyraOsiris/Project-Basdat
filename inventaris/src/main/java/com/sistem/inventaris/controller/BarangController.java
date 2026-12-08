
package com.sistem.inventaris.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.sistem.inventaris.model.Barang;
import com.sistem.inventaris.model.KategoriBarang;
import com.sistem.inventaris.repository.KategoriBarangRepository;
import com.sistem.inventaris.service.BarangService;

@Controller
public class BarangController {

    private final BarangService barangService;
    private final KategoriBarangRepository kategoriBarangRepository;

    public BarangController(
            BarangService barangService,
            KategoriBarangRepository kategoriBarangRepository) {

        this.barangService = barangService;
        this.kategoriBarangRepository = kategoriBarangRepository;
    }

    // Menampilkan katalog barang
    @GetMapping({"/barang", "/inventarisHMJTI"})
    public String index(
            @RequestParam(required = false) String keyword,
            Model model) {

        model.addAttribute(
                "daftarBarang",
                barangService.searchBarang(keyword)
        );

        model.addAttribute("keyword", keyword);

        return "barang/katalog";
    }

    // Menampilkan form tambah barang
    @GetMapping({"/barang/tambah", "/inventarisHMJTI/tambah"})
    public String tambah(
            @RequestParam(required = false) Integer kategoriId,
            Model model) {

        Barang barang = new Barang();
        if (kategoriId != null) {
            kategoriBarangRepository.findById(kategoriId)
                    .ifPresent(barang::setKategori);
        }
        model.addAttribute("barang", barang);

        List<KategoriBarang> daftarKategori =
                kategoriBarangRepository.findAll();

        model.addAttribute("daftarKategori", daftarKategori);

        return "barang/form";
    }

    // Menampilkan form edit barang
    @GetMapping({"/barang/edit/{id}", "/inventarisHMJTI/edit/{id}"})
    public String edit(
            @PathVariable Integer id,
            Model model) {

        Barang barang = barangService.getBarangById(id);

        model.addAttribute("barang", barang);

        List<KategoriBarang> daftarKategori =
                kategoriBarangRepository.findAll();

        model.addAttribute("daftarKategori", daftarKategori);

        return "barang/form";
    }

    // Menyimpan barang
    @PostMapping({"/barang/simpan", "/inventarisHMJTI/simpan"})
    public String simpan(
            @ModelAttribute("barang") Barang barang) {

        barangService.saveBarang(barang);

        return "redirect:/inventarisHMJTI";
    }

    // Menghapus barang
    @PostMapping({"/barang/hapus/{id}", "/inventarisHMJTI/hapus/{id}"})
    public String hapus(@PathVariable Integer id) {

        barangService.deleteBarang(id);

        return "redirect:/inventarisHMJTI";
    }
}
