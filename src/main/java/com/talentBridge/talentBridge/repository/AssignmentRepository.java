package com.talentBridge.talentBridge.repository;

import com.talentBridge.talentBridge.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    boolean existsByBookingIdAndServiceId(Long bookingId, Long serviceId);
    List<Assignment> findByBookingId(Long bookingId);
    List<Assignment> findByTechnicianId(Long technicianId);

    @Query("""
    SELECT a FROM Assignment a
    JOIN FETCH a.booking b
    JOIN FETCH b.user
    JOIN FETCH a.service
    WHERE a.technician.id = :technicianId
""")
    List<Assignment> findByTechnicianIdWithDetails(Long technicianId);

    void deleteByBookingId(Long bookingId);
}

