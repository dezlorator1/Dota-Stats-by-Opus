package com.dotastats.repository;

import com.dotastats.entity.MatchPlayer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MatchPlayerRepository extends JpaRepository<MatchPlayer, Long> {

    List<MatchPlayer> findByAccountId(Long accountId);

    List<MatchPlayer> findByMatchId(Long matchId);

    @Query("SELECT mp FROM MatchPlayer mp JOIN mp.match m " +
           "WHERE mp.accountId = :accountId " +
           "AND m.startTime BETWEEN :startTime AND :endTime " +
           "ORDER BY m.startTime DESC")
    List<MatchPlayer> findByAccountIdAndMatchStartTimeBetween(
            @Param("accountId") Long accountId,
            @Param("startTime") Long startTime,
            @Param("endTime") Long endTime);
}
