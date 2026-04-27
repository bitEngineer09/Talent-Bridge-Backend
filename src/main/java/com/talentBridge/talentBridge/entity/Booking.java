package com.talentBridge.talentBridge.entity;


import com.talentBridge.talentBridge.entity.base.BaseEntity;
import com.talentBridge.talentBridge.model.BookingStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "bookings",
        indexes = {
                @Index(name = "idx_bookings_user", columnList = "user_id"),
                @Index(name = "idx_bookings_status", columnList = "booking_status")
        }
)
public class Booking extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String address;
    private String notes;

    private String paymentMethod;

    @Column(name = "booking_status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private BookingStatus bookingStatus = BookingStatus.PENDING;

    @Column(nullable = false)
    private LocalDateTime bookingDate;

    @ManyToMany(cascade = CascadeType.PERSIST)
    @JoinTable(
            name = "booking_services",
            joinColumns = @JoinColumn(name = "booking_id"),
            inverseJoinColumns = @JoinColumn(name = "service_id")
    )
    private List<Service> services = new ArrayList<>();

    @PrePersist
    void setBookingDate() {
        bookingDate = LocalDateTime.now();
    }

}
