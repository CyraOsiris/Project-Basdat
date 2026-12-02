
package com.sistem.inventaris.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.servlet.http.HttpSession;
import com.sistem.inventaris.config.PetugasAuthInterceptor;
import org.springframework.web.bind.annotation.RestController;

import com.sistem.inventaris.dto.AjukanPeminjamanRequest;
import com.sistem.inventaris.model.Peminjaman;
import com.sistem.inventaris.service.PeminjamanService;

@RestController
@RequestMapping("/api/peminjaman")
public class PeminjamanController {

    private final PeminjamanService peminjamanService;

    public PeminjamanController(
            PeminjamanService peminjamanService) {
        this.peminjamanService = peminjamanService;
    }

    // Mengajukan peminjaman
    @PostMapping("/ajukan")
    public ResponseEntity<Peminjaman> ajukanPeminjaman(
            @RequestBody AjukanPeminjamanRequest request) {

        Peminjaman peminjaman =
                peminjamanService.ajukanPeminjaman(
                        request.getIdOrganisasi(),
                        request.getTanggalRencanaKembali(),
                        request.getDaftarBarang()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(peminjaman);
    }

    // Menyetujui dan menyerahkan peminjaman
    @PostMapping("/{id}/setujui")
    public ResponseEntity<Peminjaman> setujuiPeminjaman(
            @PathVariable Integer id,
            HttpSession session) {

        Object petugasId = session.getAttribute(PetugasAuthInterceptor.SESSION_ID);
        if (!(petugasId instanceof Integer idPetugas)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Peminjaman peminjaman =
                peminjamanService
                        .setujuiDanSerahkanPeminjaman(
                                id,
                                idPetugas
                        );

        return ResponseEntity.ok(peminjaman);
    }

    // Membatalkan pengajuan peminjaman
    @PostMapping("/{id}/batalkan")
    public ResponseEntity<Peminjaman> batalkanPeminjaman(
            @PathVariable Integer id,
            HttpSession session) {

        if (session.getAttribute(PetugasAuthInterceptor.SESSION_ID) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Peminjaman peminjaman =
                peminjamanService
                        .batalkanPengajuanPeminjaman(id);

        return ResponseEntity.ok(peminjaman);
    }
}
