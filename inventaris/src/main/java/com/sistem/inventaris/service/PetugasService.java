
package com.sistem.inventaris.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sistem.inventaris.model.Petugas;
import com.sistem.inventaris.repository.PetugasRepository;

@Service
public class PetugasService {

    private final PetugasRepository petugasRepository;

    public PetugasService(PetugasRepository petugasRepository) {
        this.petugasRepository = petugasRepository;
    }

    // Menampilkan semua petugas
    public List<Petugas> getAllPetugas() {
        return petugasRepository.findAll();
    }

    // Mencari petugas berdasarkan nama
    public List<Petugas> searchPetugas(String nama) {
        if (nama == null || nama.isBlank()) {
            return getAllPetugas();
        }

        return petugasRepository
                .findByNamaPetugasContainingIgnoreCase(nama);
    }

    // Mengambil petugas berdasarkan ID
    public Petugas getPetugasById(Integer id) {
        return petugasRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Petugas dengan ID " + id + " tidak ditemukan"
                ));
    }

    // Menambah atau mengubah petugas
    public Petugas savePetugas(Petugas petugas) {
        return petugasRepository.save(petugas);
    }

    // Menghapus petugas
    public void deletePetugas(Integer id) {
        if (!petugasRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Petugas dengan ID " + id + " tidak ditemukan"
            );
        }

        petugasRepository.deleteById(id);
    }
}
