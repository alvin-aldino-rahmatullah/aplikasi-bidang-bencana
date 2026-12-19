package com.example.rewang.repository;

import com.example.rewang.entity.Bencana;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BencanaRepository extends JpaRepository<Bencana, Integer> {
    List<Bencana> findAllByOrderByNamaAsc();

    @Query("select b.lokasi, count(b) from Bencana b where b.lokasi is not null group by b.lokasi order by count(b) desc")
    List<Object[]> sebaranPerLokasi();
}
