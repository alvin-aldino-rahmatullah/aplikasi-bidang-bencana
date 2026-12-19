package com.example.rewang.service;

import com.example.rewang.dto.AdminDashboard;
import com.example.rewang.dto.AdminDashboard.Aktivitas;
import com.example.rewang.dto.AdminDashboard.Pengajuan;
import com.example.rewang.dto.AdminDashboard.Sebaran;
import com.example.rewang.dto.StatistikResponse;
import com.example.rewang.entity.Laporan;
import com.example.rewang.repository.BarangRepository;
import com.example.rewang.repository.BencanaRepository;
import com.example.rewang.repository.DashboardRepository;
import com.example.rewang.repository.FeedbackRepository;
import com.example.rewang.repository.LaporanRepository;
import com.example.rewang.repository.StatistikRepository;
import com.example.rewang.repository.UserRepository;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

@Service
public class AdminDashboardService {

    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private static final StatistikResponse.Ringkasan KOSONG = new StatistikResponse.Ringkasan(0, 0, 0, 0);

    private final LaporanRepository laporanRepository;
    private final BarangRepository barangRepository;
    private final UserRepository userRepository;
    private final FeedbackRepository feedbackRepository;
    private final BencanaRepository bencanaRepository;
    private final StatistikRepository statistikRepository;
    private final DashboardRepository dashboardRepository;

    public AdminDashboardService(LaporanRepository laporanRepository,
                                 BarangRepository barangRepository,
                                 UserRepository userRepository,
                                 FeedbackRepository feedbackRepository,
                                 BencanaRepository bencanaRepository,
                                 StatistikRepository statistikRepository,
                                 DashboardRepository dashboardRepository) {
        this.laporanRepository = laporanRepository;
        this.barangRepository = barangRepository;
        this.userRepository = userRepository;
        this.feedbackRepository = feedbackRepository;
        this.bencanaRepository = bencanaRepository;
        this.statistikRepository = statistikRepository;
        this.dashboardRepository = dashboardRepository;
    }

    public AdminDashboard ringkasan() {
        LocalDate hariIni = LocalDate.now();

        StatistikResponse.Ringkasan semua = ringkasanStatistik(LocalDate.of(2000, 1, 1), hariIni);
        StatistikResponse.Ringkasan periodeIni = ringkasanStatistik(hariIni.minusDays(29), hariIni);
        StatistikResponse.Ringkasan periodeLalu = ringkasanStatistik(hariIni.minusDays(59), hariIni.minusDays(30));

        Double perubahan = periodeLalu.disetujui() == 0
                ? null
                : (periodeIni.disetujui() - periodeLalu.disetujui()) * 100.0 / periodeLalu.disetujui();

        List<Pengajuan> pengajuan = laporanRepository
                .findTop5ByStatusNotOrderByCreatedAtDesc(Laporan.STATUS_DRAFT).stream()
                .map(this::pengajuan)
                .toList();

        List<Sebaran> sebaran = bencanaRepository.sebaranPerLokasi().stream()
                .map(r -> new Sebaran((String) r[0], ((Number) r[1]).longValue()))
                .toList();

        return new AdminDashboard(
                userRepository.count(),
                userRepository.countByCreatedAtAfter(LocalDateTime.now().minusDays(7)),
                barangRepository.totalStok(),
                barangRepository.count(),
                barangRepository.countStokMenipis(),
                semua.disetujui(),
                perubahan,
                laporanRepository.countByStatusNot(Laporan.STATUS_DRAFT),
                laporanRepository.countByStatus(Laporan.STATUS_TERKIRIM),
                dashboardRepository.kebutuhanMenunggu(),
                bencanaRepository.count(),
                pengajuan,
                aktivitas(),
                sebaran);
    }

    // statistik memakai kolom jumlah_diminta/jumlah_disetujui; kalau tabelnya belum cocok, angka jadi 0
    private StatistikResponse.Ringkasan ringkasanStatistik(LocalDate start, LocalDate end) {
        try {
            return statistikRepository.ringkasan(start, end, null, null);
        } catch (DataAccessException e) {
            return KOSONG;
        }
    }

    private Pengajuan pengajuan(Laporan l) {
        boolean menunggu = Laporan.STATUS_TERKIRIM.equals(l.getStatus());
        boolean verif = Laporan.STATUS_DIVERIFIKASI.equals(l.getStatus());
        return new Pengajuan(
                kode(l),
                l.getUser() != null ? l.getUser().getNama() : "-",
                l.getLokasi(),
                dashboardRepository.kebutuhanRingkas(l.getId()),
                menunggu ? "Menunggu" : verif ? "Diverifikasi" : l.getStatus(),
                menunggu ? "warn" : verif ? "ok" : "info",
                menunggu);
    }

    private record Kejadian(LocalDateTime waktu, Aktivitas isi) {}

    private List<Aktivitas> aktivitas() {
        List<Kejadian> semua = new ArrayList<>();

        laporanRepository.findTop5ByStatusNotOrderByCreatedAtDesc(Laporan.STATUS_DRAFT).stream().limit(3)
                .forEach(l -> semua.add(new Kejadian(l.getCreatedAt(), new Aktivitas(
                        "Laporan " + kode(l) + " dikirim",
                        (l.getUser() != null ? l.getUser().getNama() : "-") + " · " + lalu(l.getCreatedAt()),
                        "laporan"))));

        feedbackRepository.findTop3ByOrderByCreatedAtDesc()
                .forEach(f -> semua.add(new Kejadian(f.getCreatedAt(), new Aktivitas(
                        "Feedback untuk " + (f.getLaporan() != null ? kode(f.getLaporan()) : "laporan"),
                        (f.getAdmin() != null ? f.getAdmin().getNama() : "Admin") + " · " + lalu(f.getCreatedAt()),
                        "feedback"))));

        barangRepository.findTop3ByOrderByUpdatedAtDesc()
                .forEach(b -> semua.add(new Kejadian(b.getUpdatedAt(), new Aktivitas(
                        "Stok " + b.getNamaBarang() + " diperbarui",
                        b.getStok() + " " + b.getSatuan() + " · " + lalu(b.getUpdatedAt()),
                        "stok"))));

        return semua.stream()
                .filter(k -> k.waktu() != null)
                .sorted(Comparator.comparing(Kejadian::waktu).reversed())
                .limit(5)
                .map(Kejadian::isi)
                .toList();
    }

    private String kode(Laporan l) {
        return String.format("LPR-%04d", l.getId());
    }

    private String lalu(LocalDateTime t) {
        if (t == null) return "-";
        long menit = Math.max(0, Duration.between(t, LocalDateTime.now()).toMinutes());
        if (menit < 1) return "baru saja";
        if (menit < 60) return menit + " menit lalu";
        if (menit < 60 * 24) return (menit / 60) + " jam lalu";
        if (menit < 60 * 24 * 7) return (menit / (60 * 24)) + " hari lalu";
        return t.format(TGL);
    }
}
