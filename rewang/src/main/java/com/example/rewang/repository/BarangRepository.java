
package com.example.rewang.repository;

import com.example.rewang.entity.Barang;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BarangRepository extends JpaRepository<Barang, Integer> {

    @Query("select coalesce(sum(b.stok), 0) from Barang b")
    long totalStok();

    @Query("select count(b) from Barang b where b.stok <= b.stokMinimum")
    long countStokMenipis();

    List<Barang> findTop3ByOrderByUpdatedAtDesc();
}
