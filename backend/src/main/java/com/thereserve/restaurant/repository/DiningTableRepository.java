package com.thereserve.restaurant.repository;

import com.thereserve.restaurant.model.DiningTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DiningTableRepository extends JpaRepository<DiningTable, Long> {
    List<DiningTable> findAllByOrderByIdAsc();

    Optional<DiningTable> findByNameIgnoreCase(String name);
}
