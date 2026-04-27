package com.talentBridge.talentBridge.services;

import com.talentBridge.talentBridge.dto.*;
import com.talentBridge.talentBridge.entity.*;
import com.talentBridge.talentBridge.exception.*;
import com.talentBridge.talentBridge.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CivicIssueAssignmentService {

    private final CivicIssueAssignmentRepository repo;
    private final CivicIssueRepository issueRepo;
    private final TechnicianRepository technicianRepo;

    public CivicIssueAssignmentResponse create(
            CivicIssueAssignmentRequest dto) {

        CivicIssue issue = issueRepo.findById(dto.civicIssueId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Issue not found"));

        Technician technician =
                technicianRepo.findById(dto.technicianId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Technician not found"));

        CivicIssueAssignment assignment =
                new CivicIssueAssignment();

        assignment.setCivicIssue(issue);
        assignment.setTechnician(technician);

        if (repo.existsByCivicIssueId(dto.civicIssueId())) {
            throw new DuplicateResourceException("Issue already assigned");
        }

        repo.save(assignment);

        return map(assignment);
    }

    public List<CivicIssueAssignmentResponse> getAll() {

        return repo.findAll()
                .stream()
                .map(this::map)
                .toList();
    }

    public void delete(Long id) {

        if (!repo.existsById(id))
            throw new ResourceNotFoundException(
                    "Assignment not found");

        repo.deleteById(id);
    }

    private CivicIssueAssignmentResponse map(
            CivicIssueAssignment a) {

        return new CivicIssueAssignmentResponse(
                a.getId(),
                a.getCivicIssue().getId(),
                a.getTechnician().getId(),

                a.getTechnician().getUser().getName(),
                a.getTechnician().getUser().getPhone(),

                a.getStatus(),
                a.getAssignedAt()
        );
    }
}
