package com.gamesUP.gamesUP.Dto.Request;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public class PurchaseRequest {
    // La liste complète du "panier" client, envoyée en une seule fois
    @NotNull(message = "Le panier ne peut pas être null")
    private List<PurchaseItemRequest> items;

    public List<PurchaseItemRequest> getItems() {
        return items;
    }

    public void setItems(List<PurchaseItemRequest> items) {
        this.items = items;
    }
}
