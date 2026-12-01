
package com.sistem.inventaris.service;

import java.util.List;

import org.springframework.stereotype.Service;
import com.sistem.inventaris.model.Barang;
import com.sistem.inventaris.repository.BarangRepository;

@Service
public class BarangService {

    private final BarangRepository barangRepository;

    // Constructor injection
    public BarangService(BarangRepository barangRepository) {
        this.barangRepository = barangRepository;
    }

    // Mengambil semua data barang
    public List<Barang> getAllBarang() {
        return barangRepository.findAll();
    }

    // Mencari barang berdasarkan nama
    public List<Barang> searchBarang(String namaBarang) {
        if (namaBarang == null || namaBarang.isBlank()) {
            return getAllBarang();
        }

        return barangRepository
                .findByNamaBarangContainingIgnoreCase(namaBarang);
    }

    // Mengambil barang berdasarkan ID
    public Barang getBarangById(Integer idBarang) {
        return barangRepository.findById(idBarang)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Barang dengan ID " + idBarang + " tidak ditemukan"
                ));
    }

    // Menambah barang atau menyimpan perubahan barang
    public Barang saveBarang(Barang barang) {
        return barangRepository.save(barang);
    }

    // Menghapus barang berdasarkan ID
    public void deleteBarang(Integer idBarang) {
        if (!barangRepository.existsById(idBarang)) {
            throw new IllegalArgumentException(
                    "Barang dengan ID " + idBarang + " tidak ditemukan"
            );
        }

        barangRepository.deleteById(idBarang);
    }
}
