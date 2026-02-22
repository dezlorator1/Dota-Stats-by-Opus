package com.dotastats.repository;

import com.dotastats.entity.PlayerHeroStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlayerHeroStatsRepository extends JpaRepository<PlayerHeroStats, Long> {

    List<PlayerHeroStats> findByAccountId(Long accountId);
}
