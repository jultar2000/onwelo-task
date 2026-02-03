package com.onwelo.voting.controller;

import com.onwelo.voting.dto.VoterRequest;
import com.onwelo.voting.dto.VoterResponse;
import com.onwelo.voting.service.VoterService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/voters")
@RequiredArgsConstructor
public class VoterController {

    private final VoterService voterService;

    @PostMapping
    public ResponseEntity<VoterResponse> createVoter(@Valid @RequestBody VoterRequest request) {
        VoterResponse response = voterService.createVoter(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Pobierz wyborcę po ID")
    public ResponseEntity<VoterResponse> getVoterById(@PathVariable Long id) {
        VoterResponse response = voterService.getVoterById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/pesel/{pesel}")
    @Operation(summary = "Pobierz wyborcę po PESEL")
    public ResponseEntity<VoterResponse> getVoterByPesel(@PathVariable String pesel) {
        VoterResponse response = voterService.getVoterByPesel(pesel);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Pobierz wszystkich wyborców")
    public ResponseEntity<List<VoterResponse>> getAllVoters() {
        List<VoterResponse> response = voterService.getAllVoters();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/block")
    @Operation(summary = "Zablokuj wyborcę")
    public ResponseEntity<VoterResponse> blockVoter(@PathVariable Long id) {
        VoterResponse response = voterService.blockVoter(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/unblock")
    @Operation(summary = "Odblokuj wyborcę")
    public ResponseEntity<VoterResponse> unblockVoter(@PathVariable Long id) {
        VoterResponse response = voterService.unblockVoter(id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Usuń wyborcę")
    public ResponseEntity<Void> deleteVoter(@PathVariable Long id) {
        voterService.deleteVoter(id);
        return ResponseEntity.noContent().build();
    }
}
