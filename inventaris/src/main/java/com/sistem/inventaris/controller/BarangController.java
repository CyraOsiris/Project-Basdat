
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
    @GetMapping("/barang")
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
    @GetMapping("/barang/tambah")
    public String tambah(Model model) {

        model.addAttribute("barang", new Barang());

        List<KategoriBarang> daftarKategori =
                kategoriBarangRepository.findAll();

        model.addAttribute("daftarKategori", daftarKategori);

        return "barang/form";
    }

    // Menampilkan form edit barang
    @GetMapping("/barang/edit/{id}")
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
    @PostMapping("/barang/simpan")
    public String simpan(
            @ModelAttribute("barang") Barang barang) {

        barangService.saveBarang(barang);

        return "redirect:/barang";
    }

    // Menghapus barang
    @PostMapping("/barang/hapus/{id}")
    public String hapus(@PathVariable Integer id) {

        barangService.deleteBarang(id);

        return "redirect:/barang";
    }
}
