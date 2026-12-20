package com.example.rewang.controller;

import com.example.rewang.entity.Bencana;
import com.example.rewang.entity.Dokumentasi;
import com.example.rewang.entity.Feedback;
import com.example.rewang.entity.Laporan;
import com.example.rewang.entity.Barang;
import com.example.rewang.entity.KebutuhanBantuan;
import com.example.rewang.entity.User;
import com.example.rewang.repository.BencanaRepository;
import com.example.rewang.repository.BarangRepository;
import com.example.rewang.repository.KebutuhanBantuanRepository;
import com.example.rewang.repository.DokumentasiRepository;
import com.example.rewang.repository.FeedbackRepository;
import com.example.rewang.repository.LaporanRepository;
import com.example.rewang.service.CurrentUserService;
import com.example.rewang.service.DokumentasiStorageService;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/petugas/laporan")
public class LaporanPetugasController {

    private static final int JUDUL_MAKS = 200;
    private static final int LOKASI_MAKS = 255;
    private static final int DESKRIPSI_MAKS = 5000;

    private final CurrentUserService currentUserService;
    private final LaporanRepository laporanRepository;
    private final BencanaRepository bencanaRepository;
    private final BarangRepository barangRepository;
    private final KebutuhanBantuanRepository kebutuhanBantuanRepository;
    private final DokumentasiRepository dokumentasiRepository;
    private final FeedbackRepository feedbackRepository;
    private final DokumentasiStorageService dokumentasiStorageService;

    public LaporanPetugasController(
            CurrentUserService currentUserService,
            LaporanRepository laporanRepository,
            BencanaRepository bencanaRepository,
            BarangRepository barangRepository,
            KebutuhanBantuanRepository kebutuhanBantuanRepository,
            DokumentasiRepository dokumentasiRepository,
            FeedbackRepository feedbackRepository,
            DokumentasiStorageService dokumentasiStorageService) {
        this.currentUserService = currentUserService;
        this.laporanRepository = laporanRepository;
        this.bencanaRepository = bencanaRepository;
        this.barangRepository = barangRepository;
        this.kebutuhanBantuanRepository = kebutuhanBantuanRepository;
        this.dokumentasiRepository = dokumentasiRepository;
        this.feedbackRepository = feedbackRepository;
        this.dokumentasiStorageService = dokumentasiStorageService;
    }

    // Menampilkan daftar laporan bencana milik petugas yang login
    @GetMapping
    public String daftar(
            Authentication authentication,
            @RequestParam(required = false) String status,
            Model model) {

        User user = currentUserService.requireUser(authentication);

        List<Laporan> laporanList;
        if (status != null && !status.isBlank()) {
            laporanList = laporanRepository.findByUserIdAndStatusOrderByUpdatedAtDesc(
                    user.getId(), status.trim().toLowerCase());
        } else {
            laporanList = laporanRepository.findByUserIdOrderByUpdatedAtDesc(user.getId());
        }

        Map<Integer, Long> jumlahDokumentasi = new LinkedHashMap<>();
        for (Laporan lap : laporanList) {
            jumlahDokumentasi.put(lap.getId(), dokumentasiRepository.countByLaporanId(lap.getId()));
        }

        model.addAttribute("laporanList", laporanList);
        model.addAttribute("jumlahDokumentasi", jumlahDokumentasi);
        model.addAttribute("selectedStatus", status);

        return "petugas/laporan/daftar";
    }

    // Menampilkan form tambah laporan bencana baru
    @GetMapping("/buat")
    public String buatForm(Model model) {
        model.addAttribute("bencanaList", bencanaRepository.findAllByOrderByNamaAsc());
        model.addAttribute("barangList", barangRepository.findAll());
        return "petugas/laporan/buat";
    }

    // Menyimpan laporan bencana baru
    @PostMapping("/buat")
    public String simpan(
            Authentication authentication,
            @RequestParam(required = false) Integer bencanaId,
            @RequestParam(required = false) String judul,
            @RequestParam(required = false) String isi,
            @RequestParam(required = false) String lokasi,
            @RequestParam(required = false) String waktuKejadian,
            @RequestParam(required = false) String deskripsi,
            @RequestParam(defaultValue = "draft") String aksi,
            @RequestParam(value = "dokumentasi", required = false) List<MultipartFile> dokumentasi,
            @RequestParam(value = "barangId", required = false) List<Integer> barangIds,
            @RequestParam(value = "jumlahDiminta", required = false) List<Integer> jumlahDiminta,
            @RequestParam(value = "catatanBarang", required = false) List<String> catatanBarang,
            RedirectAttributes redirectAttributes) {

        User user = currentUserService.requireUser(authentication);

        if (bencanaId == null || judul == null || judul.isBlank() || isi == null || isi.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Jenis bencana, judul, dan isi laporan wajib diisi.");
            return "redirect:/petugas/laporan/buat";
        }

        if (judul.trim().length() > JUDUL_MAKS) {
            redirectAttributes.addFlashAttribute("error", "Judul laporan tidak boleh lebih dari 200 karakter.");
            return "redirect:/petugas/laporan/buat";
        }

        String galatKejadian = validasiKejadian(lokasi, waktuKejadian, deskripsi);
        if (galatKejadian != null) {
            redirectAttributes.addFlashAttribute("error", galatKejadian);
            return "redirect:/petugas/laporan/buat";
        }

        Bencana bencana = bencanaRepository.findById(bencanaId).orElse(null);
        if (bencana == null) {
            redirectAttributes.addFlashAttribute("error", "Data bencana tidak ditemukan.");
            return "redirect:/petugas/laporan/buat";
        }

        LocalDateTime now = LocalDateTime.now();
        boolean ajukan = "ajukan".equalsIgnoreCase(aksi);

        Laporan laporan = new Laporan();
        laporan.setUser(user);
        laporan.setBencana(bencana);
        laporan.setJudul(judul.trim());
        laporan.setIsi(isi.trim());
        laporan.setLokasi(lokasi.trim());
        laporan.setWaktuKejadian(parseWaktu(waktuKejadian));
        laporan.setDeskripsi(bersihkan(deskripsi));
        // Simpan sebagai draft dahulu agar dokumentasi dapat divalidasi dan diunggah.
        laporan.setStatus(Laporan.STATUS_DRAFT);
        laporan.setCreatedAt(now);
        laporan.setUpdatedAt(now);

        laporan = laporanRepository.save(laporan);

        // Simpan dokumentasi yang dipilih saat membuat laporan.
        if (dokumentasi != null) {
            try {
                for (MultipartFile file : dokumentasi) {
                    if (file != null && !file.isEmpty()) {
                        dokumentasiStorageService.unggah(laporan, user, file);
                    }
                }
            } catch (IllegalArgumentException | IllegalStateException | IOException ex) {
                redirectAttributes.addFlashAttribute("error", "Laporan tersimpan sebagai draft, tetapi dokumentasi gagal diunggah: " + ex.getMessage());
                return "redirect:/petugas/laporan/" + laporan.getId();
            }
        }

        // Simpan beberapa kebutuhan barang sekaligus.
        if (barangIds != null && jumlahDiminta != null) {
            for (int i = 0; i < Math.min(barangIds.size(), jumlahDiminta.size()); i++) {
                Integer barangId = barangIds.get(i);
                Integer jumlah = jumlahDiminta.get(i);
                if (barangId == null && jumlah == null) continue;
                if (barangId == null || jumlah == null || jumlah < 1 || jumlah > 1000000) {
                    redirectAttributes.addFlashAttribute("error", "Laporan tersimpan, tetapi ada kebutuhan barang dengan data tidak valid. Silakan tambahkan ulang melalui menu Kebutuhan Bantuan.");
                    return "redirect:/petugas/laporan/" + laporan.getId();
                }
                Barang barang = barangRepository.findById(barangId).orElse(null);
                if (barang == null) {
                    redirectAttributes.addFlashAttribute("error", "Laporan tersimpan, tetapi salah satu barang tidak ditemukan.");
                    return "redirect:/petugas/laporan/" + laporan.getId();
                }
                KebutuhanBantuan kebutuhan = new KebutuhanBantuan();
                kebutuhan.setLaporan(laporan);
                kebutuhan.setBarang(barang);
                kebutuhan.setJumlahDiminta(jumlah);
                kebutuhan.setJumlahDisetujui(0);
                kebutuhan.setStatus("menunggu");
                String catatan = catatanBarang != null && i < catatanBarang.size() ? catatanBarang.get(i) : null;
                kebutuhan.setCatatan(catatan == null || catatan.isBlank() ? null : catatan.trim());
                kebutuhanBantuanRepository.save(kebutuhan);
            }
        }

        if (ajukan) {
            laporan.setStatus(Laporan.STATUS_TERKIRIM);
            laporan.setUpdatedAt(LocalDateTime.now());
            laporanRepository.save(laporan);
            redirectAttributes.addFlashAttribute("sukses", "Laporan, dokumentasi, dan kebutuhan berhasil dibuat serta diajukan ke Admin.");
        } else {
            redirectAttributes.addFlashAttribute("sukses", "Laporan draft berhasil disimpan beserta dokumentasi dan kebutuhan barang.");
        }

        return "redirect:/petugas/laporan/" + laporan.getId();
    }

    // Menampilkan detail laporan bencana
    @GetMapping("/{id}")
    public String detail(
            Authentication authentication,
            @PathVariable Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        User user = currentUserService.requireUser(authentication);

        Laporan laporan = laporanRepository.findByIdAndUserId(id, user.getId()).orElse(null);
        if (laporan == null) {
            redirectAttributes.addFlashAttribute("error", "Laporan tidak ditemukan atau bukan milik Anda.");
            return "redirect:/petugas/laporan";
        }

        List<Dokumentasi> berkasList = dokumentasiRepository.findByLaporanIdOrderByUploadedAtDesc(id);
        List<Feedback> feedbackList = feedbackRepository.findByLaporanIdOrderByCreatedAtDesc(id);

        model.addAttribute("laporan", laporan);
        model.addAttribute("berkasList", berkasList);
        model.addAttribute("feedbackList", feedbackList);

        return "petugas/laporan/detail";
    }

    // Menampilkan form edit laporan bencana draft
    @GetMapping("/{id}/edit")
    public String editForm(
            Authentication authentication,
            @PathVariable Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        User user = currentUserService.requireUser(authentication);

        Laporan laporan = laporanRepository.findByIdAndUserId(id, user.getId()).orElse(null);
        if (laporan == null) {
            redirectAttributes.addFlashAttribute("error", "Laporan tidak ditemukan atau bukan milik Anda.");
            return "redirect:/petugas/laporan";
        }

        if (!laporan.isDraft()) {
            redirectAttributes.addFlashAttribute("error", "Hanya laporan berstatus draft yang dapat diedit.");
            return "redirect:/petugas/laporan/" + id;
        }

        model.addAttribute("laporan", laporan);
        model.addAttribute("bencanaList", bencanaRepository.findAllByOrderByNamaAsc());

        return "petugas/laporan/edit";
    }

    // Menyimpan pembaruan laporan draft
    @PostMapping("/{id}/edit")
    public String update(
            Authentication authentication,
            @PathVariable Integer id,
            @RequestParam(required = false) Integer bencanaId,
            @RequestParam(required = false) String judul,
            @RequestParam(required = false) String isi,
            @RequestParam(required = false) String lokasi,
            @RequestParam(required = false) String waktuKejadian,
            @RequestParam(required = false) String deskripsi,
            @RequestParam(defaultValue = "draft") String aksi,
            RedirectAttributes redirectAttributes) {

        User user = currentUserService.requireUser(authentication);

        Laporan laporan = laporanRepository.findByIdAndUserId(id, user.getId()).orElse(null);
        if (laporan == null) {
            redirectAttributes.addFlashAttribute("error", "Laporan tidak ditemukan atau bukan milik Anda.");
            return "redirect:/petugas/laporan";
        }

        if (!laporan.isDraft()) {
            redirectAttributes.addFlashAttribute("error", "Hanya laporan berstatus draft yang dapat diedit.");
            return "redirect:/petugas/laporan/" + id;
        }

        if (bencanaId == null || judul == null || judul.isBlank() || isi == null || isi.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Jenis bencana, judul, dan isi laporan wajib diisi.");
            return "redirect:/petugas/laporan/" + id + "/edit";
        }

        if (judul.trim().length() > JUDUL_MAKS) {
            redirectAttributes.addFlashAttribute("error", "Judul laporan tidak boleh lebih dari 200 karakter.");
            return "redirect:/petugas/laporan/" + id + "/edit";
        }

        String galatKejadian = validasiKejadian(lokasi, waktuKejadian, deskripsi);
        if (galatKejadian != null) {
            redirectAttributes.addFlashAttribute("error", galatKejadian);
            return "redirect:/petugas/laporan/" + id + "/edit";
        }

        Bencana bencana = bencanaRepository.findById(bencanaId).orElse(null);
        if (bencana == null) {
            redirectAttributes.addFlashAttribute("error", "Data bencana tidak ditemukan.");
            return "redirect:/petugas/laporan/" + id + "/edit";
        }

        boolean ajukan = "ajukan".equalsIgnoreCase(aksi);

        laporan.setBencana(bencana);
        laporan.setJudul(judul.trim());
        laporan.setIsi(isi.trim());
        laporan.setLokasi(lokasi.trim());
        laporan.setWaktuKejadian(parseWaktu(waktuKejadian));
        laporan.setDeskripsi(bersihkan(deskripsi));
        if (ajukan) {
            laporan.setStatus(Laporan.STATUS_TERKIRIM);
        }
        laporan.setUpdatedAt(LocalDateTime.now());

        laporanRepository.save(laporan);

        if (ajukan) {
            redirectAttributes.addFlashAttribute("sukses", "Laporan bencana berhasil diperbarui dan diajukan ke Admin.");
        } else {
            redirectAttributes.addFlashAttribute("sukses", "Laporan draft berhasil diperbarui.");
        }

        return "redirect:/petugas/laporan/" + id;
    }

    // Mengajukan laporan draft ke admin
    @PostMapping("/{id}/ajukan")
    public String ajukan(
            Authentication authentication,
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        User user = currentUserService.requireUser(authentication);

        Laporan laporan = laporanRepository.findByIdAndUserId(id, user.getId()).orElse(null);
        if (laporan == null) {
            redirectAttributes.addFlashAttribute("error", "Laporan tidak ditemukan atau bukan milik Anda.");
            return "redirect:/petugas/laporan";
        }

        if (!laporan.isDraft()) {
            redirectAttributes.addFlashAttribute("error", "Laporan ini sudah diajukan sebelumnya.");
            return "redirect:/petugas/laporan/" + id;
        }

        laporan.setStatus(Laporan.STATUS_TERKIRIM);
        laporan.setUpdatedAt(LocalDateTime.now());
        laporanRepository.save(laporan);

        redirectAttributes.addFlashAttribute("sukses", "Laporan berhasil diajukan ke Admin untuk verifikasi.");
        return "redirect:/petugas/laporan/" + id;
    }

    // Menghapus laporan draft
    @PostMapping("/{id}/hapus")
    public String hapus(
            Authentication authentication,
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        User user = currentUserService.requireUser(authentication);

        Laporan laporan = laporanRepository.findByIdAndUserId(id, user.getId()).orElse(null);
        if (laporan == null) {
            redirectAttributes.addFlashAttribute("error", "Laporan tidak ditemukan atau bukan milik Anda.");
            return "redirect:/petugas/laporan";
        }

        if (!laporan.isDraft()) {
            redirectAttributes.addFlashAttribute("error", "Hanya laporan berstatus draft yang dapat dihapus.");
            return "redirect:/petugas/laporan/" + id;
        }

        try {
            dokumentasiStorageService.hapusSemuaDokumentasiLaporan(user, id);
        } catch (IOException e) {
            // log and continue
        }

        laporanRepository.delete(laporan);

        redirectAttributes.addFlashAttribute("sukses", "Laporan draft berhasil dihapus.");
        return "redirect:/petugas/laporan";
    }

    // ---- helper ----

    /** Mengembalikan pesan galat, atau null bila data kejadian valid. */
    static String validasiKejadian(String lokasi, String waktuKejadian, String deskripsi) {
        if (lokasi == null || lokasi.isBlank()) {
            return "Lokasi kejadian wajib diisi.";
        }
        if (lokasi.trim().length() > LOKASI_MAKS) {
            return "Lokasi kejadian tidak boleh lebih dari " + LOKASI_MAKS + " karakter.";
        }
        if (waktuKejadian == null || waktuKejadian.isBlank()) {
            return "Waktu kejadian wajib diisi.";
        }
        if (parseWaktu(waktuKejadian) == null) {
            return "Format waktu kejadian tidak valid.";
        }
        if (deskripsi != null && deskripsi.trim().length() > DESKRIPSI_MAKS) {
            return "Deskripsi tidak boleh lebih dari " + DESKRIPSI_MAKS + " karakter.";
        }
        return null;
    }

    /** Input datetime-local berformat yyyy-MM-dd'T'HH:mm. Null jika tidak valid. */
    static LocalDateTime parseWaktu(String waktu) {
        if (waktu == null || waktu.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(waktu.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static String bersihkan(String teks) {
        return teks == null || teks.isBlank() ? null : teks.trim();
    }
}