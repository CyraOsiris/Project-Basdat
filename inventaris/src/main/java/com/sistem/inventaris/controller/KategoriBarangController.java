
package com.sistem.inventaris.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.ui.Model;

import com.sistem.inventaris.model.KategoriBarang;
import com.sistem.inventaris.service.KategoriBarangService;

@Controller
public class KategoriBarangController {

    private final KategoriBarangService kategoriBarangService;

    public KategoriBarangController(
            KategoriBarangService kategoriBarangService) {
        this.kategoriBarangService = kategoriBarangService;
    }

    // Menampilkan daftar kategori
    @GetMapping("/kategori")
    public String index(Model model) {
        model.addAttribute("daftarKategori",
                kategoriBarangService.getAllKategori());

        return "kategori/index";
    }

    // Menampilkan form tambah kategori
    @GetMapping("/kategori/tambah")
    public String tambah(Model model) {
        model.addAttribute("kategori", new KategoriBarang());

        return "kategori/form";
    }

    // Menampilkan form edit kategori
    @GetMapping("/kategori/edit/{id}")
    public String edit(
            @PathVariable Integer id,
            Model model) {

        model.addAttribute("kategori",
                kategoriBarangService.getKategoriById(id));

        return "kategori/form";
    }

    // Menyimpan kategori
    @PostMapping("/kategori/simpan")
    public String simpan(
            @ModelAttribute("kategori") KategoriBarang kategori) {

        kategoriBarangService.saveKategori(kategori);

        return "redirect:/kategori";
    }

    // Menghapus kategori
    @PostMapping("/kategori/hapus/{id}")
    public String hapus(@PathVariable Integer id) {
        kategoriBarangService.deleteKategori(id);

        return "redirect:/kategori";
    }
}
