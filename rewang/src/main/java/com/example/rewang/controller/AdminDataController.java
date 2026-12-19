package com.example.rewang.controller;

import com.example.rewang.entity.Barang;
import com.example.rewang.entity.Bencana;
import com.example.rewang.entity.Laporan;
import com.example.rewang.repository.BarangRepository;
import com.example.rewang.repository.BencanaRepository;
import com.example.rewang.repository.LaporanRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

    public AdminDataController(BarangRepository barangRepo, BencanaRepository bencanaRepo, LaporanRepository laporanRepo) {
        this.barangRepo = barangRepo; this.bencanaRepo = bencanaRepo; this.laporanRepo = laporanRepo;
    }

    @GetMapping("/barang")
    public String barang(Model model) { model.addAttribute("items", barangRepo.findAll()); model.addAttribute("item", new Barang()); return "admin/barang"; }

    @PostMapping("/barang/simpan")
    public String simpanBarang(@RequestParam(required=false) Integer id, @RequestParam String namaBarang,
            @RequestParam String satuan, @RequestParam Integer stok, @RequestParam Integer stokMinimum,
            RedirectAttributes ra) {
        if (stok < 0 || stokMinimum < 0) { ra.addFlashAttribute("error", "Stok tidak boleh negatif."); return "redirect:/admin/barang"; }
        Barang b = id == null ? new Barang() : barangRepo.findById(id).orElseGet(Barang::new);
        b.setNamaBarang(namaBarang.trim()); b.setSatuan(satuan.trim()); b.setStok(stok); b.setStokMinimum(stokMinimum); b.setUpdatedAt(LocalDateTime.now());
        barangRepo.save(b); ra.addFlashAttribute("sukses", "Data barang berhasil disimpan."); return "redirect:/admin/barang";
    }

    @PostMapping("/barang/{id}/hapus")
    public String hapusBarang(@PathVariable Integer id, RedirectAttributes ra) {
        if (barangRepo.existsById(id)) barangRepo.deleteById(id);
        ra.addFlashAttribute("sukses", "Data barang dihapus jika tidak sedang digunakan."); return "redirect:/admin/barang";
    }

    @GetMapping("/bencana")
    public String bencana() { return "redirect:/admin/laporan#data-bencana"; }

    @PostMapping("/bencana/simpan")
    public String simpanBencana(@RequestParam(required=false) Integer id, @RequestParam String nama,
            @RequestParam String jenis, @RequestParam String lokasi, @RequestParam String tanggalKejadian,
            RedirectAttributes ra) {
        Bencana b = id == null ? new Bencana() : bencanaRepo.findById(id).orElseGet(Bencana::new);
        b.setNama(nama.trim()); b.setJenis(jenis.trim()); b.setLokasi(lokasi.trim()); b.setTanggalKejadian(LocalDate.parse(tanggalKejadian));
        bencanaRepo.save(b); ra.addFlashAttribute("sukses", "Data bencana berhasil disimpan."); return "redirect:/admin/laporan#data-bencana";
    }

    @PostMapping("/bencana/{id}/hapus")
    public String hapusBencana(@PathVariable Integer id, RedirectAttributes ra) {
        try { bencanaRepo.deleteById(id); ra.addFlashAttribute("sukses", "Data bencana dihapus."); }
        catch (Exception e) { ra.addFlashAttribute("error", "Bencana tidak dapat dihapus karena masih digunakan laporan."); }
        return "redirect:/admin/laporan#data-bencana";
    }

    @PostMapping("/barang/{id}/stok")
    public String ubahStok(@PathVariable Integer id, @RequestParam String tipe, @RequestParam Integer jumlah, RedirectAttributes ra) {
        Barang barang = barangRepo.findById(id).orElse(null);
        if (barang == null) { ra.addFlashAttribute("error", "Barang tidak ditemukan."); return "redirect:/admin/barang"; }
        if (jumlah == null || jumlah <= 0 || !("masuk".equals(tipe) || "keluar".equals(tipe))) {
            ra.addFlashAttribute("error", "Jenis transaksi atau jumlah stok tidak valid."); return "redirect:/admin/barang";
        }
        int stokSekarang = barang.getStok() == null ? 0 : barang.getStok();
        if ("keluar".equals(tipe) && jumlah > stokSekarang) {
            ra.addFlashAttribute("error", "Stok tidak cukup. Stok tersedia: " + stokSekarang + "."); return "redirect:/admin/barang";
        }
        barang.setStok("masuk".equals(tipe) ? Math.addExact(stokSekarang, jumlah) : stokSekarang - jumlah);
        barang.setUpdatedAt(LocalDateTime.now()); barangRepo.save(barang);
        ra.addFlashAttribute("sukses", "Stok " + barang.getNamaBarang() + " berhasil diperbarui.");
        return "redirect:/admin/barang";
    }

    @GetMapping("/laporan")
    public String laporan(Model model) { model.addAttribute("items", laporanRepo.findAll()); model.addAttribute("bencanaItems", bencanaRepo.findAllByOrderByNamaAsc()); return "admin/laporan"; }

    @PostMapping("/laporan/{id}/status")
    public String statusLaporan(@PathVariable Integer id, @RequestParam String status, RedirectAttributes ra) {
        Laporan l = laporanRepo.findById(id).orElse(null);
        if (l == null) { ra.addFlashAttribute("error", "Laporan tidak ditemukan."); return "redirect:/admin/laporan"; }
        if (!java.util.List.of("DRAFT", "TERKIRIM", "DIVERIFIKASI", "DITOLAK").contains(status)) {
            ra.addFlashAttribute("error", "Status tidak valid."); return "redirect:/admin/laporan";
        }
        l.setStatus(status); l.setUpdatedAt(LocalDateTime.now()); laporanRepo.save(l);
        ra.addFlashAttribute("sukses", "Status laporan diperbarui."); return "redirect:/admin/laporan";
    }
}
