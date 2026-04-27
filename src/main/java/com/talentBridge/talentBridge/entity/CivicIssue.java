package com.talentBridge.talentBridge.entity;

import com.talentBridge.talentBridge.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "civic_issues",
        indexes = {
                @Index(name = "idx_civic_issues_user", columnList = "user_id"),
                @Index(name = "idx_civic_issues_status", columnList = "status"),
                @Index(name = "idx_civic_issues_location", columnList = "location")
        }
)

public class CivicIssue extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 50)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @ElementCollection
    @CollectionTable(
            name = "civic_issue_images",
            joinColumns = @JoinColumn(name = "civic_issue_id")
    )
    @Column(name = "image_url")
    private List<String> imageUrls = new ArrayList<>();

    @Column(nullable = false, length = 100)
    private String location;

    @OneToOne(mappedBy="civicIssue")
    private CivicIssueAssignment assignment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.PENDING;

    public enum Status {
        PENDING,
        IN_PROGRESS,
        RESOLVED,
        REJECTED,
    }

}
