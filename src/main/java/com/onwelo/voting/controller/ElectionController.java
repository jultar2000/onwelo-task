package com.onwelo.voting.controller;

import com.onwelo.voting.dto.ElectionOptionRequest;
import com.onwelo.voting.dto.ElectionOptionResponse;
import com.onwelo.voting.dto.ElectionRequest;
import com.onwelo.voting.dto.ElectionResponse;
import com.onwelo.voting.service.ElectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/elections")
@RequiredArgsConstructor
@Tag(name = "Elections", description = "Zarządzanie wyborami")
public class ElectionController {

    private final ElectionService electionService;

    @PostMapping
    @Operation(summary = "Utwórz wybory", description = "Tworzy nowe wybory z opcjami wyborczymi")
    public ResponseEntity<ElectionResponse> createElection(@Valid @RequestBody ElectionRequest request) {
        ElectionResponse response = electionService.createElection(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Pobierz wybory po ID")
    public ResponseEntity<ElectionResponse> getElectionById(@PathVariable Long id) {
        ElectionResponse response = electionService.getElectionById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Pobierz wszystkie wybory")
    public ResponseEntity<List<ElectionResponse>> getAllElections() {
        List<ElectionResponse> response = electionService.getAllElections();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    @Operation(summary = "Pobierz aktywne wybory")
    public ResponseEntity<List<ElectionResponse>> getActiveElections() {
        List<ElectionResponse> response = electionService.getActiveElections();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/current")
    @Operation(summary = "Pobierz trwające wybory", description = "Zwraca wybory które aktualnie trwają (między startDate a endDate)")
    public ResponseEntity<List<ElectionResponse>> getCurrentElections() {
        List<ElectionResponse> response = electionService.getCurrentElections();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Aktualizuj wybory")
    public ResponseEntity<ElectionResponse> updateElection(
            @PathVariable Long id,
            @Valid @RequestBody ElectionRequest request) {
        ElectionResponse response = electionService.updateElection(id, request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/deactivate")
    @Operation(summary = "Dezaktywuj wybory")
    public ResponseEntity<ElectionResponse> deactivateElection(@PathVariable Long id) {
        ElectionResponse response = electionService.deactivateElection(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/activate")
    @Operation(summary = "Aktywuj wybory")
    public ResponseEntity<ElectionResponse> activateElection(@PathVariable Long id) {
        ElectionResponse response = electionService.activateElection(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/options")
    @Operation(summary = "Dodaj opcję wyborczą", description = "Dodaje nowego kandydata do istniejących wyborów")
    public ResponseEntity<ElectionOptionResponse> addElectionOption(
            @PathVariable Long id,
            @Valid @RequestBody ElectionOptionRequest request) {
        ElectionOptionResponse response = electionService.addElectionOption(id, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}/options")
    @Operation(summary = "Pobierz opcje wyborcze", description = "Zwraca listę kandydatów w wyborach")
    public ResponseEntity<List<ElectionOptionResponse>> getElectionOptions(@PathVariable Long id) {
        List<ElectionOptionResponse> response = electionService.getElectionOptions(id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Usuń wybory")
    public ResponseEntity<Void> deleteElection(@PathVariable Long id) {
        electionService.deleteElection(id);
        return ResponseEntity.noContent().build();
    }
}

