
package com.sistem.inventaris.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sistem.inventaris.model.Petugas;

public interface PetugasRepository
        extends JpaRepository<Petugas, Integer> {

    List<Petugas> findByNamaPetugasContainingIgnoreCase(
            String namaPetugas
    );
}
