package com.sistem.inventaris.controller;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sistem.inventaris.model.Denda;
import com.sistem.inventaris.service.DendaService;

@RestController
@RequestMapping("/api/denda")
public class DendaController {

    private final DendaService dendaService;

    public DendaController(DendaService dendaService) {
        this.dendaService = dendaService;
    }

    // Hitung denda berdasarkan ID peminjaman
    @PostMapping("/peminjaman/{idPeminjaman}/hitung")
    public ResponseEntity<Denda> hitungDenda(
            @PathVariable Integer idPeminjaman) {

        Optional<Denda> hasil =
                dendaService.hitungDanSimpanDenda(idPeminjaman);

        return hasil
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}