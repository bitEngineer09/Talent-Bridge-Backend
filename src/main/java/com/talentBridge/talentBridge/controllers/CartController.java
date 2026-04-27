package com.talentBridge.talentBridge.controllers;

import com.talentBridge.talentBridge.dto.CartResponse;
import com.talentBridge.talentBridge.services.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // ADD
    @PostMapping("/{serviceId}")
    public ResponseEntity<?> addToCart(
            @PathVariable Long serviceId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        cartService.addToCart(serviceId, userDetails.getUsername());
        return ResponseEntity.ok("Added to cart");
    }

    // GET CART ITEMS
    @GetMapping
    public ResponseEntity<List<CartResponse>> getCart(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                cartService.getUserCart(userDetails.getUsername())
        );
    }

    // DELETE
    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<?> removeFromCart(
            @PathVariable Long cartItemId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        cartService.removeFromCart(cartItemId, userDetails.getUsername());
        return ResponseEntity.ok("Removed from cart");
    }
}