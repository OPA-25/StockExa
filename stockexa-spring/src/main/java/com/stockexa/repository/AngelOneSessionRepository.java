package com.stockexa.repository;



import com.stockexa.entity.AngelOneSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AngelOneSessionRepository extends JpaRepository<AngelOneSession, Integer> {
}
