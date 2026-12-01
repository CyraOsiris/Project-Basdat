
package com.sistem.inventaris.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sistem.inventaris.model.OrganisasiPeminjam;

public interface OrganisasiPeminjamRepository
        extends JpaRepository<OrganisasiPeminjam, Integer> {

    List<OrganisasiPeminjam> findByNamaOrganisasiContainingIgnoreCase(
            String namaOrganisasi
    );

    List<OrganisasiPeminjam> findByJenisOrganisasiIgnoreCase(
            String jenisOrganisasi
    );
}
