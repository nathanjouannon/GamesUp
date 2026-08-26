package com.gamesUP.gamesUP.Service;

import com.gamesUP.gamesUP.Dto.Request.PurchaseItemRequest;
import com.gamesUP.gamesUP.Dto.Request.PurchaseRequest;
import com.gamesUP.gamesUP.Repository.GameRepository;
import com.gamesUP.gamesUP.Service.ServiceImpl.PurchaseServiceImpl;
import com.gamesUP.gamesUP.entities.Game;
import com.gamesUP.gamesUP.entities.Purchase;
import com.gamesUP.gamesUP.entities.PurchaseStatus;
import com.gamesUP.gamesUP.exceptions.InsufficientStockException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
public class PurchaseServiceIntegrationTest {
    @Autowired
    private PurchaseServiceImpl purchaseService;

    @Autowired
    private GameRepository gameRepository;

    // Utilisateur "test" simple : on a juste besoin d'un username correspondant
    // à un email existant dans data.sql
    private final UserDetails aliceDetails = org.springframework.security.core.userdetails.User
            .withUsername("alice.martin@mail.com")
            .password("unused")
            .authorities("ROLE_CLIENT")
            .build();

    @Test
    @Transactional // rollback auto à la fin du test, pas de pollution entre tests
    void createPurchase_withSufficientStock_shouldPersistAndDecrementRealStock() {
        // Given : Death Stranding (id=1) a 25 en stock dans data.sql
        PurchaseItemRequest item = new PurchaseItemRequest();
        item.setGameId(1L);
        item.setQuantity(3);

        PurchaseRequest request = new PurchaseRequest();
        request.setItems(List.of(item));

        // When
        Purchase result = purchaseService.createPurchase(request, aliceDetails);

        // Then
        assertThat(result.getId()).isNotNull();
        assertThat(result.getStatus()).isEqualTo(PurchaseStatus.PREPARATION);
        assertThat(result.getTotalPrice()).isEqualTo(59.99 * 3, org.assertj.core.data.Offset.offset(0.001));

        // Vérifie que le stock a bien été décrémenté EN BASE (pas juste en mémoire)
        Game gameAfter = gameRepository.findById(1L).orElseThrow();
        assertThat(gameAfter.getNbInStock()).isEqualTo(22L); // 25 - 3
    }

    @Test
    void createPuchase_withInsufficientStock_shouldRollbackAllStockChanges() {
        // Given : le 1er article est valide (stock suffisant),
        // le 2nd article dépasse largement le stock disponible
        PurchaseItemRequest validItem = new PurchaseItemRequest();
        validItem.setGameId(2L); // Super Mario Odyssey, stock = 40
        validItem.setQuantity(2);

        PurchaseItemRequest invalidItem = new PurchaseItemRequest();
        invalidItem.setGameId(1L); // Death Stranding, stock = 25
        invalidItem.setQuantity(999);

        PurchaseRequest request = new PurchaseRequest();
        request.setItems(List.of(validItem, invalidItem));

        // When / Then
        assertThatThrownBy(() -> purchaseService.createPurchase(request, aliceDetails))
                .isInstanceOf(InsufficientStockException.class);

        // LE TEST CLÉ : même si "Super Mario Odyssey" a été traité AVANT l'échec
        // sur "Death Stranding", son stock ne doit PAS avoir changé en base.
        // C'est ça que prouve le fonctionnement réel de @Transactional.
        Game marioAfter = gameRepository.findById(2L).orElseThrow();
        assertThat(marioAfter.getNbInStock()).isEqualTo(40L); // inchangé, pas 38

        Game deathStrandingAfter = gameRepository.findById(1L).orElseThrow();
        assertThat(deathStrandingAfter.getNbInStock()).isEqualTo(25L); // inchangé
    }
}
