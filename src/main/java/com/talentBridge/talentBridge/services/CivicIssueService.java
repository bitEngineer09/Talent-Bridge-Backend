package com.talentBridge.talentBridge.services;

import com.talentBridge.talentBridge.dto.*;
import com.talentBridge.talentBridge.entity.*;
import com.talentBridge.talentBridge.exception.*;
import com.talentBridge.talentBridge.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CivicIssueService {

    private final CivicIssueRepository issueRepo;
    private final UserRepository userRepo;

    public CivicIssueResponse create(CivicIssueRequest dto) {

        User user = userRepo.findById(dto.userId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        CivicIssue issue = new CivicIssue();
        issue.setUser(user);
        issue.setTitle(dto.title());
        issue.setDescription(dto.description());
        issue.setImageUrls(dto.imageUrls());
        issue.setLocation(dto.location());

        issueRepo.save(issue);

        return map(issue);
    }

    public List<CivicIssueResponse> getAll() {

        return issueRepo.findAllWithImages()
                .stream()
                .map(this::map)
                .toList();
    }

    // update civic issue
    public CivicIssueResponse update(Long id, CivicIssueRequest dto) {

        CivicIssue issue = issueRepo.findByIdWithImages(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Issue not found"));

        User user = userRepo.findById(dto.userId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        issue.setUser(user);
        issue.setTitle(dto.title());
        issue.setDescription(dto.description());
        issue.setImageUrls(dto.imageUrls());
        issue.setLocation(dto.location());

        issueRepo.save(issue);

        return map(issue);
    }

    public void delete(Long id) {

        if (!issueRepo.existsById(id))
            throw new ResourceNotFoundException("Issue not found");

        issueRepo.deleteById(id);
    }

    // update status
    @Transactional
    public CivicIssueResponse updateStatus(Long id, String status) {

        CivicIssue issue = issueRepo.findByIdWithImages(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Issue not found"));

        try {
            issue.setStatus(
                    CivicIssue.Status.valueOf(status.trim().toUpperCase()));
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid issue status");
        }

        issueRepo.save(issue);

        return map(issue);
    }

    // map
    private CivicIssueResponse map(CivicIssue i) {

        Technician tech = null;

        if (i.getAssignment() != null) {
            tech = i.getAssignment().getTechnician();
        }

        return new CivicIssueResponse(
                i.getId(),
                i.getUser().getId(),
                i.getTitle(),
                i.getDescription(),
                i.getImageUrls(),
                i.getLocation(),
                i.getStatus(),
                tech != null ? tech.getUser().getName() : null,
                tech != null ? tech.getUser().getPhone() : null
        );
    }


}
