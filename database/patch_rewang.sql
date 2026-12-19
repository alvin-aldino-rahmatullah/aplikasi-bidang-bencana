-- REWANG schema alignment patch for the supplied bantuan_bencana database (MariaDB 10.4+)
-- Backup database first. This script preserves existing rows.
USE bantuan_bencana;

-- Columns required by Laporan.java. IF NOT EXISTS makes the patch safe to re-run.
ALTER TABLE laporan
  ADD COLUMN IF NOT EXISTS lokasi VARCHAR(255) NULL AFTER judul,
  ADD COLUMN IF NOT EXISTS deskripsi TEXT NULL AFTER lokasi,
  ADD COLUMN IF NOT EXISTS waktu_kejadian DATETIME NULL AFTER deskripsi;

-- Existing dump stores report body in `isi`; make it nullable because the current
-- application writes to the dedicated `deskripsi` column. Preserve existing text.
ALTER TABLE laporan MODIFY COLUMN isi TEXT NULL;

-- Align application status constants with a flexible string column.
UPDATE laporan SET status = UPPER(status) WHERE status IS NOT NULL;
ALTER TABLE laporan MODIFY COLUMN status VARCHAR(30) NOT NULL DEFAULT 'DRAFT';

-- Populate new fields from the legacy `isi` text when possible. Existing rows are retained.
UPDATE laporan
SET deskripsi = COALESCE(deskripsi, isi)
WHERE deskripsi IS NULL AND isi IS NOT NULL;

-- Keep existing role model: only admin and petugas are application users.
-- Existing user records are not deleted.

-- The current upload service stores files in path_file/nama_file. These legacy
-- columns are retained but made nullable so new uploads can be saved by the app.
ALTER TABLE dokumentasi
  MODIFY COLUMN uploaded_by INT(10) UNSIGNED NULL,
  MODIFY COLUMN file_url VARCHAR(500) NULL;

