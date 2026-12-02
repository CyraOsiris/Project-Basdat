package com.sistem.inventaris.controller;

import com.sistem.inventaris.config.PinHashUtil;
import com.sistem.inventaris.config.PetugasAuthInterceptor;
import com.sistem.inventaris.model.Peminjaman;
import com.sistem.inventaris.model.Petugas;
import com.sistem.inventaris.repository.BarangRepository;
import com.sistem.inventaris.repository.PeminjamanRepository;
import com.sistem.inventaris.service.PetugasService;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.env.Environment;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Instant;
import java.util.List;

@Controller
public class PetugasAuthController {
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCK_MILLIS = 10 * 60 * 1000L;

    private final PetugasService petugasService;
    private final BarangRepository barangRepository;
    private final PeminjamanRepository peminjamanRepository;
    private final Environment environment;

    public PetugasAuthController(
            PetugasService petugasService,
            BarangRepository barangRepository,
            PeminjamanRepository peminjamanRepository,
            Environment environment) {
        this.petugasService = petugasService;
        this.barangRepository = barangRepository;
        this.peminjamanRepository = peminjamanRepository;
        this.environment = environment;
    }

    @GetMapping("/petugas/login")
    public String login(Model model, HttpSession session,
                       @RequestParam(required = false) String error) {
        if (session.getAttribute(PetugasAuthInterceptor.SESSION_ID) != null) {
            return "redirect:/petugas/dashboard";
        }
        model.addAttribute("daftarPetugas", petugasService.getAllPetugas());
        model.addAttribute("errorLogin", "1".equals(error));
        model.addAttribute("terkunci", isLocked(session));
        return "petugas/login";
    }

    @PostMapping("/petugas/login/proses")
    public String prosesLogin(
            @RequestParam Integer idPetugas,
            @RequestParam String pin,
            HttpSession session,
            HttpServletRequest request) {

        if (isLocked(session)) return "redirect:/petugas/login?error=1";

        Petugas petugas;
        try {
            petugas = petugasService.getPetugasById(idPetugas);
        } catch (RuntimeException ex) {
            return gagal(session);
        }

        if (pin == null || !pin.matches("[0-9]{6,12}")) return gagal(session);
        String hash = environment.getProperty("petugas.pin-hash." + idPetugas);
        if (!PinHashUtil.verify(pin, hash)) return gagal(session);

        request.changeSessionId();
        session.removeAttribute("PETUGAS_LOGIN_GAGAL");
        session.removeAttribute("PETUGAS_LOGIN_TERKUNCI_SAMPAI");
        session.setAttribute(PetugasAuthInterceptor.SESSION_ID, petugas.getIdPetugas());
        session.setAttribute(PetugasAuthInterceptor.SESSION_NAMA, petugas.getNamaPetugas());
        session.setMaxInactiveInterval(30 * 60);
        return "redirect:/petugas/dashboard";
    }

    @GetMapping("/petugas/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/petugas/login?logout=1";
    }

    @GetMapping("/petugas/dashboard")
    public String dashboard(HttpSession session, Model model) {
        model.addAttribute("namaPetugas", session.getAttribute(PetugasAuthInterceptor.SESSION_NAMA));
        model.addAttribute("jumlahBarang", barangRepository.count());
        model.addAttribute("jumlahPetugas", petugasService.getAllPetugas().size());
        model.addAttribute("jumlahPengajuan", peminjamanRepository.countByStatusIgnoreCase("Diajukan"));
        List<Peminjaman> terbaru = peminjamanRepository.findAll(
                Sort.by(Sort.Direction.DESC, "tanggalPengajuan"));
        model.addAttribute("pengajuanTerbaru", terbaru.stream().limit(5).toList());
        return "petugas/dashboard";
    }

    private String gagal(HttpSession session) {
        Object current = session.getAttribute("PETUGAS_LOGIN_GAGAL");
        int failed = (current instanceof Integer value ? value : 0) + 1;
        session.setAttribute("PETUGAS_LOGIN_GAGAL", failed);
        if (failed >= MAX_FAILED_ATTEMPTS) {
            session.setAttribute("PETUGAS_LOGIN_TERKUNCI_SAMPAI", Instant.now().toEpochMilli() + LOCK_MILLIS);
        }
        return "redirect:/petugas/login?error=1";
    }

    private boolean isLocked(HttpSession session) {
        Object value = session.getAttribute("PETUGAS_LOGIN_TERKUNCI_SAMPAI");
        if (!(value instanceof Long lockedUntil)) return false;
        if (Instant.now().toEpochMilli() >= lockedUntil) {
            session.removeAttribute("PETUGAS_LOGIN_TERKUNCI_SAMPAI");
            session.removeAttribute("PETUGAS_LOGIN_GAGAL");
            return false;
        }
        return true;
    }
}
