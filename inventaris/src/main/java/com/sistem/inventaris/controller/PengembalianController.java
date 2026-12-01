
package com.sistem.inventaris.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sistem.inventaris.dto.CatatPengembalianRequest;
import com.sistem.inventaris.model.Pengembalian;
import com.sistem.inventaris.service.PengembalianService;

@RestController
@RequestMapping("/api/pengembalian")
public class PengembalianController {

    private final PengembalianService pengembalianService;

    public PengembalianController(
            PengembalianService pengembalianService) {
        this.pengembalianService = pengembalianService;
    }

    // Mencatat pengembalian satu unit barang
    @PostMapping("/unit")
    public ResponseEntity<Pengembalian>
            catatPengembalianUnit(
                    @RequestBody CatatPengembalianRequest request) {

        Pengembalian hasil =
                pengembalianService.catatPengembalianUnit(
                        request.getIdDetail(),
                        request.getNomorUnit(),
                        request.getKondisiKembali()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(hasil);
    }
}
