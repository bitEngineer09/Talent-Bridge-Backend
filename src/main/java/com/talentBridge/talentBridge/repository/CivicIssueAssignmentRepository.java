package com.talentBridge.talentBridge.repository;

import com.talentBridge.talentBridge.entity.CivicIssueAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CivicIssueAssignmentRepository extends JpaRepository<CivicIssueAssignment, Long> {
    boolean existsByCivicIssueId(Long civicIssueId);
}
