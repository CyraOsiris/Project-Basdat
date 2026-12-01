
package com.sistem.inventaris.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sistem.inventaris.model.Barang;

public interface BarangRepository
        extends JpaRepository<Barang, Integer> {

    List<Barang> findByNamaBarangContainingIgnoreCase(String namaBarang);

    List<Barang> findByKategori_IdKategori(Integer idKategori);
}
