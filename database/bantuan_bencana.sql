-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 19 Des 2026 pada 14.05
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `bantuan_bencana`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `barang`
--

CREATE TABLE `barang` (
  `id` int(10) UNSIGNED NOT NULL,
  `nama_barang` varchar(150) NOT NULL,
  `satuan` varchar(30) NOT NULL,
  `stok` int(11) NOT NULL DEFAULT 0,
  `stok_minimum` int(11) NOT NULL DEFAULT 0,
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ;

--
-- Dumping data untuk tabel `barang`
--

INSERT INTO `barang` (`id`, `nama_barang`, `satuan`, `stok`, `stok_minimum`, `updated_at`) VALUES
(1, 'Beras', 'kg', 500, 100, '2026-10-04 16:30:19'),
(2, 'Air mineral', 'dus', 200, 50, '2026-10-04 16:30:19'),
(3, 'Selimut', 'buah', 150, 30, '2026-10-04 16:30:19');

-- --------------------------------------------------------

--
-- Struktur dari tabel `bencana`
--

CREATE TABLE `bencana` (
  `id` int(10) UNSIGNED NOT NULL,
  `nama_bencana` varchar(150) NOT NULL,
  `jenis` varchar(50) NOT NULL,
  `lokasi` varchar(255) NOT NULL,
  `tanggal_kejadian` date NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `bencana`
--

INSERT INTO `bencana` (`id`, `nama_bencana`, `jenis`, `lokasi`, `tanggal_kejadian`) VALUES
(1, 'Banjir Contoh', 'banjir', 'Kab. Contoh', '2026-10-01');

-- --------------------------------------------------------

--
-- Struktur dari tabel `chat_ai`
--

CREATE TABLE `chat_ai` (
  `id` int(10) UNSIGNED NOT NULL,
  `user_id` int(10) UNSIGNED NOT NULL,
  `pesan` text NOT NULL,
  `balasan` text DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `dokumentasi`
--

CREATE TABLE `dokumentasi` (
  `id` int(10) UNSIGNED NOT NULL,
  `laporan_id` int(10) UNSIGNED NOT NULL,
  `uploaded_by` int(10) UNSIGNED NOT NULL,
  `file_url` varchar(500) NOT NULL,
  `jenis_file` varchar(30) NOT NULL DEFAULT 'foto',
  `keterangan` varchar(255) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `nama_file` varchar(255) DEFAULT NULL,
  `path_file` varchar(255) DEFAULT NULL,
  `uploaded_at` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `feedback`
--

CREATE TABLE `feedback` (
  `id` int(10) UNSIGNED NOT NULL,
  `laporan_id` int(10) UNSIGNED NOT NULL,
  `admin_id` int(10) UNSIGNED NOT NULL,
  `isi` text NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Trigger `feedback`
--
DELIMITER $$
CREATE TRIGGER `trg_feedback_hanya_admin` BEFORE INSERT ON `feedback` FOR EACH ROW BEGIN
  IF (SELECT r.nama_role FROM users u JOIN roles r ON r.id = u.role_id
      WHERE u.id = NEW.admin_id) <> 'admin' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Feedback hanya boleh dari admin';
  END IF;
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Struktur dari tabel `kebutuhan_bantuan`
--

CREATE TABLE `kebutuhan_bantuan` (
  `id` int(10) UNSIGNED NOT NULL,
  `laporan_id` int(10) UNSIGNED NOT NULL,
  `barang_id` int(10) UNSIGNED NOT NULL,
  `jumlah_diminta` int(11) NOT NULL,
  `jumlah_disetujui` int(11) NOT NULL DEFAULT 0,
  `status` enum('menunggu','disetujui','ditolak') NOT NULL DEFAULT 'menunggu',
  `catatan` text DEFAULT NULL
) ;

--
-- Trigger `kebutuhan_bantuan`
--
DELIMITER $$
CREATE TRIGGER `trg_kebutuhan_disetujui` AFTER UPDATE ON `kebutuhan_bantuan` FOR EACH ROW BEGIN
  IF NEW.status = 'disetujui' AND OLD.status <> 'disetujui' THEN
    UPDATE barang SET stok = stok - NEW.jumlah_disetujui
    WHERE id = NEW.barang_id;
  END IF;
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Struktur dari tabel `laporan`
--

CREATE TABLE `laporan` (
  `id` int(10) UNSIGNED NOT NULL,
  `user_id` int(10) UNSIGNED NOT NULL,
  `bencana_id` int(10) UNSIGNED NOT NULL,
  `verified_by` int(10) UNSIGNED DEFAULT NULL,
  `judul` varchar(200) NOT NULL,
  `isi` text NOT NULL,
  `status` enum('draft','diajukan','diverifikasi','ditolak') NOT NULL DEFAULT 'draft',
  `verified_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `laporan`
--

INSERT INTO `laporan` (`id`, `user_id`, `bencana_id`, `verified_by`, `judul`, `isi`, `status`, `verified_at`, `created_at`, `updated_at`) VALUES
(1, 2, 1, NULL, 'hhv', 'Lokasi kejadian: CIREBON\nWaktu kejadian: 2026-11-16T00:30\n\nDeskripsi: hg', 'draft', NULL, '2026-11-16 00:30:12', '2026-11-16 00:30:12');

--
-- Trigger `laporan`
--
DELIMITER $$
CREATE TRIGGER `trg_laporan_hanya_petugas` BEFORE INSERT ON `laporan` FOR EACH ROW BEGIN
  IF (SELECT r.nama_role FROM users u JOIN roles r ON r.id = u.role_id
      WHERE u.id = NEW.user_id) <> 'petugas' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Laporan hanya boleh dibuat oleh petugas';
  END IF;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `trg_verifikasi_hanya_admin` BEFORE UPDATE ON `laporan` FOR EACH ROW BEGIN
  IF NEW.verified_by IS NOT NULL AND NOT (NEW.verified_by <=> OLD.verified_by) THEN
    IF (SELECT r.nama_role FROM users u JOIN roles r ON r.id = u.role_id
        WHERE u.id = NEW.verified_by) <> 'admin' THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Verifikasi hanya boleh oleh admin';
    END IF;
  END IF;
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Struktur dari tabel `permissions`
--

CREATE TABLE `permissions` (
  `id` smallint(5) UNSIGNED NOT NULL,
  `kode` varchar(50) NOT NULL,
  `keterangan` varchar(150) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `permissions`
--

INSERT INTO `permissions` (`id`, `kode`, `keterangan`) VALUES
(1, 'LOGIN_LOGOUT', 'Login dan logout'),
(2, 'KELOLA_USER', 'Kelola user'),
(3, 'AKSES_DASHBOARD_ADMIN', 'Akses dashboard admin'),
(4, 'KELOLA_STOK_BARANG', 'Kelola stok barang'),
(5, 'LIHAT_STATISTIK', 'Lihat statistik'),
(6, 'VERIFIKASI_LAPORAN', 'Verifikasi laporan'),
(7, 'BERI_FEEDBACK', 'Beri feedback (extend verifikasi laporan)'),
(8, 'AKSES_DASHBOARD_PETUGAS', 'Akses dashboard petugas'),
(9, 'CHAT_AI', 'Chat AI'),
(10, 'KELOLA_LAPORAN_CRUD', 'Kelola laporan (CRUD)'),
(11, 'LIHAT_FEEDBACK', 'Lihat feedback'),
(12, 'LIST_KEBUTUHAN_BANTUAN', 'List kebutuhan bantuan'),
(13, 'DOKUMENTASI_BENCANA', 'Dokumentasi bencana'),
(14, 'GENERATE_SUBMIT_LAPORAN', 'Generate dan submit laporan');

-- --------------------------------------------------------

--
-- Struktur dari tabel `roles`
--

CREATE TABLE `roles` (
  `id` tinyint(3) UNSIGNED NOT NULL,
  `nama_role` varchar(30) NOT NULL,
  `keterangan` varchar(150) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `roles`
--

INSERT INTO `roles` (`id`, `nama_role`, `keterangan`) VALUES
(1, 'admin', 'Mengelola user, stok, verifikasi laporan, dan statistik'),
(2, 'petugas', 'Membuat laporan, dokumentasi, dan kebutuhan bantuan di lapangan');

-- --------------------------------------------------------

--
-- Struktur dari tabel `role_permissions`
--

CREATE TABLE `role_permissions` (
  `role_id` tinyint(3) UNSIGNED NOT NULL,
  `permission_id` smallint(5) UNSIGNED NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `role_permissions`
--

INSERT INTO `role_permissions` (`role_id`, `permission_id`) VALUES
(1, 1),
(1, 2),
(1, 3),
(1, 4),
(1, 5),
(1, 6),
(1, 7),
(2, 1),
(2, 8),
(2, 9),
(2, 10),
(2, 11),
(2, 12),
(2, 13),
(2, 14);

-- --------------------------------------------------------

--
-- Struktur dari tabel `users`
--

CREATE TABLE `users` (
  `id` int(10) UNSIGNED NOT NULL,
  `nama` varchar(100) NOT NULL,
  `email` varchar(150) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role_id` tinyint(3) UNSIGNED NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `users`
--

INSERT INTO `users` (`id`, `nama`, `email`, `password_hash`, `role_id`, `is_active`, `created_at`) VALUES
(1, 'Admin Utama', 'admin@gmail.com', '$2a$10$ilyVxYkFGS7rqMMHHY/ai.Qil3UY7W/Lf0SVmLVRtuAiHxRlOYvFW', 1, 1, '2026-10-04 16:30:19'),
(2, 'Petugas Satu', 'petugas@example.com', '$2a$10$ilyVxYkFGS7rqMMHHY/ai.Qil3UY7W/Lf0SVmLVRtuAiHxRlOYvFW', 2, 1, '2026-10-04 16:30:19');

-- --------------------------------------------------------

--
-- Stand-in struktur untuk tampilan `v_hak_akses_user`
-- (Lihat di bawah untuk tampilan aktual)
--
CREATE TABLE `v_hak_akses_user` (
`user_id` int(10) unsigned
,`nama` varchar(100)
,`nama_role` varchar(30)
,`permission` varchar(50)
);

-- --------------------------------------------------------

--
-- Stand-in struktur untuk tampilan `v_statistik_laporan`
-- (Lihat di bawah untuk tampilan aktual)
--
CREATE TABLE `v_statistik_laporan` (
`total_laporan` bigint(21)
,`menunggu_verifikasi` decimal(23,0)
,`terverifikasi` decimal(23,0)
,`ditolak` decimal(23,0)
);

-- --------------------------------------------------------

--
-- Stand-in struktur untuk tampilan `v_stok_menipis`
-- (Lihat di bawah untuk tampilan aktual)
--
CREATE TABLE `v_stok_menipis` (
`id` int(10) unsigned
,`nama_barang` varchar(150)
,`stok` int(11)
,`stok_minimum` int(11)
);

-- --------------------------------------------------------

--
-- Struktur untuk view `v_hak_akses_user`
--
DROP TABLE IF EXISTS `v_hak_akses_user`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v_hak_akses_user`  AS SELECT `u`.`id` AS `user_id`, `u`.`nama` AS `nama`, `r`.`nama_role` AS `nama_role`, `p`.`kode` AS `permission` FROM (((`users` `u` join `roles` `r` on(`r`.`id` = `u`.`role_id`)) join `role_permissions` `rp` on(`rp`.`role_id` = `r`.`id`)) join `permissions` `p` on(`p`.`id` = `rp`.`permission_id`)) ;

-- --------------------------------------------------------

--
-- Struktur untuk view `v_statistik_laporan`
--
DROP TABLE IF EXISTS `v_statistik_laporan`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v_statistik_laporan`  AS SELECT count(0) AS `total_laporan`, sum(`laporan`.`status` = 'diajukan') AS `menunggu_verifikasi`, sum(`laporan`.`status` = 'diverifikasi') AS `terverifikasi`, sum(`laporan`.`status` = 'ditolak') AS `ditolak` FROM `laporan` ;

-- --------------------------------------------------------

--
-- Struktur untuk view `v_stok_menipis`
--
DROP TABLE IF EXISTS `v_stok_menipis`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v_stok_menipis`  AS SELECT `barang`.`id` AS `id`, `barang`.`nama_barang` AS `nama_barang`, `barang`.`stok` AS `stok`, `barang`.`stok_minimum` AS `stok_minimum` FROM `barang` WHERE `barang`.`stok` <= `barang`.`stok_minimum` ;

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `barang`
--
ALTER TABLE `barang`
  ADD PRIMARY KEY (`id`);

--
-- Indeks untuk tabel `bencana`
--
ALTER TABLE `bencana`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_bencana_tanggal` (`tanggal_kejadian`);

--
-- Indeks untuk tabel `chat_ai`
--
ALTER TABLE `chat_ai`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_chat_user` (`user_id`,`created_at`);

--
-- Indeks untuk tabel `dokumentasi`
--
ALTER TABLE `dokumentasi`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_dok_laporan` (`laporan_id`),
  ADD KEY `fk_dok_user` (`uploaded_by`);

--
-- Indeks untuk tabel `feedback`
--
ALTER TABLE `feedback`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_feedback_laporan` (`laporan_id`),
  ADD KEY `fk_feedback_admin` (`admin_id`);

--
-- Indeks untuk tabel `kebutuhan_bantuan`
--
ALTER TABLE `kebutuhan_bantuan`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_kebutuhan` (`laporan_id`,`barang_id`),
  ADD KEY `fk_kebutuhan_barang` (`barang_id`);

--
-- Indeks untuk tabel `laporan`
--
ALTER TABLE `laporan`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_laporan_status` (`status`),
  ADD KEY `fk_laporan_user` (`user_id`),
  ADD KEY `fk_laporan_bencana` (`bencana_id`),
  ADD KEY `fk_laporan_verifier` (`verified_by`);

--
-- Indeks untuk tabel `permissions`
--
ALTER TABLE `permissions`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_permissions_kode` (`kode`);

--
-- Indeks untuk tabel `roles`
--
ALTER TABLE `roles`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_roles_nama` (`nama_role`);

--
-- Indeks untuk tabel `role_permissions`
--
ALTER TABLE `role_permissions`
  ADD PRIMARY KEY (`role_id`,`permission_id`),
  ADD KEY `fk_rp_permission` (`permission_id`);

--
-- Indeks untuk tabel `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_users_email` (`email`),
  ADD KEY `fk_users_role` (`role_id`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `barang`
--
ALTER TABLE `barang`
  MODIFY `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `bencana`
--
ALTER TABLE `bencana`
  MODIFY `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT untuk tabel `chat_ai`
--
ALTER TABLE `chat_ai`
  MODIFY `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `dokumentasi`
--
ALTER TABLE `dokumentasi`
  MODIFY `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `feedback`
--
ALTER TABLE `feedback`
  MODIFY `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `kebutuhan_bantuan`
--
ALTER TABLE `kebutuhan_bantuan`
  MODIFY `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `laporan`
--
ALTER TABLE `laporan`
  MODIFY `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT untuk tabel `permissions`
--
ALTER TABLE `permissions`
  MODIFY `id` smallint(5) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- AUTO_INCREMENT untuk tabel `roles`
--
ALTER TABLE `roles`
  MODIFY `id` tinyint(3) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT untuk tabel `users`
--
ALTER TABLE `users`
  MODIFY `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `chat_ai`
--
ALTER TABLE `chat_ai`
  ADD CONSTRAINT `fk_chat_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `dokumentasi`
--
ALTER TABLE `dokumentasi`
  ADD CONSTRAINT `fk_dok_laporan` FOREIGN KEY (`laporan_id`) REFERENCES `laporan` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_dok_user` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`id`) ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `feedback`
--
ALTER TABLE `feedback`
  ADD CONSTRAINT `fk_feedback_admin` FOREIGN KEY (`admin_id`) REFERENCES `users` (`id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_feedback_laporan` FOREIGN KEY (`laporan_id`) REFERENCES `laporan` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `kebutuhan_bantuan`
--
ALTER TABLE `kebutuhan_bantuan`
  ADD CONSTRAINT `fk_kebutuhan_barang` FOREIGN KEY (`barang_id`) REFERENCES `barang` (`id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_kebutuhan_laporan` FOREIGN KEY (`laporan_id`) REFERENCES `laporan` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `laporan`
--
ALTER TABLE `laporan`
  ADD CONSTRAINT `fk_laporan_bencana` FOREIGN KEY (`bencana_id`) REFERENCES `bencana` (`id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_laporan_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_laporan_verifier` FOREIGN KEY (`verified_by`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `role_permissions`
--
ALTER TABLE `role_permissions`
  ADD CONSTRAINT `fk_rp_permission` FOREIGN KEY (`permission_id`) REFERENCES `permissions` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_rp_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `users`
--
ALTER TABLE `users`
  ADD CONSTRAINT `fk_users_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
