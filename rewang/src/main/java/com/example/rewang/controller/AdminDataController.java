
package com.example.rewang.controller;

import com.example.rewang.entity.Barang;
import com.example.rewang.entity.Bencana;
import com.example.rewang.entity.Laporan;
import com.example.rewang.repository.BarangRepository;
import com.example.rewang.repository.BencanaRepository;
import com.example.rewang.repository.LaporanRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminDataController {

    private final BarangRepository barangRepo;
    private final BencanaRepository bencanaRepo;
    private final LaporanRepository laporanRepo;

    public AdminDataController(
            BarangRepository barangRepo,
            BencanaRepository bencanaRepo,
            LaporanRepository laporanRepo) {
        this.barangRepo = barangRepo;
        this.bencanaRepo = bencanaRepo;
        this.laporanRepo = laporanRepo;
    }

    // ==================== BARANG ====================

    @GetMapping("/barang")
    public String barang(Model model) {
        model.addAttribute("items", barangRepo.findAll());
        model.addAttribute("item", new Barang());
        return "admin/barang";
    }

    // Tambah barang
    @PostMapping("/barang/simpan")
    public String simpanBarang(
            @RequestParam(required = false) Integer id,
            @RequestParam String namaBarang,
            @RequestParam String satuan,
            @RequestParam Integer stok,
            @RequestParam Integer stokMinimum,
            RedirectAttributes ra) {

        if (namaBarang.isBlank() || satuan.isBlank()
                || stok < 0 || stokMinimum < 0) {
            ra.addFlashAttribute("error", "Data barang tidak valid.");
            return "redirect:/admin/barang";
        }

        Barang b = id == null
                ? new Barang()
                : barangRepo.findById(id).orElseGet(Barang::new);

        b.setNamaBarang(namaBarang.trim());
        b.setSatuan(satuan.trim());
        b.setStok(stok);
        b.setStokMinimum(stokMinimum);
        b.setUpdatedAt(LocalDateTime.now());

        barangRepo.save(b);

        ra.addFlashAttribute("sukses", "Data barang berhasil disimpan.");
        return "redirect:/admin/barang";
    }

    // Halaman edit barang
    @GetMapping("/barang/edit/{id}")
    public String editBarang(
            @PathVariable Integer id,
            Model model,
            RedirectAttributes ra) {

        Barang barang = barangRepo.findById(id).orElse(null);

        if (barang == null) {
            ra.addFlashAttribute("error", "Barang tidak ditemukan.");
            return "redirect:/admin/barang";
        }

        model.addAttribute("barang", barang);
        return "admin/barang/form";
    }

    // Simpan perubahan barang
    @PostMapping("/barang/update/{id}")
    public String updateBarang(
            @PathVariable Integer id,
            @ModelAttribute Barang barang,
            RedirectAttributes ra) {

        Barang dataLama = barangRepo.findById(id).orElse(null);

        if (dataLama == null) {
            ra.addFlashAttribute("error", "Barang tidak ditemukan.");
            return "redirect:/admin/barang";
        }

        if (barang.getNamaBarang() == null
                || barang.getNamaBarang().isBlank()
                || barang.getSatuan() == null
                || barang.getSatuan().isBlank()
                || barang.getStok() == null
                || barang.getStokMinimum() == null
                || barang.getStok() < 0
                || barang.getStokMinimum() < 0) {

            ra.addFlashAttribute("error", "Data barang tidak valid.");
            return "redirect:/admin/barang/edit/" + id;
        }

        dataLama.setNamaBarang(barang.getNamaBarang().trim());
        dataLama.setSatuan(barang.getSatuan().trim());
        dataLama.setStok(barang.getStok());
        dataLama.setStokMinimum(barang.getStokMinimum());
        dataLama.setUpdatedAt(LocalDateTime.now());

        barangRepo.save(dataLama);

        ra.addFlashAttribute("sukses", "Barang berhasil diperbarui.");
        return "redirect:/admin/barang";
    }

    // Hapus barang - mendukung dua pola URL lama
    @PostMapping({"/barang/hapus/{id}", "/barang/{id}/hapus"})
    public String hapusBarang(
            @PathVariable Integer id,
            RedirectAttributes ra) {

        try {
            if (barangRepo.existsById(id)) {
                barangRepo.deleteById(id);
                ra.addFlashAttribute("sukses", "Barang berhasil dihapus.");
            } else {
                ra.addFlashAttribute("error", "Barang tidak ditemukan.");
            }
        } catch (Exception e) {
            ra.addFlashAttribute(
                    "error",
                    "Barang tidak dapat dihapus karena masih digunakan."
            );
        }

        return "redirect:/admin/barang";
    }

    // Transaksi stok masuk dan keluar
    @PostMapping("/barang/{id}/stok")
    public String ubahStok(
            @PathVariable Integer id,
            @RequestParam String tipe,
            @RequestParam Integer jumlah,
            RedirectAttributes ra) {

        Barang barang = barangRepo.findById(id).orElse(null);

        if (barang == null) {
            ra.addFlashAttribute("error", "Barang tidak ditemukan.");
            return "redirect:/admin/barang";
        }

        if (jumlah == null || jumlah <= 0
                || !("masuk".equals(tipe) || "keluar".equals(tipe))) {
            ra.addFlashAttribute("error", "Transaksi stok tidak valid.");
            return "redirect:/admin/barang";
        }

        int stokSekarang = barang.getStok() == null
                ? 0 : barang.getStok();

        if ("keluar".equals(tipe) && jumlah > stokSekarang) {
            ra.addFlashAttribute(
                    "error",
                    "Stok tidak cukup. Stok tersedia: " + stokSekarang
            );
            return "redirect:/admin/barang";
        }

        try {
            int stokBaru = "masuk".equals(tipe)
                    ? Math.addExact(stokSekarang, jumlah)
                    : stokSekarang - jumlah;

            barang.setStok(stokBaru);
            barang.setUpdatedAt(LocalDateTime.now());
            barangRepo.save(barang);

            ra.addFlashAttribute(
                    "sukses",
                    "Stok " + barang.getNamaBarang()
                            + " berhasil diperbarui."
            );
        } catch (ArithmeticException e) {
            ra.addFlashAttribute("error", "Jumlah stok terlalu besar.");
        }

        return "redirect:/admin/barang";
    }

    // ==================== BENCANA ====================

    @GetMapping("/bencana")
    public String bencana() {
        return "redirect:/admin/laporan#data-bencana";
    }

    @PostMapping("/bencana/simpan")
    public String simpanBencana(
            @RequestParam(required = false) Integer id,
            @RequestParam String nama,
            @RequestParam String jenis,
            @RequestParam String lokasi,
            @RequestParam String tanggalKejadian,
            RedirectAttributes ra) {

        Bencana b = id == null
                ? new Bencana()
                : bencanaRepo.findById(id).orElseGet(Bencana::new);

        b.setNama(nama.trim());
        b.setJenis(jenis.trim());
        b.setLokasi(lokasi.trim());
        b.setTanggalKejadian(LocalDate.parse(tanggalKejadian));

        bencanaRepo.save(b);

        ra.addFlashAttribute("sukses", "Data bencana berhasil disimpan.");
        return "redirect:/admin/laporan#data-bencana";
    }

    @PostMapping("/bencana/{id}/hapus")
    public String hapusBencana(
            @PathVariable Integer id,
            RedirectAttributes ra) {

        try {
            bencanaRepo.deleteById(id);
            ra.addFlashAttribute("sukses", "Data bencana dihapus.");
        } catch (Exception e) {
            ra.addFlashAttribute(
                    "error",
                    "Bencana tidak dapat dihapus karena masih digunakan laporan."
            );
        }

        return "redirect:/admin/laporan#data-bencana";
    }

    // ==================== LAPORAN ====================

    @GetMapping("/laporan")
    public String laporan(Model model) {
        model.addAttribute("items", laporanRepo.findAll());
        model.addAttribute(
                "bencanaItems",
                bencanaRepo.findAllByOrderByNamaAsc()
        );
        return "admin/laporan";
    }

    @PostMapping("/laporan/{id}/status")
    public String statusLaporan(
            @PathVariable Integer id,
            @RequestParam String status,
            RedirectAttributes ra) {

        Laporan l = laporanRepo.findById(id).orElse(null);

        if (l == null) {
            ra.addFlashAttribute("error", "Laporan tidak ditemukan.");
            return "redirect:/admin/laporan";
        }

        if (!List.of(
                "DRAFT",
                "TERKIRIM",
                "DIVERIFIKASI",
                "DITOLAK"
        ).contains(status)) {
            ra.addFlashAttribute("error", "Status tidak valid.");
            return "redirect:/admin/laporan";
        }

        l.setStatus(status);
        l.setUpdatedAt(LocalDateTime.now());
        laporanRepo.save(l);

        ra.addFlashAttribute("sukses", "Status laporan diperbarui.");
        return "redirect:/admin/laporan";
    }
}
