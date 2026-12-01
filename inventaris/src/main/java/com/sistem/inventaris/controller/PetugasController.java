
package com.sistem.inventaris.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import com.sistem.inventaris.model.Petugas;
import com.sistem.inventaris.service.PetugasService;

@Controller
public class PetugasController {

    private final PetugasService petugasService;

    public PetugasController(PetugasService petugasService) {
        this.petugasService = petugasService;
    }

    // Menampilkan daftar petugas
    @GetMapping("/petugas")
    public String index(
            @RequestParam(required = false) String keyword,
            Model model) {

        model.addAttribute("daftarPetugas",
                petugasService.searchPetugas(keyword));

        model.addAttribute("keyword", keyword);

        return "petugas/index";
    }

    // Menampilkan form tambah petugas
    @GetMapping("/petugas/tambah")
    public String tambah(Model model) {
        model.addAttribute("petugas", new Petugas());

        return "petugas/form";
    }

    // Menampilkan form edit petugas
    @GetMapping("/petugas/edit/{id}")
    public String edit(
            @PathVariable Integer id,
            Model model) {

        model.addAttribute("petugas",
                petugasService.getPetugasById(id));

        return "petugas/form";
    }

    // Menyimpan petugas
    @PostMapping("/petugas/simpan")
    public String simpan(
            @ModelAttribute("petugas") Petugas petugas) {

        petugasService.savePetugas(petugas);

        return "redirect:/petugas";
    }

    // Menghapus petugas
    @PostMapping("/petugas/hapus/{id}")
    public String hapus(@PathVariable Integer id) {
        petugasService.deletePetugas(id);

        return "redirect:/petugas";
    }
}
