
package com.sistem.inventaris.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sistem.inventaris.model.Denda;

public interface DendaRepository
        extends JpaRepository<Denda, Integer> {

    Optional<Denda> findByPeminjaman_IdPeminjaman(
            Integer idPeminjaman
    );

    List<Denda> findByStatusPembayaranIgnoreCase(
            String statusPembayaran
    );
}
