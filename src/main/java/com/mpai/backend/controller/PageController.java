package com.mpai.backend.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import com.stripe.Stripe;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;

@Controller
public class PageController {

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @GetMapping("/login")
    public String login() { return "login"; }

    // මෙම Controller එකෙන් /dashboard ඉවත් කරන ලදී. 
    // මන්ද යත් එය DashboardController.java හි දැනටමත් පවතින බැවිනි.

    @PostMapping("/create-checkout-session")
    @ResponseBody
    public Map<String, String> createCheckoutSession(@RequestBody Map<String, Object> data) {
        Stripe.apiKey = stripeApiKey;
        Map<String, String> response = new HashMap<>();
        
        try {
            String planType = (String) data.get("planType");
            String currency = (String) data.get("currency");
            long amount = Long.parseLong(data.get("amount").toString());

            SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                // පෝර්ට් එක 8081 ලෙස නිවැරදි කරන ලදී
                .setSuccessUrl("http://localhost:8081/dashboard?success=true")
                .setCancelUrl("http://localhost:8081/login")
                .addLineItem(SessionCreateParams.LineItem.builder()
                    .setQuantity(1L)
                    .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                        .setCurrency(currency.toLowerCase())
                        .setUnitAmount(amount)
                        .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                            .setName("mpAI Pro - " + planType)
                            .build()).build()).build()).build();

            Session session = Session.create(params);
            response.put("url", session.getUrl());
        } catch (Exception e) {
            response.put("error", e.getMessage());
        }
        return response;
    }
}