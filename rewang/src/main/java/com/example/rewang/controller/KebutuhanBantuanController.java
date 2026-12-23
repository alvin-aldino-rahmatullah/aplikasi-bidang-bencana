
package com.example.rewang.controller;

import com.example.rewang.entity.Barang;
import com.example.rewang.entity.KebutuhanBantuan;
import com.example.rewang.entity.Laporan;
import com.example.rewang.entity.User;
import com.example.rewang.repository.BarangRepository;
import com.example.rewang.repository.KebutuhanBantuanRepository;
import com.example.rewang.repository.LaporanRepository;
import com.example.rewang.service.CurrentUserService;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/petugas/kebutuhan")
public class KebutuhanBantuanController {

    public static final int JUMLAH_MAKS = 100;
    public static final int CATATAN_MAKS = 500;

    private final CurrentUserService currentUserService;
    private final LaporanRepository laporanRepository;
    private final BarangRepository barangRepository;
    private final KebutuhanBantuanRepository kebutuhanBantuanRepository;

    public KebutuhanBantuanController(
            CurrentUserService currentUserService,
            LaporanRepository laporanRepository,
            BarangRepository barangRepository,
            KebutuhanBantuanRepository kebutuhanBantuanRepository) {

        this.currentUserService = currentUserService;
        this.laporanRepository = laporanRepository;
        this.barangRepository = barangRepository;
        this.kebutuhanBantuanRepository = kebutuhanBantuanRepository;
    }

    // =====================================================
    // MENAMPILKAN DAFTAR KEBUTUHAN BANTUAN
    // =====================================================

    @GetMapping
    public String daftar(
            Authentication authentication,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer laporanId,
            Model model) {

        User user = currentUserService.requireUser(authentication);

        // Mengambil seluruh laporan milik petugas
        List<Laporan> semuaLaporanUser =
                laporanRepository.findByUserIdOrderByUpdatedAtDesc(
                        user.getId()
                );

        // Laporan yang masih dapat ditambahkan kebutuhan
        List<Laporan> laporanBisaDiubah = semuaLaporanUser.stream()
                .filter(l -> l.isDraft()
                        || Laporan.STATUS_TERKIRIM.equalsIgnoreCase(l.getStatus())
                        || "diajukan".equalsIgnoreCase(l.getStatus()))
                .toList();

        // Mengambil seluruh barang untuk dropdown
        List<Barang> barangList = barangRepository.findAll();

        // Mengambil kebutuhan dari laporan milik petugas
        List<KebutuhanBantuan> semuaKebutuhan = semuaLaporanUser.stream()
                .flatMap(l ->
                        kebutuhanBantuanRepository
                                .findByLaporanId(l.getId())
                                .stream()
                )
                .toList();

        // Menghitung statistik kebutuhan
        long totalSemua = semuaKebutuhan.size();

        long totalMenunggu = semuaKebutuhan.stream()
                .filter(k -> "menunggu".equalsIgnoreCase(k.getStatus()))
                .count();

        long totalDisetujui = semuaKebutuhan.stream()
                .filter(k -> "disetujui".equalsIgnoreCase(k.getStatus()))
                .count();

        long totalDitolak = semuaKebutuhan.stream()
                .filter(k -> "ditolak".equalsIgnoreCase(k.getStatus()))
                .count();

        String selectedStatus = status == null
                ? ""
                : status.trim().toLowerCase();

        // Filter berdasarkan laporan dan status
        List<KebutuhanBantuan> kebutuhanList = semuaKebutuhan.stream()
                .filter(k -> laporanId == null
                        || (k.getLaporan() != null
                        && laporanId.equals(k.getLaporan().getId())))
                .filter(k -> selectedStatus.isEmpty()
                        || selectedStatus.equalsIgnoreCase(k.getStatus()))
                .toList();

        model.addAttribute("totalSemua", totalSemua);
        model.addAttribute("totalMenunggu", totalMenunggu);
        model.addAttribute("totalDisetujui", totalDisetujui);
        model.addAttribute("totalDitolak", totalDitolak);

        model.addAttribute("laporanList", laporanBisaDiubah);
        model.addAttribute("barangList", barangList);
        model.addAttribute("kebutuhanList", kebutuhanList);

        model.addAttribute("selectedStatus", selectedStatus);
        model.addAttribute("selectedLaporanId", laporanId);

        return "petugas/kebutuhan/daftar";
    }

    // =====================================================
    // MENAMBAHKAN KEBUTUHAN BANTUAN
    // =====================================================

    @PostMapping
    @Transactional
    public String tambah(
            Authentication authentication,
            @RequestParam(required = false) Integer laporanId,
            @RequestParam(required = false) Integer barangId,
            @RequestParam(required = false) Integer jumlah,
            @RequestParam(required = false) String catatan,
            RedirectAttributes redirectAttributes) {

        User user = currentUserService.requireUser(authentication);

        // Validasi laporan dan barang
        if (laporanId == null || barangId == null) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Laporan dan barang wajib dipilih."
            );

            return "redirect:/petugas/kebutuhan";
        }

        // Validasi jumlah
        String galatJumlah = validasiJumlah(jumlah);

        if (galatJumlah != null) {
            redirectAttributes.addFlashAttribute("error", galatJumlah);

            return "redirect:/petugas/kebutuhan?laporanId=" + laporanId;
        }

        // Validasi catatan
        String galatCatatan = validasiCatatan(catatan);

        if (galatCatatan != null) {
            redirectAttributes.addFlashAttribute("error", galatCatatan);

            return "redirect:/petugas/kebutuhan?laporanId=" + laporanId;
        }

        // Memastikan laporan milik petugas yang sedang login
        Laporan laporan = laporanRepository
                .findByIdAndUserId(laporanId, user.getId())
                .orElse(null);

        if (laporan == null) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Laporan tidak ditemukan atau bukan milik Anda."
            );

            return "redirect:/petugas/kebutuhan";
        }

        // Memastikan laporan masih dapat diubah
        boolean bisaDiubah = laporan.isDraft()
                || Laporan.STATUS_TERKIRIM.equalsIgnoreCase(laporan.getStatus())
                || "diajukan".equalsIgnoreCase(laporan.getStatus());

        if (!bisaDiubah) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Kebutuhan hanya dapat ditambahkan pada laporan draft atau diajukan."
            );

            return "redirect:/petugas/kebutuhan?laporanId=" + laporanId;
        }

        // Memastikan barang tersedia
        Barang barang = barangRepository
                .findById(barangId)
                .orElse(null);

        if (barang == null) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Data barang tidak ditemukan."
            );

            return "redirect:/petugas/kebutuhan?laporanId=" + laporanId;
        }

        // Mencari apakah barang sudah ada pada laporan yang sama
        KebutuhanBantuan kebutuhan = kebutuhanBantuanRepository
                .findByLaporan_IdAndBarang_Id(laporanId, barangId)
                .orElse(null);

        if (kebutuhan != null) {

            // Barang yang sudah diproses admin tidak boleh ditambahkan ulang
            if (!"menunggu".equalsIgnoreCase(kebutuhan.getStatus())) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "Barang ini sudah diproses Admin dan tidak dapat ditambahkan kembali."
                );

                return "redirect:/petugas/kebutuhan?laporanId=" + laporanId;
            }

            // Menggabungkan jumlah lama dan jumlah baru
            int jumlahLama = kebutuhan.getJumlahDiminta();
            int jumlahBaru = jumlahLama + jumlah;

            // Validasi total jumlah
            if (jumlahBaru > JUMLAH_MAKS) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "Total jumlah barang melebihi batas maksimal "
                                + JUMLAH_MAKS + ". Jumlah saat ini: "
                                + jumlahLama + "."
                );

                return "redirect:/petugas/kebutuhan?laporanId=" + laporanId;
            }

            // Menggabungkan catatan jika catatan baru diisi
            String catatanBaru = catatan == null
                    ? ""
                    : catatan.trim();

            if (!catatanBaru.isEmpty()) {

                String catatanLama = kebutuhan.getCatatan();

                String gabunganCatatan =
                        (catatanLama == null || catatanLama.isBlank())
                                ? catatanBaru
                                : catatanLama + "\n" + catatanBaru;

                if (gabunganCatatan.length() > CATATAN_MAKS) {
                    redirectAttributes.addFlashAttribute(
                            "error",
                            "Gabungan catatan tidak boleh lebih dari "
                                    + CATATAN_MAKS + " karakter."
                    );

                    return "redirect:/petugas/kebutuhan?laporanId=" + laporanId;
                }

                kebutuhan.setCatatan(gabunganCatatan);
            }

            kebutuhan.setJumlahDiminta(jumlahBaru);

            redirectAttributes.addFlashAttribute(
                    "sukses",
                    "Barang sudah tersedia. Jumlah berhasil digabungkan dari "
                            + jumlahLama + " menjadi " + jumlahBaru + "."
            );

        } else {

            // Jika barang belum ada, buat data kebutuhan baru
            kebutuhan = new KebutuhanBantuan();

            kebutuhan.setLaporan(laporan);
            kebutuhan.setBarang(barang);
            kebutuhan.setJumlahDiminta(jumlah);
            kebutuhan.setJumlahDisetujui(0);
            kebutuhan.setStatus("menunggu");

            kebutuhan.setCatatan(
                    catatan == null || catatan.isBlank()
                            ? null
                            : catatan.trim()
            );

            redirectAttributes.addFlashAttribute(
                    "sukses",
                    "Kebutuhan bantuan berhasil ditambahkan."
            );
        }

        // Simpan data kebutuhan
        kebutuhanBantuanRepository.save(kebutuhan);

        return "redirect:/petugas/kebutuhan?laporanId=" + laporanId;
    }

    // =====================================================
    // MENGUBAH KEBUTUHAN BANTUAN
    // =====================================================

    @PostMapping("/{id}/edit")
    @Transactional
    public String edit(
            Authentication authentication,
            @PathVariable Integer id,
            @RequestParam(required = false) Integer jumlah,
            @RequestParam(required = false) String catatan,
            RedirectAttributes redirectAttributes) {

        User user = currentUserService.requireUser(authentication);

        KebutuhanBantuan kebutuhan = kebutuhanBantuanRepository
                .findById(id)
                .orElse(null);

        if (kebutuhan == null
                || kebutuhan.getLaporan() == null
                || kebutuhan.getLaporan().getUser() == null
                || !user.getId().equals(
                        kebutuhan.getLaporan().getUser().getId())) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Data kebutuhan tidak ditemukan atau bukan milik Anda."
            );

            return "redirect:/petugas/kebutuhan";
        }

        Integer laporanId = kebutuhan.getLaporan().getId();

        if (!"menunggu".equalsIgnoreCase(kebutuhan.getStatus())) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Kebutuhan yang sudah diproses tidak dapat diubah."
            );

            return "redirect:/petugas/kebutuhan?laporanId=" + laporanId;
        }

        String galatJumlah = validasiJumlah(jumlah);

        if (galatJumlah != null) {
            redirectAttributes.addFlashAttribute("error", galatJumlah);

            return "redirect:/petugas/kebutuhan?laporanId=" + laporanId;
        }

        String galatCatatan = validasiCatatan(catatan);

        if (galatCatatan != null) {
            redirectAttributes.addFlashAttribute("error", galatCatatan);

            return "redirect:/petugas/kebutuhan?laporanId=" + laporanId;
        }

        kebutuhan.setJumlahDiminta(jumlah);

        kebutuhan.setCatatan(
                catatan == null || catatan.isBlank()
                        ? null
                        : catatan.trim()
        );

        kebutuhanBantuanRepository.save(kebutuhan);

        redirectAttributes.addFlashAttribute(
                "sukses",
                "Kebutuhan bantuan berhasil diperbarui."
        );

        return "redirect:/petugas/kebutuhan?laporanId=" + laporanId;
    }

    // =====================================================
    // MENGHAPUS KEBUTUHAN BANTUAN
    // =====================================================

    @PostMapping("/{id}/hapus")
    @Transactional
    public String hapus(
            Authentication authentication,
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        User user = currentUserService.requireUser(authentication);

        KebutuhanBantuan kebutuhan = kebutuhanBantuanRepository
                .findById(id)
                .orElse(null);

        if (kebutuhan == null
                || kebutuhan.getLaporan() == null
                || kebutuhan.getLaporan().getUser() == null
                || !user.getId().equals(
                        kebutuhan.getLaporan().getUser().getId())) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Data kebutuhan tidak ditemukan atau bukan milik Anda."
            );

            return "redirect:/petugas/kebutuhan";
        }

        Integer laporanId = kebutuhan.getLaporan().getId();

        if (!"menunggu".equalsIgnoreCase(kebutuhan.getStatus())) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Kebutuhan yang sudah diproses tidak dapat dihapus."
            );

            return "redirect:/petugas/kebutuhan?laporanId=" + laporanId;
        }

        kebutuhanBantuanRepository.delete(kebutuhan);

        redirectAttributes.addFlashAttribute(
                "sukses",
                "Kebutuhan bantuan berhasil dihapus."
        );

        return "redirect:/petugas/kebutuhan?laporanId=" + laporanId;
    }

    // =====================================================
    // VALIDASI JUMLAH
    // =====================================================

    public static String validasiJumlah(Integer jumlah) {

        if (jumlah == null || jumlah < 1) {
            return "Jumlah minimal 1.";
        }

        if (jumlah > JUMLAH_MAKS) {
            return "Jumlah melebihi batas.";
        }

        return null;
    }

    // =====================================================
    // VALIDASI CATATAN
    // =====================================================

    public static String validasiCatatan(String catatan) {

        if (catatan != null
                && catatan.trim().length() > CATATAN_MAKS) {

            return "Catatan tidak boleh lebih dari "
                    + CATATAN_MAKS + " karakter.";
        }

        return null;
    }
}
