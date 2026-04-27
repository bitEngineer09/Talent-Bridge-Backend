package com.talentBridge.talentBridge.repository;

import com.talentBridge.talentBridge.entity.Booking;
import com.talentBridge.talentBridge.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUser(User user);

    @Query("""
            SELECT DISTINCT b
            FROM Booking b
            LEFT JOIN FETCH b.services
            """)
    List<Booking> findAllWithServices();
}
