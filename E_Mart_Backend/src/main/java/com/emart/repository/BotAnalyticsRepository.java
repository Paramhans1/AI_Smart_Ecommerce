package com.emart.repository;

import com.emart.model.BotAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BotAnalyticsRepository extends JpaRepository<BotAnalytics, Long> {
    long countByUserRole(String userRole);
    long countByCommandType(String commandType);
}