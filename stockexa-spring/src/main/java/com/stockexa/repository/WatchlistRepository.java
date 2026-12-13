package com.stockexa.repository;

import com.stockexa.entity.WatchlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface WatchlistRepository extends JpaRepository<WatchlistItem, Integer> {
    Optional<WatchlistItem> findByToken(String token);

    @Modifying
    @Query("DELETE FROM WatchlistItem w WHERE w.token = :token")
    void deleteByToken(String token);
}