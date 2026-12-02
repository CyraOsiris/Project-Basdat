
package com.sistem.inventaris.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sistem.inventaris.model.Peminjaman;

public interface PeminjamanRepository
        extends JpaRepository<Peminjaman, Integer> {

    List<Peminjaman> findByStatusIgnoreCase(String status);

    long countByStatusIgnoreCase(String status);

    List<Peminjaman> findByOrganisasi_IdOrganisasi(Integer idOrganisasi);

    List<Peminjaman> findByStatusIgnoreCaseOrderByTanggalPengajuanDesc(
            String status
    );
}
