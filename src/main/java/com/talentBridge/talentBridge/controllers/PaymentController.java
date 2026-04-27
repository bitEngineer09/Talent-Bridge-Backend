package com.talentBridge.talentBridge.controllers;

import com.razorpay.Order;
import com.razorpay.RazorpayException;
import com.talentBridge.talentBridge.services.RazorpayService;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final RazorpayService razorpayService;

    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(@RequestParam int amount) throws RazorpayException {

        Order order = razorpayService.createOrder(amount);

        JSONObject response = new JSONObject();

        response.put("id", order.get("id").toString());
        response.put("amount", Integer.parseInt(order.get("amount").toString()));
        response.put("currency", order.get("currency").toString());

        return ResponseEntity.ok(response.toMap());
    }
}