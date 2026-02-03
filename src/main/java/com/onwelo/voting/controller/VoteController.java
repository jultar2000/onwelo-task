package com.onwelo.voting.controller;

import com.onwelo.voting.dto.VoteRequest;
import com.onwelo.voting.dto.VoteResponse;
import com.onwelo.voting.service.VoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/votes")
@RequiredArgsConstructor
@Tag(name = "Votes", description = "Głosowanie i wyniki")
public class VoteController {

    private final VoteService voteService;

    @PostMapping("/elections/{electionId}")
    @Operation(summary = "Oddaj głos", description = "Oddaj głos w wyborach na wybraną opcję")
    public ResponseEntity<VoteResponse> castVote(
            @PathVariable Long electionId,
            @Valid @RequestBody VoteRequest request) {
        VoteResponse response = voteService.castVote(electionId, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/elections/{electionId}")
    @Operation(summary = "Pobierz wyniki wyborów", description = "Zwraca wszystkie głosy oddane w wyborach")
    public ResponseEntity<List<VoteResponse>> getVotesByElection(@PathVariable Long electionId) {
        List<VoteResponse> response = voteService.getVotesByElection(electionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/voters/{voterId}")
    @Operation(summary = "Pobierz głosy wyborcy", description = "Zwraca wszystkie głosy oddane przez wyborcę")
    public ResponseEntity<List<VoteResponse>> getVotesByVoter(@PathVariable Long voterId) {
        List<VoteResponse> response = voteService.getVotesByVoter(voterId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check")
    @Operation(summary = "Sprawdź czy wyborca głosował", description = "Sprawdza czy wyborca oddał głos w konkretnych wyborach")
    public ResponseEntity<Boolean> hasVoted(
            @RequestParam Long voterId,
            @RequestParam Long electionId) {
        boolean hasVoted = voteService.hasVoted(voterId, electionId);
        return ResponseEntity.ok(hasVoted);
    }
}
