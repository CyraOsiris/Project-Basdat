
package com.sistem.inventaris.service;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sistem.inventaris.model.Denda;
import com.sistem.inventaris.model.DetailPeminjaman;
import com.sistem.inventaris.model.Peminjaman;
import com.sistem.inventaris.model.Pengembalian;
import com.sistem.inventaris.repository.DendaRepository;
import com.sistem.inventaris.repository.DetailPeminjamanRepository;
import com.sistem.inventaris.repository.PeminjamanRepository;
import com.sistem.inventaris.repository.PengembalianRepository;

@Service
public class DendaService {

    private static final BigDecimal TARIF_DENDA_PER_UNIT =
            BigDecimal.valueOf(1000);

    private final DendaRepository dendaRepository;
    private final PeminjamanRepository peminjamanRepository;
    private final DetailPeminjamanRepository detailPeminjamanRepository;
    private final PengembalianRepository pengembalianRepository;

    public DendaService(
            DendaRepository dendaRepository,
            PeminjamanRepository peminjamanRepository,
            DetailPeminjamanRepository detailPeminjamanRepository,
            PengembalianRepository pengembalianRepository
    ) {
        this.dendaRepository = dendaRepository;
        this.peminjamanRepository = peminjamanRepository;
        this.detailPeminjamanRepository = detailPeminjamanRepository;
        this.pengembalianRepository = pengembalianRepository;
    }

    @Transactional
    public Optional<Denda> hitungDanSimpanDenda(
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

        if (!"Selesai".equalsIgnoreCase(
                peminjaman.getStatus()
        )) {
            throw new IllegalStateException(
                    "Denda hanya dapat dihitung setelah "
                    + "peminjaman selesai"
            );
        }

        if (peminjaman.getTanggalRencanaKembali() == null
                || peminjaman.getTanggalPengembalianAktual() == null) {
            throw new IllegalStateException(
                    "Tanggal rencana kembali dan tanggal "
                    + "pengembalian aktual harus tersedia"
            );
        }

        List<DetailPeminjaman> details =
                detailPeminjamanRepository
                        .findByPeminjaman_IdPeminjaman(
                                idPeminjaman
                        );

        if (details.isEmpty()) {
            throw new IllegalStateException(
                    "Detail peminjaman tidak ditemukan"
            );
        }

        int totalUnitDipinjam = 0;
        int totalUnitDikembalikan = 0;

        for (DetailPeminjaman detail : details) {

            if (detail.getJumlah() == null
                    || detail.getJumlah() <= 0) {
                throw new IllegalStateException(
                        "Jumlah unit pada detail peminjaman "
                        + "tidak valid"
                );
            }

            totalUnitDipinjam += detail.getJumlah();

            List<Pengembalian> dataPengembalian =
                    pengembalianRepository
                            .findByDetailPeminjaman_IdDetail(
                                    detail.getIdDetail()
                            );

            int jumlahKembali = dataPengembalian.size();

            if (jumlahKembali > detail.getJumlah()) {
                throw new IllegalStateException(
                        "Jumlah unit yang dikembalikan "
                        + "melebihi jumlah yang dipinjam"
                );
            }

            if (jumlahKembali < detail.getJumlah()) {
                throw new IllegalStateException(
                        "Semua unit harus dikembalikan "
                        + "sebelum denda dihitung"
                );
            }

            totalUnitDikembalikan += jumlahKembali;
        }

        if (totalUnitDikembalikan != totalUnitDipinjam) {
            throw new IllegalStateException(
                    "Jumlah unit yang dikembalikan "
                    + "tidak sesuai dengan jumlah pinjaman"
            );
        }

        Optional<Denda> dendaSebelumnya =
                dendaRepository
                        .findByPeminjaman_IdPeminjaman(
                                idPeminjaman
                        );

        if (dendaSebelumnya.isPresent()) {
            return dendaSebelumnya;
        }

        long hariTerlambat = ChronoUnit.DAYS.between(
                peminjaman.getTanggalRencanaKembali(),
                peminjaman.getTanggalPengembalianAktual()
        );

        if (hariTerlambat <= 0) {
            return Optional.empty();
        }

        BigDecimal totalDenda =
                TARIF_DENDA_PER_UNIT
                        .multiply(
                                BigDecimal.valueOf(hariTerlambat)
                        )
                        .multiply(
                                BigDecimal.valueOf(
                                        totalUnitDipinjam
                                )
                        );

        Denda denda = new Denda();

        denda.setPeminjaman(peminjaman);
        denda.setJumlahHariTerlambat(
                Math.toIntExact(hariTerlambat)
        );
        denda.setJumlahUnit(totalUnitDipinjam);
        denda.setTarifDendaPerUnit(
                TARIF_DENDA_PER_UNIT
        );
        denda.setTotalDenda(totalDenda);
        denda.setStatusPembayaran("Belum Dibayar");
        denda.setTanggalPembayaran(null);

        return Optional.of(
                dendaRepository.save(denda)
        );
    }
}
