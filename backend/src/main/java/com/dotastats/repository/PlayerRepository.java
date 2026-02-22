package com.dotastats.repository;

import com.dotastats.entity.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {

    List<Player> findTop5ByOrderByViewCountDesc();

    List<Player> findByPersonaNameContainingIgnoreCase(String name);
}
