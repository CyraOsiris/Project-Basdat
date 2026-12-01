
package com.sistem.inventaris.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sistem.inventaris.model.DetailPeminjaman;
import com.sistem.inventaris.repository.DetailPeminjamanRepository;

@Service
public class DetailPeminjamanService {

    private final DetailPeminjamanRepository
            detailPeminjamanRepository;

    public DetailPeminjamanService(
            DetailPeminjamanRepository
                    detailPeminjamanRepository) {
        this.detailPeminjamanRepository =
                detailPeminjamanRepository;
    }

    // Mengambil semua detail peminjaman
    public List<DetailPeminjaman> getAllDetailPeminjaman() {
        return detailPeminjamanRepository.findAll();
    }

    // Mengambil detail berdasarkan ID detail
    public DetailPeminjaman getDetailPeminjamanById(
            Integer idDetail) {

        return detailPeminjamanRepository.findById(idDetail)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Detail peminjaman dengan ID "
                        + idDetail
                        + " tidak ditemukan"
                ));
    }

    // Mengambil semua detail dari satu peminjaman
    public List<DetailPeminjaman> getDetailByPeminjaman(
            Integer idPeminjaman) {

        return detailPeminjamanRepository
                .findByPeminjaman_IdPeminjaman(idPeminjaman);
    }

    // Mengambil detail peminjaman berdasarkan barang
    public List<DetailPeminjaman> getDetailByBarang(
            Integer idBarang) {

        return detailPeminjamanRepository
                .findByBarang_IdBarang(idBarang);
    }
}
