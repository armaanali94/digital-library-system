package com.library.digitallibrarysystem.controller;

import com.library.digitallibrarysystem.entity.Purchase;
import com.library.digitallibrarysystem.service.PurchaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

    @Autowired
    private PurchaseService purchaseService;

    @PostMapping("/add")
    public Purchase makePurchase(@RequestBody Purchase purchase) {
        return purchaseService.makePurchase(purchase);
    }

    @GetMapping("/all")
    public List<Purchase> getAllPurchases() {
        return purchaseService.getAllPurchases();
    }

    @GetMapping("/user/{userId}")
    public List<Purchase> getPurchasesByUserId(@PathVariable Long userId) {
        return purchaseService.getPurchasesByUserId(userId);
    }
}