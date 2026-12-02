package com.sistem.inventaris.controller;

import com.sistem.inventaris.dto.RincianStrukView;
import com.sistem.inventaris.dto.StrukPeminjamanView;
import com.sistem.inventaris.repository.DetailPeminjamanRepository;
import com.sistem.inventaris.repository.PeminjamanRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class StrukPeminjamanController {
    private final PeminjamanRepository peminjamanRepository;
    private final DetailPeminjamanRepository detailPeminjamanRepository;

    public StrukPeminjamanController(PeminjamanRepository peminjamanRepository,
                                     DetailPeminjamanRepository detailPeminjamanRepository) {
        this.peminjamanRepository = peminjamanRepository;
        this.detailPeminjamanRepository = detailPeminjamanRepository;
    }

    @GetMapping("/petugas/pengajuan/{id}/struk")
    public String lihatStruk(@PathVariable Integer id, Model model) {
        var peminjaman = peminjamanRepository.findById(id).orElse(null);
        if (peminjaman == null) {
            return "redirect:/petugas/pengajuan";
        }
        var rincian = detailPeminjamanRepository.findByPeminjaman_IdPeminjaman(id)
                .stream().map(RincianStrukView::new).toList();
        model.addAttribute("struk", new StrukPeminjamanView(peminjaman, rincian));
        return "petugas/struk-peminjaman";
    }
}
