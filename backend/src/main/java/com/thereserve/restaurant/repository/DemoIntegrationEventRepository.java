package com.thereserve.restaurant.repository;

import com.thereserve.restaurant.model.DemoIntegrationEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DemoIntegrationEventRepository extends JpaRepository<DemoIntegrationEvent, Long> {
    List<DemoIntegrationEvent> findAllByOrderByCreatedAtDesc();
}
