package com.example.rewang.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class KebutuhanBantuanControllerTest {

    @Test
    void jumlahMinimalSatu() {
        assertNotNull(KebutuhanBantuanController.validasiJumlah(null));
        assertNotNull(KebutuhanBantuanController.validasiJumlah(0));
        assertNotNull(KebutuhanBantuanController.validasiJumlah(-5));
        assertNull(KebutuhanBantuanController.validasiJumlah(1));
    }

    @Test
    void jumlahTidakBolehMelebihiBatas() {
        assertNull(KebutuhanBantuanController.validasiJumlah(KebutuhanBantuanController.JUMLAH_MAKS));
        assertNotNull(KebutuhanBantuanController.validasiJumlah(KebutuhanBantuanController.JUMLAH_MAKS + 1));
    }

    @Test
    void catatanBolehKosongTetapDibatasiPanjangnya() {
        assertNull(KebutuhanBantuanController.validasiCatatan(null));
        assertNull(KebutuhanBantuanController.validasiCatatan(""));
        assertNull(KebutuhanBantuanController.validasiCatatan("a".repeat(KebutuhanBantuanController.CATATAN_MAKS)));
        assertEquals(
                "Catatan tidak boleh lebih dari 500 karakter.",
                KebutuhanBantuanController.validasiCatatan("a".repeat(KebutuhanBantuanController.CATATAN_MAKS + 1)));
    }
}