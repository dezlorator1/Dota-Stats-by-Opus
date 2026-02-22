package com.dotastats.repository;

import com.dotastats.entity.Peer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PeerRepository extends JpaRepository<Peer, Long> {

    List<Peer> findByAccountIdOrderByGamesTogetherDesc(Long accountId);
}
