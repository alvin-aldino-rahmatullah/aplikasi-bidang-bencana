document.addEventListener('DOMContentLoaded', function () {
    var el = document.getElementById('modalUser');
    var form = document.getElementById('formUser');
    if (!el || !form) return;

    function aturMode(edit) {
        el.querySelector('.modal-title').textContent = edit ? 'Edit pengguna' : 'Tambah pengguna';
        form.elements['email'].readOnly = edit;
        el.querySelectorAll('.hanya-edit').forEach(function (n) {
            n.classList.toggle('d-none', !edit);
        });
    }

    function bersihkanError() {
        el.querySelectorAll('.is-invalid').forEach(function (n) { n.classList.remove('is-invalid'); });
        el.querySelectorAll('.invalid-feedback').forEach(function (n) { n.remove(); });
    }

    el.addEventListener('show.bs.modal', function (event) {
        var tombol = event.relatedTarget;
        if (!tombol) return;

        bersihkanError();
        var f = form.elements;

        if (tombol.dataset.mode === 'edit') {
            aturMode(true);
            form.action = tombol.dataset.action;
            f['nama'].value = tombol.dataset.nama;
            f['email'].value = tombol.dataset.email;
            f['password'].value = '';
            f['roleId'].value = tombol.dataset.roleId;
            f['active'].checked = tombol.dataset.active === 'true';
        } else {
            aturMode(false);
            form.action = form.dataset.actionTambah;
            f['nama'].value = '';
            f['email'].value = '';
            f['password'].value = '';
            f['roleId'].value = '';
            f['active'].checked = true;
        }
    });

    if (el.dataset.buka === 'true') {
        bootstrap.Modal.getOrCreateInstance(el).show();
    }
});

document.addEventListener('DOMContentLoaded', function () {
    var el = document.getElementById('modalKonfirmasi');
    if (!el) return;

    var form = document.getElementById('formKonfirmasi');
    var judul = document.getElementById('judulKonfirmasi');
    var pesan = document.getElementById('pesanKonfirmasi');
    var tombol = document.getElementById('tombolKonfirmasi');

    el.addEventListener('show.bs.modal', function (event) {
        var pemicu = event.relatedTarget;
        if (!pemicu) return;

        var nonaktifkan = pemicu.dataset.aksi === 'nonaktifkan';
        form.action = pemicu.dataset.action;

        judul.textContent = nonaktifkan ? 'Nonaktifkan akun?' : 'Aktifkan akun?';
        pesan.textContent = nonaktifkan
            ? 'Akun ' + pemicu.dataset.nama + ' tidak akan bisa login sampai diaktifkan kembali.'
            : 'Akun ' + pemicu.dataset.nama + ' akan bisa login kembali.';
        tombol.textContent = nonaktifkan ? 'Ya, nonaktifkan' : 'Ya, aktifkan';
        tombol.className = 'btn ' + (nonaktifkan ? 'btn-danger' : 'btn-success');
    });
});