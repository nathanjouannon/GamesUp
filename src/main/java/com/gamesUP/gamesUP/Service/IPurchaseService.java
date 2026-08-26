package com.gamesUP.gamesUP.Service;

import com.gamesUP.gamesUP.Dto.Request.PurchaseRequest;
import com.gamesUP.gamesUP.entities.Purchase;
import com.gamesUP.gamesUP.entities.PurchaseStatus;
import com.gamesUP.gamesUP.entities.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

public interface IPurchaseService {
    Purchase createPurchase(PurchaseRequest request, UserDetails userDetails);
    List<Purchase> getPurchasesByUser(UserDetails userDetails);
    List<Purchase> getPurchasesByUserAdmin();
    Purchase getPurchaseById(Long purchaseId, UserDetails userDetails);
    Purchase getPurchaseByIdAdmin(Long purchaseId);
    Purchase updateStatus(Long PurchaseId, PurchaseStatus status);
}
