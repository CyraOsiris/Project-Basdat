
package com.sistem.inventaris.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.sistem.inventaris.model.OrganisasiPeminjam;
import com.sistem.inventaris.repository.OrganisasiPeminjamRepository;

@Service
public class OrganisasiPeminjamService {

    private final OrganisasiPeminjamRepository organisasiRepository;

    public OrganisasiPeminjamService(
            OrganisasiPeminjamRepository organisasiRepository) {
        this.organisasiRepository = organisasiRepository;
    }

    // Mengambil semua organisasi
    public List<OrganisasiPeminjam> getAllOrganisasi() {
        return organisasiRepository.findAll();
    }

    // Mencari organisasi berdasarkan nama
    public List<OrganisasiPeminjam> searchOrganisasi(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAllOrganisasi();
        }

        return organisasiRepository
                .findByNamaOrganisasiContainingIgnoreCase(keyword);
    }

    // Mengambil organisasi berdasarkan ID
    public OrganisasiPeminjam getOrganisasiById(Integer id) {
        return organisasiRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Organisasi dengan ID " + id + " tidak ditemukan"
                ));
    }

    // Menambah organisasi
    public OrganisasiPeminjam saveOrganisasi(
            OrganisasiPeminjam organisasi) {
        return organisasiRepository.save(organisasi);
    }

    // Mengubah organisasi berdasarkan ID
    public OrganisasiPeminjam updateOrganisasi(
            Integer id,
            OrganisasiPeminjam dataBaru) {

        OrganisasiPeminjam organisasi = getOrganisasiById(id);

        organisasi.setNamaOrganisasi(dataBaru.getNamaOrganisasi());
        organisasi.setJenisOrganisasi(dataBaru.getJenisOrganisasi());
        organisasi.setKontak(dataBaru.getKontak());

        return organisasiRepository.save(organisasi);
    }

    // Menghapus organisasi
    public void deleteOrganisasi(Integer id) {
        OrganisasiPeminjam organisasi = getOrganisasiById(id);

        organisasiRepository.delete(organisasi);
    }
}
