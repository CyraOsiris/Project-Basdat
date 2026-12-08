
package com.sistem.inventaris.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sistem.inventaris.model.KategoriBarang;
import com.sistem.inventaris.repository.KategoriBarangRepository;

@Service
public class KategoriBarangService {

    private final KategoriBarangRepository kategoriBarangRepository;

    public KategoriBarangService(
            KategoriBarangRepository kategoriBarangRepository) {
        this.kategoriBarangRepository = kategoriBarangRepository;
    }

    // Menampilkan semua kategori
    public List<KategoriBarang> getAllKategori() {
        return kategoriBarangRepository.findAll();
    }

    // Mengambil kategori berdasarkan ID
    public KategoriBarang getKategoriById(Integer id) {
        return kategoriBarangRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Kategori dengan ID " + id + " tidak ditemukan"
                ));
    }

    // Menambah atau mengubah kategori
    public KategoriBarang saveKategori(KategoriBarang kategori) {
        return kategoriBarangRepository.save(kategori);
    }

    // Membuat kategori baru dengan validasi nama
    public KategoriBarang tambahKategori(String namaKategori) {
        if (namaKategori == null || namaKategori.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kategori wajib diisi.");
        }

        String namaBersih = namaKategori.trim();
        if (namaBersih.length() > 100) {
            throw new IllegalArgumentException("Nama kategori maksimal 100 karakter.");
        }

        if (kategoriBarangRepository.existsByNamaKategoriIgnoreCase(namaBersih)) {
            throw new IllegalArgumentException("Kategori \"" + namaBersih + "\" sudah tersedia.");
        }

        KategoriBarang kategori = new KategoriBarang();
        kategori.setNamaKategori(namaBersih);
        return kategoriBarangRepository.save(kategori);
    }

    // Menghapus kategori
    public void deleteKategori(Integer id) {
        if (!kategoriBarangRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Kategori dengan ID " + id + " tidak ditemukan"
            );
        }

        kategoriBarangRepository.deleteById(id);
    }
}
