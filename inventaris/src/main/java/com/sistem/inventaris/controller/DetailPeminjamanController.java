
package com.sistem.inventaris.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sistem.inventaris.model.DetailPeminjaman;
import com.sistem.inventaris.service.DetailPeminjamanService;

@RestController
@RequestMapping("/api/detail-peminjaman")
public class DetailPeminjamanController {

    private final DetailPeminjamanService detailPeminjamanService;

    public DetailPeminjamanController(
            DetailPeminjamanService detailPeminjamanService) {
        this.detailPeminjamanService = detailPeminjamanService;
    }

    // Mengambil semua detail peminjaman
    @GetMapping
    public ResponseEntity<List<DetailPeminjaman>>
            getAllDetailPeminjaman() {

        return ResponseEntity.ok(
                detailPeminjamanService.getAllDetailPeminjaman()
        );
    }

    // Mengambil detail berdasarkan ID peminjaman
    @GetMapping("/peminjaman/{idPeminjaman}")
    public ResponseEntity<List<DetailPeminjaman>>
            getDetailByPeminjaman(
                    @PathVariable Integer idPeminjaman) {

        return ResponseEntity.ok(
                detailPeminjamanService
                        .getDetailByPeminjaman(idPeminjaman)
        );
    }

    // Mengambil detail berdasarkan ID barang
    @GetMapping("/barang/{idBarang}")
    public ResponseEntity<List<DetailPeminjaman>>
            getDetailByBarang(
                    @PathVariable Integer idBarang) {

        return ResponseEntity.ok(
                detailPeminjamanService
                        .getDetailByBarang(idBarang)
        );
    }

    // Mengambil satu detail berdasarkan ID detail
    @GetMapping("/{idDetail}")
    public ResponseEntity<DetailPeminjaman>
            getDetailById(
                    @PathVariable Integer idDetail) {

        try {
            return ResponseEntity.ok(
                    detailPeminjamanService
                            .getDetailPeminjamanById(idDetail)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
