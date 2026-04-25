package com.divami.familyleague.repository;

import com.divami.familyleague.entity.Sport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SportRepository extends JpaRepository<Sport, Long> {

    boolean existsByNameIgnoreCase(String name);

    Page<Sport> findByIsActiveTrue(Pageable pageable);
}
