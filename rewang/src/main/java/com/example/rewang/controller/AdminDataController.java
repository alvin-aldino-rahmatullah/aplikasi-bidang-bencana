
package com.example.rewang.controller;

import com.example.rewang.entity.Barang;
import com.example.rewang.entity.Bencana;
import com.example.rewang.entity.Dokumentasi;
import com.example.rewang.entity.Feedback;
import com.example.rewang.entity.User;
import com.example.rewang.entity.KebutuhanBantuan;
import com.example.rewang.entity.Laporan;

import com.example.rewang.repository.BarangRepository;
import com.example.rewang.repository.BencanaRepository;
import com.example.rewang.repository.DokumentasiRepository;
import com.example.rewang.repository.FeedbackRepository;
import com.example.rewang.repository.KebutuhanBantuanRepository;
import com.example.rewang.repository.LaporanRepository;

import com.example.rewang.service.DokumentasiStorageService;
import com.example.rewang.service.CurrentUserService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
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
    private final DokumentasiRepository dokumentasiRepo;
    private final KebutuhanBantuanRepository kebutuhanRepo;
    private final FeedbackRepository feedbackRepo;
    private final CurrentUserService currentUserService;
    private final DokumentasiStorageService dokumentasiStorageService;
    private final Path uploadRoot;

    public AdminDataController(
            BarangRepository barangRepo,
            BencanaRepository bencanaRepo,
            LaporanRepository laporanRepo,
            DokumentasiRepository dokumentasiRepo,
            KebutuhanBantuanRepository kebutuhanRepo,
            FeedbackRepository feedbackRepo,
            CurrentUserService currentUserService,
            DokumentasiStorageService dokumentasiStorageService,
            @Value("${rewang.upload-dir:uploads}") String uploadDir) {

        this.barangRepo = barangRepo;
        this.bencanaRepo = bencanaRepo;
        this.laporanRepo = laporanRepo;
        this.dokumentasiRepo = dokumentasiRepo;
        this.kebutuhanRepo = kebutuhanRepo;
        this.feedbackRepo = feedbackRepo;
        this.currentUserService = currentUserService;
        this.dokumentasiStorageService = dokumentasiStorageService;
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    // =====================================================
    // KELOLA BARANG
    // =====================================================

    @GetMapping("/barang")
    public String barang(Model model) {

        model.addAttribute("items", barangRepo.findAll());
        model.addAttribute("item", new Barang());

        return "admin/barang";
    }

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

    @PostMapping({"/barang/hapus/{id}", "/barang/{id}/hapus"})
    public String hapusBarang(
            @PathVariable Integer id,
            RedirectAttributes ra) {

        try {

            if (barangRepo.existsById(id)) {

                barangRepo.deleteById(id);

                ra.addFlashAttribute(
                        "sukses",
                        "Barang berhasil dihapus."
                );

            } else {

                ra.addFlashAttribute(
                        "error",
                        "Barang tidak ditemukan."
                );
            }

        } catch (Exception e) {

            ra.addFlashAttribute(
                    "error",
                    "Barang tidak dapat dihapus karena masih digunakan."
            );
        }

        return "redirect:/admin/barang";
    }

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

            ra.addFlashAttribute(
                    "error",
                    "Jumlah stok terlalu besar."
            );
        }

        return "redirect:/admin/barang";
    }

    // =====================================================
    // KELOLA DATA BENCANA
    // =====================================================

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

        ra.addFlashAttribute(
                "sukses",
                "Data bencana berhasil disimpan."
        );

        return "redirect:/admin/laporan#data-bencana";
    }

    @PostMapping("/bencana/{id}/hapus")
    public String hapusBencana(
            @PathVariable Integer id,
            RedirectAttributes ra) {

        try {

            bencanaRepo.deleteById(id);

            ra.addFlashAttribute(
                    "sukses",
                    "Data bencana berhasil dihapus."
            );

        } catch (Exception e) {

            ra.addFlashAttribute(
                    "error",
                    "Bencana tidak dapat dihapus karena masih digunakan laporan."
            );
        }

        return "redirect:/admin/laporan#data-bencana";
    }

    // =====================================================
    // LAPORAN BENCANA
    // =====================================================

    @GetMapping("/laporan")
    public String laporan(Model model) {

        List<Laporan> laporanList = laporanRepo.findAll();

        Map<Integer, List<Dokumentasi>> dokumentasiMap =
                new LinkedHashMap<>();

        Map<Integer, List<KebutuhanBantuan>> kebutuhanMap =
                new LinkedHashMap<>();

        Map<Integer, List<Feedback>> feedbackMap = new LinkedHashMap<>();

        for (Laporan laporan : laporanList) {

            dokumentasiMap.put(
                    laporan.getId(),
                    dokumentasiRepo.findByLaporanIdOrderByCreatedAtDesc(
                            laporan.getId()
                    )
            );

            kebutuhanMap.put(
                    laporan.getId(),
                    kebutuhanRepo.findByLaporanId(
                            laporan.getId()
                    )
            );

            feedbackMap.put(laporan.getId(),
                    feedbackRepo.findByLaporanIdOrderByCreatedAtDesc(laporan.getId()));
        }

        model.addAttribute("items", laporanList);

        // Tabel verifikasi di atas: hanya laporan yang belum diverifikasi.
        // Laporan yang sudah diverifikasi tampil di Data Kejadian Bencana.
        model.addAttribute("pendingItems",
                laporanList.stream()
                        .filter(l -> !"diverifikasi".equals(l.getStatus()))
                        .collect(java.util.stream.Collectors.toList()));
        model.addAttribute("verifiedItems",
                laporanList.stream()
                        .filter(l -> "diverifikasi".equals(l.getStatus()))
                        .collect(java.util.stream.Collectors.toList()));

        model.addAttribute(
                "dokumentasiMap",
                dokumentasiMap
        );

        model.addAttribute(
                "kebutuhanMap",
                kebutuhanMap
        );
        model.addAttribute("feedbackMap", feedbackMap);

        model.addAttribute(
                "bencanaItems",
                bencanaRepo.findAllByOrderByNamaAsc()
        );

        return "admin/laporan";
    }

    // =====================================================
    // DETAIL LAPORAN (deskripsi, dokumentasi, kebutuhan, feedback, verifikasi)
    // =====================================================

    @GetMapping("/laporan/{id}")
    public String detailLaporan(@PathVariable Integer id,
                                Model model,
                                RedirectAttributes ra) {

        Laporan laporan = laporanRepo.findById(id).orElse(null);

        if (laporan == null) {
            ra.addFlashAttribute("error", "Laporan tidak ditemukan.");
            return "redirect:/admin/laporan";
        }

        model.addAttribute("l", laporan);
        model.addAttribute("dokumentasi",
                dokumentasiRepo.findByLaporanIdOrderByCreatedAtDesc(id));
        model.addAttribute("kebutuhan", kebutuhanRepo.findByLaporanId(id));
        model.addAttribute("feedback",
                feedbackRepo.findByLaporanIdOrderByCreatedAtDesc(id));

        return "admin/laporan-detail";
    }

    // =====================================================
    // VERIFIKASI STATUS LAPORAN
    // =====================================================

    @PostMapping("/laporan/{id}/status")
    public String statusLaporan(
            @PathVariable Integer id,
            @RequestParam String status,
            RedirectAttributes ra) {

        Laporan l = laporanRepo.findById(id).orElse(null);

        if (l == null) {

            ra.addFlashAttribute(
                    "error",
                    "Laporan tidak ditemukan."
            );

            return "redirect:/admin/laporan";
        }

        if (!List.of(
                "draft",
                "diajukan",
                "diverifikasi",
                "ditolak"
        ).contains(status.toLowerCase())) {

            ra.addFlashAttribute(
                    "error",
                    "Status laporan tidak valid."
            );

            return "redirect:/admin/laporan";
        }

        l.setStatus(status.toLowerCase());
        l.setUpdatedAt(LocalDateTime.now());

        laporanRepo.save(l);

        ra.addFlashAttribute(
                "sukses",
                "Status laporan berhasil diperbarui."
        );

        return "redirect:/admin/laporan";
    }

    // =====================================================
    // FEEDBACK ADMIN UNTUK PETUGAS
    // =====================================================

    @PostMapping("/laporan/{id}/feedback")
    public String kirimFeedback(
            Authentication authentication,
            @PathVariable Integer id,
            @RequestParam String isi,
            RedirectAttributes ra) {

        Laporan laporan = laporanRepo.findById(id).orElse(null);
        if (laporan == null) {
            ra.addFlashAttribute("error", "Laporan tidak ditemukan.");
            return "redirect:/admin/laporan/" + id;
        }
        if (isi == null || isi.isBlank()) {
            ra.addFlashAttribute("error", "Feedback tidak boleh kosong.");
            return "redirect:/admin/laporan/" + id;
        }

        User admin = currentUserService.requireUser(authentication);
        Feedback feedback = new Feedback();
        feedback.setLaporan(laporan);
        feedback.setAdmin(admin);
        feedback.setIsi(isi.trim());
        feedback.setCreatedAt(LocalDateTime.now());
        feedbackRepo.save(feedback);

        ra.addFlashAttribute("sukses", "Feedback berhasil dikirim kepada petugas.");
        return "redirect:/admin/laporan/" + id;
    }

    // =====================================================
    // LIHAT DOKUMENTASI LAPORAN
    // =====================================================

    @GetMapping("/laporan/{laporanId}/dokumentasi/{dokId}")
    public ResponseEntity<Resource> lihatDokumentasi(
            @PathVariable Integer laporanId,
            @PathVariable Integer dokId) {

        Dokumentasi dokumen = dokumentasiRepo
                .findByIdAndLaporanId(dokId, laporanId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Dokumentasi tidak ditemukan."
                        )
                );

        Path target = uploadRoot
                .resolve(dokumen.getFileUrl())
                .normalize();

        if (!target.startsWith(uploadRoot)
                || !Files.isRegularFile(target)) {

            throw new IllegalArgumentException(
                    "File dokumentasi tidak ditemukan."
            );
        }

        String namaFile = dokumen.getDisplayName();

        return ResponseEntity.ok()
                .contentType(
                        dokumentasiStorageService.mediaType(namaFile)
                )
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + namaFile.replace("\"", "") + "\""
                )
                .body(new FileSystemResource(target));
    }

    // =====================================================
    // VERIFIKASI KEBUTUHAN BARANG
    // =====================================================

    @PostMapping("/laporan/{laporanId}/kebutuhan/{id}/verifikasi")
    public String verifikasiKebutuhan(
            @PathVariable Integer laporanId,
            @PathVariable Integer id,
            @RequestParam String status,
            @RequestParam Integer jumlahDisetujui,
            @RequestParam(required = false) String catatan,
            RedirectAttributes ra) {

        KebutuhanBantuan kebutuhan = kebutuhanRepo
                .findById(id)
                .orElse(null);

        if (kebutuhan == null
                || kebutuhan.getLaporan() == null
                || !kebutuhan.getLaporan().getId().equals(laporanId)) {

            ra.addFlashAttribute(
                    "error",
                    "Permintaan kebutuhan barang tidak ditemukan."
            );

            return "redirect:/admin/laporan/" + laporanId;
        }

        if (!List.of(
                "menunggu",
                "disetujui",
                "ditolak"
        ).contains(status)) {

            ra.addFlashAttribute(
                    "error",
                    "Status verifikasi tidak valid."
            );

            return "redirect:/admin/laporan/" + laporanId;
        }

        if (jumlahDisetujui == null
                || jumlahDisetujui < 0
                || jumlahDisetujui > kebutuhan.getJumlahDiminta()) {

            ra.addFlashAttribute(
                    "error",
                    "Jumlah barang yang disetujui tidak valid."
            );

            return "redirect:/admin/laporan/" + laporanId;
        }

        if ("disetujui".equals(status) && jumlahDisetujui == 0) {

            ra.addFlashAttribute(
                    "error",
                    "Jumlah barang yang disetujui harus lebih dari 0."
            );

            return "redirect:/admin/laporan/" + laporanId;
        }

        if ("ditolak".equals(status)) {
            jumlahDisetujui = 0;
        }

        kebutuhan.setStatus(status);
        kebutuhan.setJumlahDisetujui(jumlahDisetujui);
        kebutuhan.setCatatan(catatan);

        kebutuhanRepo.save(kebutuhan);

        ra.addFlashAttribute(
                "sukses",
                "Verifikasi kebutuhan barang berhasil disimpan."
        );

        return "redirect:/admin/laporan/" + laporanId;
    }
}
