package com.gamesUP.gamesUP.Service.ServiceImpl;

import com.gamesUP.gamesUP.Dto.Request.PurchaseItemRequest;
import com.gamesUP.gamesUP.Dto.Request.PurchaseRequest;
import com.gamesUP.gamesUP.Repository.GameRepository;
import com.gamesUP.gamesUP.Repository.PurchaseRepository;
import com.gamesUP.gamesUP.Repository.UserRepository;
import com.gamesUP.gamesUP.Service.IPurchaseService;
import com.gamesUP.gamesUP.entities.*;
import com.gamesUP.gamesUP.exceptions.InsufficientStockException;
import com.gamesUP.gamesUP.exceptions.NotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Service
public class PurchaseServiceImpl implements IPurchaseService {
    private final PurchaseRepository purchaseRepository;
    private final GameRepository gameRepository;
    private final UserRepository userRepository;

    public PurchaseServiceImpl(PurchaseRepository purchaseRepository, GameRepository gameRepository, UserRepository userRepository) {
        this.purchaseRepository = purchaseRepository;
        this.gameRepository = gameRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    // WARN: Ne gère pas les "Race condition"
    public Purchase createPurchase(PurchaseRequest request, UserDetails userDetails) {
        User user = getUserFromUserDetails(userDetails);

        List<PurchaseItem> items = new ArrayList<>();
        double totalPrice = 0.0;

        for (PurchaseItemRequest itemRequest : request.getItems()) {
            Game game = gameRepository.findById(itemRequest.getGameId())
                    .orElseThrow(() -> new NotFoundException("Game not found with id: " + itemRequest.getGameId()));

            if (game.getNbInStock() < itemRequest.getQuantity()) {
                throw new InsufficientStockException(
                        "Stock insuffisant pour le jeu '" + game.getName() + "' (id: " + game.getId()
                                + "), disponible: " + game.getNbInStock() + ", demandé: " + itemRequest.getQuantity());
            }

            // Prix figé au moment de l'achat (historique)
            double unitPrice = game.getPrice();

            game.setNbInStock(game.getNbInStock() - itemRequest.getQuantity());
            gameRepository.save(game);

            PurchaseItem purchaseItem = new PurchaseItem();
            purchaseItem.setGame(game);
            purchaseItem.setQuantity(itemRequest.getQuantity());
            purchaseItem.setUnitPrice(unitPrice);

            items.add(purchaseItem);
            totalPrice += unitPrice * itemRequest.getQuantity();
        }

        Purchase purchase = new Purchase();
        purchase.setDate(LocalDate.now());
        purchase.setStatus(PurchaseStatus.PREPARATION);
        purchase.setPaid(false);
        purchase.setArchived(false);
        purchase.setUser(user);
        purchase.setTotalPrice(totalPrice);
        purchase.setPurchases(items);

        // Lien bidirectionnel nécessaire pour que cascade persiste correctement chaque item
        for (PurchaseItem item : items) {
            item.setPurchase(purchase);
        }

        return purchaseRepository.save(purchase);
    }

    @Override
    public List<Purchase> getPurchasesByUser(UserDetails userDetails) {
        User user = getUserFromUserDetails(userDetails);
        Optional<List<Purchase>> purchases = purchaseRepository.findByUserId(user.getId());
        return purchases.orElseThrow(() -> new NotFoundException("No purchases found for this user"));
    }

    @Override
    public List<Purchase> getPurchasesByUserAdmin() {
        return purchaseRepository.findAll();
    }

    @Override
    public Purchase getPurchaseById(Long purchaseId, UserDetails userDetails) {
        Purchase purchase = purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new NotFoundException("Purchase not found with id: " + purchaseId));

        User user = getUserFromUserDetails(userDetails);

        if (!purchase.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You are not allowed to view this purchase");
        }

        return purchase;
    }

    @Override
    public Purchase getPurchaseByIdAdmin(Long purchaseId) {
        return purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new NotFoundException("Purchase not found with id: " + purchaseId));
    }

    @Override
    public Purchase updateStatus(Long purchaseId, PurchaseStatus status) {
        Purchase purchase = purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new NotFoundException("Purchase not found with id: " + purchaseId));

        purchase.setStatus(status);
        return purchaseRepository.save(purchase);
    }

    private User getUserFromUserDetails(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new NotFoundException("Authenticated user not found"));
    }
}
