
package com.sistem.inventaris.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sistem.inventaris.model.Barang;
import com.sistem.inventaris.model.DetailPeminjaman;
import com.sistem.inventaris.model.Peminjaman;
import com.sistem.inventaris.model.Pengembalian;
import com.sistem.inventaris.repository.BarangRepository;
import com.sistem.inventaris.repository.DetailPeminjamanRepository;
import com.sistem.inventaris.repository.PeminjamanRepository;
import com.sistem.inventaris.repository.PengembalianRepository;

@Service
public class PengembalianService {

    private final PengembalianRepository pengembalianRepository;
    private final DetailPeminjamanRepository detailPeminjamanRepository;
    private final BarangRepository barangRepository;
    private final PeminjamanRepository peminjamanRepository;
    private final DendaService dendaService;

    public PengembalianService(
            PengembalianRepository pengembalianRepository,
            DetailPeminjamanRepository detailPeminjamanRepository,
            BarangRepository barangRepository,
            PeminjamanRepository peminjamanRepository,
            DendaService dendaService
    ) {
        this.pengembalianRepository = pengembalianRepository;
        this.detailPeminjamanRepository = detailPeminjamanRepository;
        this.barangRepository = barangRepository;
        this.peminjamanRepository = peminjamanRepository;
        this.dendaService = dendaService;
    }

    @Transactional
    public Pengembalian catatPengembalianUnit(
            Integer idDetail,
            Integer nomorUnit,
            String kondisiKembali
    ) {

        if (idDetail == null) {
            throw new IllegalArgumentException(
                    "ID detail peminjaman harus diisi"
            );
        }

        DetailPeminjaman detail = detailPeminjamanRepository
                .findById(idDetail)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Detail peminjaman tidak ditemukan"
                        )
                );

        if (detail.getJumlah() == null
                || detail.getJumlah() <= 0) {
            throw new IllegalStateException(
                    "Jumlah barang pada detail tidak valid"
            );
        }

        Peminjaman peminjaman = detail.getPeminjaman();

        if (peminjaman == null) {
            throw new IllegalStateException(
                    "Detail tidak memiliki transaksi peminjaman"
            );
        }

        if (!"Dipinjam".equalsIgnoreCase(
                peminjaman.getStatus()
        )) {
            throw new IllegalStateException(
                    "Peminjaman tidak dalam status Dipinjam"
            );
        }

        if (nomorUnit == null
                || nomorUnit < 1
                || nomorUnit > detail.getJumlah()) {
            throw new IllegalArgumentException(
                    "Nomor unit tidak valid"
            );
        }

        if (kondisiKembali == null
                || kondisiKembali.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Kondisi barang harus diisi"
            );
        }

        List<Pengembalian> pengembalianSebelumnya =
                pengembalianRepository
                        .findByDetailPeminjaman_IdDetail(
                                idDetail
                        );

        for (Pengembalian data : pengembalianSebelumnya) {
            if (data.getNomorUnit() != null
                    && data.getNomorUnit().equals(nomorUnit)) {
                throw new IllegalStateException(
                        "Unit ini sudah dicatat kembali"
                );
            }
        }

        Barang barang = detail.getBarang();

        if (barang == null) {
            throw new IllegalStateException(
                    "Barang pada detail peminjaman tidak ditemukan"
            );
        }

        Pengembalian pengembalian = new Pengembalian();

        pengembalian.setDetailPeminjaman(detail);
        pengembalian.setNomorUnit(nomorUnit);
        pengembalian.setKondisiKembali(
                kondisiKembali.trim()
        );

        // Simpan catatan pengembalian terlebih dahulu.
        // Constraint unik database mencegah unit yang sama
        // dicatat dua kali.
        Pengembalian hasil =
                pengembalianRepository.saveAndFlush(
                        pengembalian
                );

        // Stok bertambah hanya setelah catatan pengembalian
        // berhasil disimpan.
        barang.setStok(barang.getStok() + 1);
        barangRepository.save(barang);

        periksaPenyelesaianPeminjaman(peminjaman);

        return hasil;
    }

    private void periksaPenyelesaianPeminjaman(
            Peminjaman peminjaman
    ) {

        List<DetailPeminjaman> details =
                detailPeminjamanRepository
                        .findByPeminjaman_IdPeminjaman(
                                peminjaman.getIdPeminjaman()
                        );

        if (details.isEmpty()) {
            throw new IllegalStateException(
                    "Peminjaman belum memiliki detail barang"
            );
        }

        for (DetailPeminjaman detail : details) {

            List<Pengembalian> dataPengembalian =
                    pengembalianRepository
                            .findByDetailPeminjaman_IdDetail(
                                    detail.getIdDetail()
                            );

            if (dataPengembalian.size()
                    < detail.getJumlah()) {
                return;
            }
        }

        peminjaman.setTanggalPengembalianAktual(
                LocalDate.now()
        );

        peminjaman.setStatus("Selesai");

        peminjamanRepository.save(peminjaman);

        dendaService.hitungDanSimpanDenda(
                peminjaman.getIdPeminjaman()
        );
    }
}
