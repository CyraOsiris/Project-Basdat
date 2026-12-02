package com.sistem.inventaris.controller;

import com.sistem.inventaris.config.PetugasAuthInterceptor;
import com.sistem.inventaris.dto.PengajuanPetugasView;
import com.sistem.inventaris.model.Peminjaman;
import com.sistem.inventaris.repository.DetailPeminjamanRepository;
import com.sistem.inventaris.repository.PeminjamanRepository;
import com.sistem.inventaris.service.PeminjamanService;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class PengajuanPetugasController {

    private final PeminjamanRepository peminjamanRepository;
    private final DetailPeminjamanRepository detailPeminjamanRepository;
    private final PeminjamanService peminjamanService;

    public PengajuanPetugasController(
            PeminjamanRepository peminjamanRepository,
            DetailPeminjamanRepository detailPeminjamanRepository,
            PeminjamanService peminjamanService) {
        this.peminjamanRepository = peminjamanRepository;
        this.detailPeminjamanRepository = detailPeminjamanRepository;
        this.peminjamanService = peminjamanService;
    }

    @GetMapping("/petugas/pengajuan")
    public String daftarPengajuan(HttpSession session, Model model) {
        model.addAttribute("namaPetugas",
                session.getAttribute(PetugasAuthInterceptor.SESSION_NAMA));

        List<PengajuanPetugasView> daftar = peminjamanRepository.findAll(
                        Sort.by(Sort.Direction.DESC, "tanggalPengajuan")
                                .and(Sort.by(Sort.Direction.DESC, "idPeminjaman")))
                .stream()
                .map(peminjaman -> new PengajuanPetugasView(
                        peminjaman,
                        detailPeminjamanRepository.findByPeminjaman_IdPeminjaman(
                                peminjaman.getIdPeminjaman())))
                .toList();

        model.addAttribute("daftarPengajuan", daftar);
        model.addAttribute("jumlahMenunggu",
                peminjamanRepository.countByStatusIgnoreCase("Diajukan"));
        return "petugas/pengajuan";
    }

    @PostMapping("/petugas/pengajuan/{id}/setujui")
    public String setujui(
            @PathVariable Integer id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        Object petugasId = session.getAttribute(PetugasAuthInterceptor.SESSION_ID);
        if (!(petugasId instanceof Integer idPetugas)) {
            return "redirect:/petugas/login";
        }

        try {
            Peminjaman hasil =
                    peminjamanService.setujuiDanSerahkanPeminjaman(id, idPetugas);
            redirectAttributes.addFlashAttribute("pesanSukses",
                    "Pengajuan #" + hasil.getIdPeminjaman()
                            + " disetujui dan barang dicatat sebagai dipinjam.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("pesanError",
                    ex.getMessage() == null
                            ? "Pengajuan tidak dapat disetujui."
                            : ex.getMessage());
        }
        return "redirect:/petugas/pengajuan";
    }

    @PostMapping("/petugas/pengajuan/{id}/tolak")
    public String tolak(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {
        try {
            Peminjaman hasil = peminjamanService.batalkanPengajuanPeminjaman(id);
            redirectAttributes.addFlashAttribute("pesanSukses",
                    "Pengajuan #" + hasil.getIdPeminjaman() + " ditolak/dibatalkan.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("pesanError",
                    ex.getMessage() == null
                            ? "Pengajuan tidak dapat ditolak."
                            : ex.getMessage());
        }
        return "redirect:/petugas/pengajuan";
    }
}
