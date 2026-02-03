package com.onwelo.voting.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onwelo.voting.dto.VoterRequest;
import com.onwelo.voting.dto.VoterResponse;
import com.onwelo.voting.service.VoterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VoterController.class)
class VoterControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private VoterService voterService;

    private VoterRequest voterRequest;
    private VoterResponse voterResponse;

    @BeforeEach
    void setUp() {
        voterRequest = new VoterRequest("92010112345", "Jan", "Kowalski", "jan@example.com");
        voterResponse = new VoterResponse(1L, "92010112345", "Jan", "Kowalski", "jan@example.com", false);
    }

    @Test
    @DisplayName("Should create voter")
    void shouldCreateVoter() throws Exception {
        // Given
        when(voterService.createVoter(any(VoterRequest.class))).thenReturn(voterResponse);

        // When & Then
        mockMvc.perform(post("/api/voters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(voterRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.pesel").value("92010112345"))
                .andExpect(jsonPath("$.firstName").value("Jan"));
    }

    @Test
    @DisplayName("Should return validation error for invalid PESEL")
    void shouldReturnValidationErrorForInvalidPesel() throws Exception {
        // Given
        VoterRequest invalidRequest = new VoterRequest("123", "Jan", "Kowalski", "jan@example.com"); // Invalid PESEL

        // When & Then
        mockMvc.perform(post("/api/voters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should get voter by ID")
    void shouldGetVoterById() throws Exception {
        // Given
        when(voterService.getVoterById(1L)).thenReturn(voterResponse);

        // When & Then
        mockMvc.perform(get("/api/voters/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Jan"));
    }

    @Test
    @DisplayName("Should get all voters")
    void shouldGetAllVoters() throws Exception {
        // Given
        when(voterService.getAllVoters()).thenReturn(Arrays.asList(voterResponse));

        // When & Then
        mockMvc.perform(get("/api/voters"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Jan"));
    }

    @Test
    @DisplayName("Should block voter")
    void shouldBlockVoter() throws Exception {
        // Given
        VoterResponse blockedResponse = new VoterResponse(1L, "92010112345", "Jan", "Kowalski", "jan@example.com", true);
        when(voterService.blockVoter(1L)).thenReturn(blockedResponse);

        // When & Then
        mockMvc.perform(put("/api/voters/1/block"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blocked").value(true));
    }

    @Test
    @DisplayName("Should unblock voter")
    void shouldUnblockVoter() throws Exception {
        // Given
        when(voterService.unblockVoter(1L)).thenReturn(voterResponse);

        // When & Then
        mockMvc.perform(put("/api/voters/1/unblock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blocked").value(false));
    }

    @Test
    @DisplayName("Should delete voter")
    void shouldDeleteVoter() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/voters/1"))
                .andExpect(status().isNoContent());
    }
}
