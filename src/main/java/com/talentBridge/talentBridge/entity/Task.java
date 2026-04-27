package com.talentBridge.talentBridge.entity;

import com.talentBridge.talentBridge.entity.base.BaseEntity;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "tasks")
public class Task extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;

    private String status; // PENDING, IN_PROGRESS, COMPLETED

    private LocalDate deadline;

    @ManyToOne
    @JoinColumn(name = "technician_id")
    private Technician technician;
}