package com.gamesUP.gamesUP.controller;

import com.gamesUP.gamesUP.Dto.Request.CreateAdviceRequest;
import com.gamesUP.gamesUP.Dto.Request.UpdateAdviceRequest;
import com.gamesUP.gamesUP.Service.IAdviceService;
import com.gamesUP.gamesUP.entities.Advice;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/advice")
public class AdviceController {

    @Autowired
    private IAdviceService adviceService;

    @PostMapping()
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Advice> addAdvice(@Valid @RequestBody CreateAdviceRequest request, @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(adviceService.addAdvice(request, userDetails));
    }

    @GetMapping("/{gameId}")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<List<Advice>> getAdviceByGameId(@PathVariable Long gameId) {
        return ResponseEntity.ok(adviceService.getAdviceByGameId(gameId));
    }

    @DeleteMapping("/advice/{adviceId}")
    @PreAuthorize("hasRole('CLIENT')")
    public Boolean deleteAdvice(@PathVariable Long adviceId, @AuthenticationPrincipal UserDetails userDetails) {
        return adviceService.deleteAdvice(adviceId, userDetails);
    }

    @DeleteMapping("/{adviceId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Boolean deleteAdviceAdmin(@PathVariable Long adviceId) {
        return adviceService.deleteAdviceAdmin(adviceId);
    }

    @PatchMapping()
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Advice> updateAdvice(@Valid @RequestBody UpdateAdviceRequest request, @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(adviceService.updateAdvice(request, userDetails));
    }


}
