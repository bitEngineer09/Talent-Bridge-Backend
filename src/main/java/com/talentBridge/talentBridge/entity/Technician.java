package com.talentBridge.talentBridge.entity;

import com.talentBridge.talentBridge.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "technicians",
        indexes = {
                @Index(name = "idx_technicians_specializaion", columnList = "specialization")
        }
)
public class Technician extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String specialization;

    @Column(nullable = false)
    private Boolean isAvailable = true;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
}
