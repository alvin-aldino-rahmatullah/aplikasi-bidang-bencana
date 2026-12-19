package com.example.rewang.dto;

import java.util.List;

public record AdminDashboard(
        long totalPengguna,
        long penggunaBaru,
        long totalStok,
        long jenisBarang,
        long stokMenipis,
        long tersalurkan,
        Double perubahan,
        long totalLaporan,
        long menunggu,
        long kebutuhanMenunggu,
        long kejadian,
        List<Pengajuan> pengajuan,
        List<Aktivitas> aktivitas,
        List<Sebaran> sebaran) {

    public record Pengajuan(String kode, String pelapor, String lokasi, String kebutuhan,
                            String status, String kelas, boolean tinjau) {}

    public record Aktivitas(String judul, String detail, String tipe) {}

    public record Sebaran(String lokasi, long jumlah) {}
}
