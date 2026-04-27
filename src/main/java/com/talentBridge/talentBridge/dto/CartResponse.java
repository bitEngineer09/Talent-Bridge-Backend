package com.talentBridge.talentBridge.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CartResponse {

    private Long cartItemId;
    private Long serviceId;

    private String name;
    private String description;

    private Double price;
    private String imageUrl;
    private Integer quantity;
}