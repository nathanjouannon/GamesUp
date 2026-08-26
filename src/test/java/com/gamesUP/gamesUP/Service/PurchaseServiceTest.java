package com.gamesUP.gamesUP.Service;

import com.gamesUP.gamesUP.Dto.Request.PurchaseItemRequest;
import com.gamesUP.gamesUP.Dto.Request.PurchaseRequest;
import com.gamesUP.gamesUP.Repository.GameRepository;
import com.gamesUP.gamesUP.Repository.PurchaseRepository;
import com.gamesUP.gamesUP.Repository.UserRepository;
import com.gamesUP.gamesUP.Service.ServiceImpl.PurchaseServiceImpl;
import com.gamesUP.gamesUP.entities.*;
import com.gamesUP.gamesUP.exceptions.InsufficientStockException;
import com.gamesUP.gamesUP.exceptions.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PurchaseServiceTest {
    @Mock
    private PurchaseRepository purchaseRepository;

    @Mock
    private GameRepository gameRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private PurchaseServiceImpl purchaseService;

    private User user;
    private Game game1;
    private Game game2;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("alice@mail.com");

        game1 = new Game();
        game1.setId(1L);
        game1.setName("Death Stranding");
        game1.setPrice(59.99);
        game1.setNbInStock(25L);

        game2 = new Game();
        game2.setId(2L);
        game2.setName("Super Mario Odyssey");
        game2.setPrice(49.99);
        game2.setNbInStock(40L);
    }

    // ---------- createPurchase ----------

    @Test
    void createPurchase_withSufficientStock_shouldDecrementStockAndComputeTotal() {
        // Given
        PurchaseItemRequest item1 = new PurchaseItemRequest();
        item1.setGameId(1L);
        item1.setQuantity(2);

        PurchaseItemRequest item2 = new PurchaseItemRequest();
        item2.setGameId(2L);
        item2.setQuantity(1);

        PurchaseRequest request = new PurchaseRequest();
        request.setItems(List.of(item1, item2));

        when(userDetails.getUsername()).thenReturn("alice@mail.com");
        when(userRepository.findByEmail("alice@mail.com")).thenReturn(Optional.of(user));
        when(gameRepository.findById(1L)).thenReturn(Optional.of(game1));
        when(gameRepository.findById(2L)).thenReturn(Optional.of(game2));
        when(purchaseRepository.save(any(Purchase.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Purchase result = purchaseService.createPurchase(request, userDetails);

        // Then
        // totalPrice attendu : (59.99 * 2) + (49.99 * 1) = 169.97
        assertThat(result.getTotalPrice()).isEqualTo(169.97, org.assertj.core.data.Offset.offset(0.001));
        assertThat(result.getStatus()).isEqualTo(PurchaseStatus.PREPARATION);
        assertThat(result.getPaid()).isFalse();
        assertThat(result.getArchived()).isFalse();
        assertThat(result.getUser()).isEqualTo(user);
        assertThat(result.getPurchases()).hasSize(2);

        // Vérifie que le stock a bien été décrémenté pour chaque jeu
        assertThat(game1.getNbInStock()).isEqualTo(23L); // 25 - 2
        assertThat(game2.getNbInStock()).isEqualTo(39L); // 40 - 1

        verify(gameRepository, times(1)).save(game1);
        verify(gameRepository, times(1)).save(game2);
        verify(purchaseRepository, times(1)).save(any(Purchase.class));
    }

    @Test
    void createPurchase_withInsufficientStock_shouldThrowAndNotSavePurchase() {
        // Given
        PurchaseItemRequest item1 = new PurchaseItemRequest();
        item1.setGameId(1L);
        item1.setQuantity(999); // supérieur au stock (25)

        PurchaseRequest request = new PurchaseRequest();
        request.setItems(List.of(item1));

        when(userDetails.getUsername()).thenReturn("alice@mail.com");
        when(userRepository.findByEmail("alice@mail.com")).thenReturn(Optional.of(user));
        when(gameRepository.findById(1L)).thenReturn(Optional.of(game1));

        // When / Then
        assertThatThrownBy(() -> purchaseService.createPurchase(request, userDetails))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Death Stranding");

        // Rien ne doit être persisté : ni le stock, ni l'achat
        verify(gameRepository, never()).save(any());
        verify(purchaseRepository, never()).save(any());
    }

    @Test
    void createPurchase_withOneValidAndOneInsufficientItem_shouldNotPersistAnything() {
        // Given : le premier article est valide, le second est en rupture
        PurchaseItemRequest validItem = new PurchaseItemRequest();
        validItem.setGameId(2L);
        validItem.setQuantity(1);

        PurchaseItemRequest invalidItem = new PurchaseItemRequest();
        invalidItem.setGameId(1L);
        invalidItem.setQuantity(999);

        PurchaseRequest request = new PurchaseRequest();
        request.setItems(List.of(validItem, invalidItem));

        when(userDetails.getUsername()).thenReturn("alice@mail.com");
        when(userRepository.findByEmail("alice@mail.com")).thenReturn(Optional.of(user));
        when(gameRepository.findById(2L)).thenReturn(Optional.of(game2));
        when(gameRepository.findById(1L)).thenReturn(Optional.of(game1));

        // When / Then
        assertThatThrownBy(() -> purchaseService.createPurchase(request, userDetails))
                .isInstanceOf(InsufficientStockException.class);

        // Important : même si le 1er article était valide et traité avant l'échec,
        // aucune sauvegarde ne doit avoir eu lieu (le rollback réel est garanti par
        // @Transactional en conditions réelles ; ce test vérifie qu'on ne sauvegarde
        // jamais explicitement avant la fin complète de la boucle)
        verify(purchaseRepository, never()).save(any());
    }

    @Test
    void createPurchase_withUnknownGame_shouldThrowNotFoundException() {
        // Given
        PurchaseItemRequest item = new PurchaseItemRequest();
        item.setGameId(999L);
        item.setQuantity(1);

        PurchaseRequest request = new PurchaseRequest();
        request.setItems(List.of(item));

        when(userDetails.getUsername()).thenReturn("alice@mail.com");
        when(userRepository.findByEmail("alice@mail.com")).thenReturn(Optional.of(user));
        when(gameRepository.findById(999L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> purchaseService.createPurchase(request, userDetails))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Game not found");

        verify(purchaseRepository, never()).save(any());
    }

    // ---------- getPurchaseById ----------

    @Test
    void getPurchaseById_whenOwner_shouldReturnPurchase() {
        // Given
        Purchase purchase = new Purchase();
        purchase.setId(10L);
        purchase.setUser(user);

        when(purchaseRepository.findById(10L)).thenReturn(Optional.of(purchase));
        when(userDetails.getUsername()).thenReturn("alice@mail.com");
        when(userRepository.findByEmail("alice@mail.com")).thenReturn(Optional.of(user));

        // When
        Purchase result = purchaseService.getPurchaseById(10L, userDetails);

        // Then
        assertThat(result).isEqualTo(purchase);
    }

    @Test
    void getPurchaseById_whenNotOwner_shouldThrowAccessDenied() {
        // Given
        User otherUser = new User();
        otherUser.setId(2L);

        Purchase purchase = new Purchase();
        purchase.setId(10L);
        purchase.setUser(otherUser); // appartient à un autre utilisateur

        when(purchaseRepository.findById(10L)).thenReturn(Optional.of(purchase));
        when(userDetails.getUsername()).thenReturn("alice@mail.com");
        when(userRepository.findByEmail("alice@mail.com")).thenReturn(Optional.of(user));

        // When / Then
        assertThatThrownBy(() -> purchaseService.getPurchaseById(10L, userDetails))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void getPurchaseById_whenPurchaseNotFound_shouldThrowNotFoundException() {
        when(purchaseRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> purchaseService.getPurchaseById(999L, userDetails))
                .isInstanceOf(NotFoundException.class);
    }

    // ---------- updateStatus ----------

    @Test
    void updateStatus_shouldChangeStatusAndSave() {
        // Given
        Purchase purchase = new Purchase();
        purchase.setId(10L);
        purchase.setStatus(PurchaseStatus.PREPARATION);

        when(purchaseRepository.findById(10L)).thenReturn(Optional.of(purchase));
        when(purchaseRepository.save(any(Purchase.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Purchase result = purchaseService.updateStatus(10L, PurchaseStatus.DELIVERING);

        // Then
        assertThat(result.getStatus()).isEqualTo(PurchaseStatus.DELIVERING);
        verify(purchaseRepository, times(1)).save(purchase);
    }
}
