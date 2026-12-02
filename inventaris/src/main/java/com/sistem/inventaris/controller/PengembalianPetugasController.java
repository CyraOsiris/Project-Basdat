package com.sistem.inventaris.controller;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;
import com.sistem.inventaris.config.PetugasAuthInterceptor;

import com.sistem.inventaris.dto.PengembalianPetugasView;
import com.sistem.inventaris.dto.PengembalianPetugasView.DetailView;
import com.sistem.inventaris.dto.PengembalianPetugasView.UnitView;
import com.sistem.inventaris.model.DetailPeminjaman;
import com.sistem.inventaris.model.Peminjaman;
import com.sistem.inventaris.model.Pengembalian;
import com.sistem.inventaris.repository.DetailPeminjamanRepository;
import com.sistem.inventaris.repository.PeminjamanRepository;
import com.sistem.inventaris.repository.PengembalianRepository;
import com.sistem.inventaris.service.PengembalianService;

@Controller
public class PengembalianPetugasController {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final List<String> KONDISI_VALID = List.of("Baik", "Rusak Ringan", "Rusak Berat", "Tidak Lengkap");

    private final PeminjamanRepository peminjamanRepository;
    private final DetailPeminjamanRepository detailRepository;
    private final PengembalianRepository pengembalianRepository;
    private final PengembalianService pengembalianService;

    public PengembalianPetugasController(
            PeminjamanRepository peminjamanRepository,
            DetailPeminjamanRepository detailRepository,
            PengembalianRepository pengembalianRepository,
            PengembalianService pengembalianService) {
        this.peminjamanRepository = peminjamanRepository;
        this.detailRepository = detailRepository;
        this.pengembalianRepository = pengembalianRepository;
        this.pengembalianService = pengembalianService;
    }

    @GetMapping("/petugas/pengembalian")
    @Transactional(readOnly = true)
    public String halamanPengembalian(HttpSession session, Model model) {
        model.addAttribute("namaPetugas", session.getAttribute(PetugasAuthInterceptor.SESSION_NAMA));
        List<Peminjaman> aktif = peminjamanRepository.findByStatusIgnoreCaseOrderByTanggalPengajuanDesc("Dipinjam");
        List<PengembalianPetugasView> views = new ArrayList<>();

        for (Peminjaman loan : aktif) {
            PengembalianPetugasView view = new PengembalianPetugasView();
            view.setIdPeminjaman(loan.getIdPeminjaman());
            view.setNamaOrganisasi(loan.getOrganisasi().getNamaOrganisasi());
            view.setTanggalPengajuan(loan.getTanggalPengajuan().format(DATE_FORMAT));
            view.setTanggalRencanaKembali(loan.getTanggalRencanaKembali().format(DATE_FORMAT));

            List<DetailPeminjaman> details = detailRepository.findByPeminjaman_IdPeminjaman(loan.getIdPeminjaman());
            for (DetailPeminjaman detail : details) {
                DetailView detailView = new DetailView();
                detailView.setIdDetail(detail.getIdDetail());
                detailView.setNamaBarang(detail.getBarang().getNamaBarang());
                detailView.setMerek(detail.getBarang().getMerek());
                detailView.setJumlah(detail.getJumlah());

                List<Pengembalian> returned = pengembalianRepository.findByDetailPeminjaman_IdDetail(detail.getIdDetail());
                Map<Integer, Pengembalian> byUnit = new HashMap<>();
                for (Pengembalian data : returned) {
                    if (data.getNomorUnit() != null) byUnit.put(data.getNomorUnit(), data);
                }
                for (int unitNumber = 1; unitNumber <= detail.getJumlah(); unitNumber++) {
                    UnitView unit = new UnitView();
                    unit.setNomorUnit(unitNumber);
                    Pengembalian record = byUnit.get(unitNumber);
                    unit.setSudahKembali(record != null);
                    if (record != null) {
                        unit.setKondisi(record.getKondisiKembali());
                        view.setUnitSudahKembali(view.getUnitSudahKembali() + 1);
                    }
                    detailView.getUnits().add(unit);
                }
                view.getDetails().add(detailView);
                view.setTotalUnit(view.getTotalUnit() + detail.getJumlah());
            }
            views.add(view);
        }

        model.addAttribute("daftarPengembalian", views);
        model.addAttribute("jumlahUnitAktif", views.stream().mapToInt(PengembalianPetugasView::getTotalUnit).sum());
        model.addAttribute("jumlahSudahKembali", views.stream().mapToInt(PengembalianPetugasView::getUnitSudahKembali).sum());
        return "petugas/pengembalian";
    }

    @PostMapping("/petugas/pengembalian/detail/{idDetail}/unit/{nomorUnit}")
    public String catatPengembalian(
            @PathVariable Integer idDetail,
            @PathVariable Integer nomorUnit,
            @RequestParam String kondisi,
            RedirectAttributes redirectAttributes) {
        try {
            if (!KONDISI_VALID.contains(kondisi)) {
                throw new IllegalArgumentException("Pilih kondisi barang yang tersedia.");
            }
            pengembalianService.catatPengembalianUnit(idDetail, nomorUnit, kondisi);
            redirectAttributes.addFlashAttribute("pesanSukses", "Pengembalian unit #" + nomorUnit + " berhasil dicatat.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("pesanError", ex.getMessage() == null ? "Pengembalian gagal dicatat." : ex.getMessage());
        }
        return "redirect:/petugas/pengembalian";
    }
}
