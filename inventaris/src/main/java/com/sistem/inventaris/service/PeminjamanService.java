
package com.sistem.inventaris.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sistem.inventaris.model.Barang;
import com.sistem.inventaris.model.DetailPeminjaman;
import com.sistem.inventaris.model.OrganisasiPeminjam;
import com.sistem.inventaris.model.Peminjaman;
import com.sistem.inventaris.model.Petugas;
import com.sistem.inventaris.repository.BarangRepository;
import com.sistem.inventaris.repository.DetailPeminjamanRepository;
import com.sistem.inventaris.repository.OrganisasiPeminjamRepository;
import com.sistem.inventaris.repository.PeminjamanRepository;
import com.sistem.inventaris.repository.PetugasRepository;

@Service
public class PeminjamanService {

    private final PeminjamanRepository peminjamanRepository;
    private final DetailPeminjamanRepository detailPeminjamanRepository;
    private final BarangRepository barangRepository;
    private final OrganisasiPeminjamRepository organisasiPeminjamRepository;
    private final PetugasRepository petugasRepository;

    public PeminjamanService(
            PeminjamanRepository peminjamanRepository,
            DetailPeminjamanRepository detailPeminjamanRepository,
            BarangRepository barangRepository,
            OrganisasiPeminjamRepository organisasiPeminjamRepository,
            PetugasRepository petugasRepository
    ) {
        this.peminjamanRepository = peminjamanRepository;
        this.detailPeminjamanRepository = detailPeminjamanRepository;
        this.barangRepository = barangRepository;
        this.organisasiPeminjamRepository = organisasiPeminjamRepository;
        this.petugasRepository = petugasRepository;
    }

    @Transactional
    public Peminjaman ajukanPeminjaman(
            Integer idOrganisasi,
            LocalDate tanggalRencanaKembali,
            Map<Integer, Integer> daftarBarang
    ) {

        if (idOrganisasi == null) {
            throw new IllegalArgumentException(
                    "ID organisasi harus diisi"
            );
        }

        OrganisasiPeminjam organisasi =
                organisasiPeminjamRepository
                        .findById(idOrganisasi)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Organisasi peminjam tidak ditemukan"
                                )
                        );

        if (tanggalRencanaKembali == null
                || tanggalRencanaKembali.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Tanggal rencana kembali tidak valid"
            );
        }

        if (daftarBarang == null || daftarBarang.isEmpty()) {
            throw new IllegalArgumentException(
                    "Daftar barang peminjaman tidak boleh kosong"
            );
        }

        Peminjaman peminjaman = new Peminjaman();

        peminjaman.setOrganisasi(organisasi);
        peminjaman.setTanggalPengajuan(LocalDate.now());
        peminjaman.setTanggalRencanaKembali(
                tanggalRencanaKembali
        );
        peminjaman.setStatus("Diajukan");

        peminjaman = peminjamanRepository.save(peminjaman);

        for (Map.Entry<Integer, Integer> entry
                : daftarBarang.entrySet()) {

            Integer idBarang = entry.getKey();
            Integer jumlah = entry.getValue();

            if (idBarang == null) {
                throw new IllegalArgumentException(
                        "ID barang harus diisi"
                );
            }

            if (jumlah == null || jumlah <= 0) {
                throw new IllegalArgumentException(
                        "Jumlah barang harus lebih dari 0"
                );
            }

            Barang barang = barangRepository
                    .findById(idBarang)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Barang dengan ID "
                                    + idBarang
                                    + " tidak ditemukan"
                            )
                    );

            if (barang.getTarifPeminjaman() == null) {
                throw new IllegalStateException(
                        "Tarif peminjaman barang "
                        + barang.getNamaBarang()
                        + " belum ditentukan"
                );
            }

            DetailPeminjaman detail = new DetailPeminjaman();

            detail.setPeminjaman(peminjaman);
            detail.setBarang(barang);
            detail.setJumlah(jumlah);
            detail.setTarifSatuan(
                    barang.getTarifPeminjaman()
            );

            detailPeminjamanRepository.save(detail);
        }

        return peminjaman;
    }

    @Transactional
    public Peminjaman setujuiDanSerahkanPeminjaman(
            Integer idPeminjaman,
            Integer idPetugas
    ) {

        if (idPeminjaman == null || idPetugas == null) {
            throw new IllegalArgumentException(
                    "ID peminjaman dan ID petugas harus diisi"
            );
        }

        Peminjaman peminjaman = peminjamanRepository
                .findById(idPeminjaman)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Peminjaman tidak ditemukan"
                        )
                );

        if (!"Diajukan".equalsIgnoreCase(
                peminjaman.getStatus()
        )) {
            throw new IllegalStateException(
                    "Peminjaman tidak dalam status Diajukan"
            );
        }

        Petugas petugas = petugasRepository
                .findById(idPetugas)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Petugas tidak ditemukan"
                        )
                );

        List<DetailPeminjaman> details =
                detailPeminjamanRepository
                        .findByPeminjaman_IdPeminjaman(
                                idPeminjaman
                        );

        if (details.isEmpty()) {
            throw new IllegalStateException(
                    "Peminjaman belum memiliki detail barang"
            );
        }

        for (DetailPeminjaman detail : details) {

            if (detail.getJumlah() == null
                    || detail.getJumlah() <= 0) {
                throw new IllegalStateException(
                        "Jumlah barang pada detail peminjaman "
                        + "tidak valid"
                );
            }

            Integer idBarang =
                    detail.getBarang().getIdBarang();

            Barang barang = barangRepository
                    .findById(idBarang)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Barang tidak ditemukan"
                            )
                    );

            if (barang.getStok() < detail.getJumlah()) {
                throw new IllegalStateException(
                        "Stok barang "
                        + barang.getNamaBarang()
                        + " tidak mencukupi"
                );
            }

            barang.setStok(
                    barang.getStok() - detail.getJumlah()
            );

            barangRepository.save(barang);
        }

        peminjaman.setPetugas(petugas);
        peminjaman.setStatus("Dipinjam");

        return peminjamanRepository.save(peminjaman);
    }

    @Transactional
    public Peminjaman batalkanPengajuanPeminjaman(
            Integer idPeminjaman
    ) {

        if (idPeminjaman == null) {
            throw new IllegalArgumentException(
                    "ID peminjaman harus diisi"
            );
        }

        Peminjaman peminjaman = peminjamanRepository
                .findById(idPeminjaman)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Peminjaman tidak ditemukan"
                        )
                );

        if (!"Diajukan".equalsIgnoreCase(
                peminjaman.getStatus()
        )) {
            throw new IllegalStateException(
                    "Hanya peminjaman berstatus Diajukan "
                    + "yang dapat dibatalkan"
            );
        }

        peminjaman.setStatus("Dibatalkan");

        return peminjamanRepository.save(peminjaman);
    }
}
