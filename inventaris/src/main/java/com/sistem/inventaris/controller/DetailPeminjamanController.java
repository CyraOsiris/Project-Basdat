
package com.sistem.inventaris.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sistem.inventaris.model.DetailPeminjaman;
import com.sistem.inventaris.repository.DetailPeminjamanRepository;

@RestController
@RequestMapping("/api/detail-peminjaman")
public class DetailPeminjamanController {

    private final DetailPeminjamanRepository
            detailPeminjamanRepository;

    public DetailPeminjamanController(
            DetailPeminjamanRepository
                    detailPeminjamanRepository) {
        this.detailPeminjamanRepository =
                detailPeminjamanRepository;
    }

    // Melihat semua detail barang dari suatu peminjaman
    @GetMapping("/peminjaman/{idPeminjaman}")
    public ResponseEntity<List<DetailPeminjaman>>
            getDetailByPeminjaman(
                    @PathVariable Integer idPeminjaman) {

        List<DetailPeminjaman> details =
                detailPeminjamanRepository
                        .findByPeminjaman_IdPeminjaman(
                                idPeminjaman
                        );

        return ResponseEntity.ok(details);
    }

    // Melihat satu detail peminjaman berdasarkan ID detail
    @GetMapping("/{idDetail}")
    public ResponseEntity<DetailPeminjaman>
            getDetailById(
                    @PathVariable Integer idDetail) {

        return detailPeminjamanRepository
                .findById(idDetail)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }
}
