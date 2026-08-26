package com.gamesUP.gamesUP.controller;

import com.gamesUP.gamesUP.Dto.Request.PurchaseRequest;
import com.gamesUP.gamesUP.Service.IPurchaseService;
import com.gamesUP.gamesUP.entities.Purchase;
import com.gamesUP.gamesUP.entities.PurchaseStatus;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchase")
public class PurchaseController {

    @Autowired
    private IPurchaseService purchaseService;

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Purchase> createPurchase(@Valid @RequestBody PurchaseRequest request, @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(purchaseService.createPurchase(request, userDetails));
    }

    @GetMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<List<Purchase>> getPurchasesByUser(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(purchaseService.getPurchasesByUser(userDetails));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Purchase>> getPurchasesByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(purchaseService.getPurchasesByUserAdmin());
    }

    @GetMapping("/{purchaseId}")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Purchase> getPurchaseById(@PathVariable Long purchaseId, @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(purchaseService.getPurchaseById(purchaseId, userDetails));
    }

    @GetMapping("/admin/{purchaseId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Purchase> getPurchaseByIdAdmin(@PathVariable Long purchaseId) {
        return ResponseEntity.ok(purchaseService.getPurchaseByIdAdmin(purchaseId));
    }

    @PatchMapping("/{purchaseId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Purchase> updateStatus(@PathVariable Long purchaseId, @RequestParam PurchaseStatus status) {
        return ResponseEntity.ok(purchaseService.updateStatus(purchaseId, status));
    }
}
