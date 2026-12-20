package com.example.rewang.repository;

import com.example.rewang.entity.Laporan;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Query dashboard admin yang menyentuh tabel kebutuhan_bantuan.
 * Nama kolom mengikuti StatistikRepository (barang_id, jumlah_diminta).
 * Kalau kolom di database berbeda, hasilnya dikosongkan supaya halaman tetap tampil.
 */
@Repository
public class DashboardRepository {

    private final JdbcTemplate jdbc;

    public DashboardRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long kebutuhanMenunggu() {
        try {
            Long n = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM kebutuhan_bantuan kb JOIN laporan l ON l.id = kb.laporan_id WHERE l.status = ?",
                    Long.class, Laporan.STATUS_TERKIRIM);
            return n == null ? 0 : n;
        } catch (DataAccessException e) {
            return 0;
        }
    }

    public String kebutuhanRingkas(Integer laporanId) {
        try {
            List<String> baris = jdbc.query(
                    "SELECT br.nama_barang, br.satuan, kb.jumlah_diminta FROM kebutuhan_bantuan kb "
                  + "JOIN barang br ON br.id = kb.barang_id WHERE kb.laporan_id = ? ORDER BY kb.id",
                    (rs, i) -> rs.getString(1) + " • " + rs.getLong(3) + " " + rs.getString(2),
                    laporanId);
            if (baris.isEmpty()) return "-";
            return baris.size() == 1 ? baris.get(0) : baris.get(0) + " +" + (baris.size() - 1) + " lainnya";
        } catch (DataAccessException e) {
            return "-";
        }
    }
}
