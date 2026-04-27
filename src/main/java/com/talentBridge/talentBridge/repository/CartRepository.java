package com.talentBridge.talentBridge.repository;

import com.talentBridge.talentBridge.entity.CartItem;
import com.talentBridge.talentBridge.entity.Service;
import com.talentBridge.talentBridge.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<CartItem, Long> {

    @Query("""
        SELECT DISTINCT c FROM CartItem c
        JOIN FETCH c.service s
        LEFT JOIN FETCH s.images
        WHERE c.user = :user
    """)
    List<CartItem> findByUserWithServiceImages(User user);

    Optional<CartItem> findByUserAndService(User user, Service service);

    void deleteByUser(User user);
}