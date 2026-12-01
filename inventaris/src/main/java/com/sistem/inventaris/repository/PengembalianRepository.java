
package com.sistem.inventaris.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sistem.inventaris.model.Pengembalian;

public interface PengembalianRepository
        extends JpaRepository<Pengembalian, Integer> {

    List<Pengembalian> findByDetailPeminjaman_IdDetail(
            Integer idDetail
    );

    List<Pengembalian> findByKondisiKembaliIgnoreCase(
            String kondisiKembali
    );
}
