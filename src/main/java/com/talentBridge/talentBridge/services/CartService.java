package com.talentBridge.talentBridge.services;

import com.talentBridge.talentBridge.dto.CartResponse;
import com.talentBridge.talentBridge.entity.CartItem;
import com.talentBridge.talentBridge.entity.Service;
import com.talentBridge.talentBridge.entity.User;
import com.talentBridge.talentBridge.repository.CartRepository;
import com.talentBridge.talentBridge.repository.ServiceRepository;
import com.talentBridge.talentBridge.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ServiceRepository serviceRepository;
    private final UserRepository userRepository;

    // ADD TO CART
    public void addToCart(Long serviceId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Service service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new RuntimeException("Service not found"));

        Optional<CartItem> existingItem =
                cartRepository.findByUserAndService(user, service);

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + 1);
            cartRepository.save(item);
        } else {
            CartItem newItem = CartItem.builder()
                    .user(user)
                    .service(service)
                    .quantity(1)
                    .build();

            cartRepository.save(newItem);
        }
    }

    // GET CART ITEMS
    public List<CartResponse> getUserCart(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return cartRepository.findByUserWithServiceImages(user)
                .stream()
                .map(item -> CartResponse.builder()
                        .cartItemId(item.getId())
                        .serviceId(item.getService().getId())
                        .name(item.getService().getName())
                        .description(item.getService().getDescription())
                        .price(item.getService().getPrice())
                        .imageUrl(
                                item.getService().getImages() != null &&
                                        !item.getService().getImages().isEmpty()
                                        ? item.getService().getImages()
                                        .stream()
                                        .findFirst()
                                        .map(img -> img.getImageUrl())
                                        .orElse(null)
                                        : null
                        )
                        .quantity(item.getQuantity())
                        .build()
                )
                .toList();
    }

    // DELETE FROM CART
    public void removeFromCart(Long cartItemId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        CartItem cartItem = cartRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (!cartItem.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized action");
        }

        cartRepository.delete(cartItem);
    }
}