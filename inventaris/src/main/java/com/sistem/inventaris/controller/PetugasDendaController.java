package com.sistem.inventaris.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sistem.inventaris.config.PetugasAuthInterceptor;
import com.sistem.inventaris.model.Denda;
import com.sistem.inventaris.repository.DendaRepository;

@Controller
public class PetugasDendaController {

    private final DendaRepository dendaRepository;

    public PetugasDendaController(DendaRepository dendaRepository) {
        this.dendaRepository = dendaRepository;
    }

    @GetMapping("/petugas/denda")
    @Transactional(readOnly = true)
    public String daftarDenda(HttpSession session, Model model) {
        List<Denda> daftarDenda = dendaRepository.findAll(
                Sort.by(Sort.Direction.DESC, "idDenda"));

        BigDecimal totalBelumDibayar = daftarDenda.stream()
                .filter(denda -> "Belum Dibayar".equalsIgnoreCase(denda.getStatusPembayaran()))
                .map(Denda::getTotalDenda)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long jumlahBelumDibayar = daftarDenda.stream()
                .filter(denda -> "Belum Dibayar".equalsIgnoreCase(denda.getStatusPembayaran()))
                .count();

        model.addAttribute("namaPetugas",
                session.getAttribute(PetugasAuthInterceptor.SESSION_NAMA));
        model.addAttribute("daftarDenda", daftarDenda);
        model.addAttribute("jumlahBelumDibayar", jumlahBelumDibayar);
        model.addAttribute("totalBelumDibayar", totalBelumDibayar);
        return "petugas/denda";
    }

    @PostMapping("/petugas/denda/{id}/lunas")
    @Transactional
    public String tandaiLunas(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {
        try {
            Denda denda = dendaRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Data denda tidak ditemukan."));

            if ("Lunas".equalsIgnoreCase(denda.getStatusPembayaran())) {
                redirectAttributes.addFlashAttribute("pesanSukses", "Denda untuk peminjaman #"
                        + denda.getPeminjaman().getIdPeminjaman() + " sudah berstatus Lunas.");
            } else {
                denda.setStatusPembayaran("Lunas");
                denda.setTanggalPembayaran(LocalDate.now());
                dendaRepository.save(denda);
                redirectAttributes.addFlashAttribute("pesanSukses", "Pembayaran denda peminjaman #"
                        + denda.getPeminjaman().getIdPeminjaman() + " berhasil dikonfirmasi Lunas.");
            }
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("pesanError",
                    ex.getMessage() == null ? "Status pembayaran denda gagal diperbarui." : ex.getMessage());
        }
        return "redirect:/petugas/denda";
    }
}
