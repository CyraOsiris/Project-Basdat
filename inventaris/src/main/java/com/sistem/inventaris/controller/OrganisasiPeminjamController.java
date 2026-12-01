
package com.sistem.inventaris.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sistem.inventaris.model.OrganisasiPeminjam;
import com.sistem.inventaris.service.OrganisasiPeminjamService;

@RestController
@RequestMapping("/api/organisasi-peminjam")
public class OrganisasiPeminjamController {

    private final OrganisasiPeminjamService organisasiService;

    public OrganisasiPeminjamController(
            OrganisasiPeminjamService organisasiService) {
        this.organisasiService = organisasiService;
    }

    // GET semua organisasi atau cari berdasarkan nama
    @GetMapping
    public List<OrganisasiPeminjam> getAllOrganisasi(
            @RequestParam(required = false) String keyword) {

        return organisasiService.searchOrganisasi(keyword);
    }

    // GET organisasi berdasarkan ID
    @GetMapping("/{id}")
    public OrganisasiPeminjam getOrganisasiById(
            @PathVariable Integer id) {

        return organisasiService.getOrganisasiById(id);
    }

    // POST tambah organisasi
    @PostMapping
    public ResponseEntity<OrganisasiPeminjam> createOrganisasi(
            @RequestBody OrganisasiPeminjam organisasi) {

        OrganisasiPeminjam saved =
                organisasiService.saveOrganisasi(organisasi);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT ubah organisasi
    @PutMapping("/{id}")
    public OrganisasiPeminjam updateOrganisasi(
            @PathVariable Integer id,
            @RequestBody OrganisasiPeminjam organisasi) {

        return organisasiService.updateOrganisasi(id, organisasi);
    }

    // DELETE organisasi
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrganisasi(
            @PathVariable Integer id) {

        organisasiService.deleteOrganisasi(id);

        return ResponseEntity.noContent().build();
    }
}
