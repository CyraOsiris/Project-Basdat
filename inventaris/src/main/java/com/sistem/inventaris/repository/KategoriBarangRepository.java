
package com.sistem.inventaris.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sistem.inventaris.model.KategoriBarang;

public interface KategoriBarangRepository
        extends JpaRepository<KategoriBarang, Integer> {

    boolean existsByNamaKategoriIgnoreCase(String namaKategori);
}
