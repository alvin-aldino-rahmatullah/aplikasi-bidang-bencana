
package com.example.rewang.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "kebutuhan_bantuan")
public class KebutuhanBantuan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "laporan_id", nullable = false)
    private Laporan laporan;

    @ManyToOne
    @JoinColumn(name = "barang_id", nullable = false)
    private Barang barang;

    @Column(name = "jumlah_diminta", nullable = false)
    private Integer jumlahDiminta;

    @Column(name = "jumlah_disetujui", nullable = false)
    private Integer jumlahDisetujui = 0;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "menunggu";

    @Column(name = "catatan")
    private String catatan;
}
