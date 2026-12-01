
package com.sistem.inventaris.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sistem.inventaris.model.DetailPeminjaman;

public interface DetailPeminjamanRepository
        extends JpaRepository<DetailPeminjaman, Integer> {

    List<DetailPeminjaman> findByPeminjaman_IdPeminjaman(
            Integer idPeminjaman
    );

    List<DetailPeminjaman> findByBarang_IdBarang(
            Integer idBarang
    );
}
