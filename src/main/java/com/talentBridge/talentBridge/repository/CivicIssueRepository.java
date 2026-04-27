package com.talentBridge.talentBridge.repository;

import com.talentBridge.talentBridge.entity.CivicIssue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CivicIssueRepository
        extends JpaRepository<CivicIssue, Long> {
    @Query("SELECT ci FROM CivicIssue ci LEFT JOIN FETCH ci.imageUrls")
    List<CivicIssue> findAllWithImages();

    @Query("""
            SELECT ci FROM CivicIssue ci
            LEFT JOIN FETCH ci.imageUrls
            WHERE ci.id = :id
            """)
    Optional<CivicIssue> findByIdWithImages(Long id);
}
