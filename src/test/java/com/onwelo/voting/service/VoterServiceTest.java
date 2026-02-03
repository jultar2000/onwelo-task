package com.onwelo.voting.service;

import com.onwelo.voting.dto.VoterRequest;
import com.onwelo.voting.dto.VoterResponse;
import com.onwelo.voting.exception.DuplicateResourceException;
import com.onwelo.voting.exception.ResourceNotFoundException;
import com.onwelo.voting.mapper.VoterMapper;
import com.onwelo.voting.model.Voter;
import com.onwelo.voting.repository.VoterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoterServiceTest {

    @Mock
    private VoterRepository voterRepository;

    @Mock
    private VoterMapper voterMapper;

    @InjectMocks
    private VoterService voterService;

    private Voter voter;
    private VoterRequest voterRequest;
    private VoterResponse voterResponse;

    @BeforeEach
    void setUp() {
        voter = Voter.builder()
                .id(1L)
                .pesel("92010112345")
                .firstName("Jan")
                .lastName("Kowalski")
                .email("jan@example.com")
                .blocked(false)
                .build();

        voterRequest = new VoterRequest("92010112345", "Jan", "Kowalski", "jan@example.com");

        voterResponse = new VoterResponse(1L, "92010112345", "Jan", "Kowalski", "jan@example.com", false);
    }

    @Test
    @DisplayName("Should create voter successfully")
    void shouldCreateVoter() {
        // Given
        when(voterRepository.existsByPesel(voterRequest.pesel())).thenReturn(false);
        when(voterRepository.existsByEmail(voterRequest.email())).thenReturn(false);
        when(voterMapper.toEntity(voterRequest)).thenReturn(voter);
        when(voterRepository.save(voter)).thenReturn(voter);
        when(voterMapper.toResponse(voter)).thenReturn(voterResponse);

        // When
        VoterResponse result = voterService.createVoter(voterRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.pesel()).isEqualTo("92010112345");
        assertThat(result.firstName()).isEqualTo("Jan");
        verify(voterRepository).save(voter);
    }

    @Test
    @DisplayName("Should throw exception when PESEL already exists")
    void shouldThrowExceptionWhenPeselExists() {
        // Given
        when(voterRepository.existsByPesel(voterRequest.pesel())).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> voterService.createVoter(voterRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("PESEL");

        verify(voterRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void shouldThrowExceptionWhenEmailExists() {
        // Given
        when(voterRepository.existsByPesel(voterRequest.pesel())).thenReturn(false);
        when(voterRepository.existsByEmail(voterRequest.email())).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> voterService.createVoter(voterRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("email");

        verify(voterRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should get voter by ID")
    void shouldGetVoterById() {
        // Given
        when(voterRepository.getById(1L)).thenReturn(voter);
        when(voterMapper.toResponse(voter)).thenReturn(voterResponse);

        // When
        VoterResponse result = voterService.getVoterById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should throw exception when voter not found")
    void shouldThrowExceptionWhenVoterNotFound() {
        // Given
        when(voterRepository.getById(1L)).thenThrow(new ResourceNotFoundException("Wyborca o ID 1 nie został znaleziony"));

        // When & Then
        assertThatThrownBy(() -> voterService.getVoterById(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("ID");
    }

    @Test
    @DisplayName("Should get all voters")
    void shouldGetAllVoters() {
        // Given
        Voter voter2 = Voter.builder()
                .id(2L)
                .pesel("85050567890")
                .firstName("Anna")
                .lastName("Nowak")
                .email("anna@example.com")
                .blocked(false)
                .build();

        when(voterRepository.findAll()).thenReturn(Arrays.asList(voter, voter2));
        when(voterMapper.toResponse(any(Voter.class))).thenReturn(voterResponse);

        // When
        List<VoterResponse> result = voterService.getAllVoters();

        // Then
        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("Should block voter")
    void shouldBlockVoter() {
        // Given
        when(voterRepository.getById(1L)).thenReturn(voter);
        when(voterRepository.save(voter)).thenReturn(voter);
        when(voterMapper.toResponse(voter)).thenReturn(voterResponse);

        // When
        VoterResponse result = voterService.blockVoter(1L);

        // Then
        assertThat(voter.getBlocked()).isTrue();
        verify(voterRepository).save(voter);
    }

    @Test
    @DisplayName("Should unblock voter")
    void shouldUnblockVoter() {
        // Given
        voter.setBlocked(true);
        when(voterRepository.getById(1L)).thenReturn(voter);
        when(voterRepository.save(voter)).thenReturn(voter);
        when(voterMapper.toResponse(voter)).thenReturn(voterResponse);

        // When
        VoterResponse result = voterService.unblockVoter(1L);

        // Then
        assertThat(voter.getBlocked()).isFalse();
        verify(voterRepository).save(voter);
    }

    @Test
    @DisplayName("Should delete voter")
    void shouldDeleteVoter() {
        // Given
        when(voterRepository.existsById(1L)).thenReturn(true);

        // When
        voterService.deleteVoter(1L);

        // Then
        verify(voterRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent voter")
    void shouldThrowExceptionWhenDeletingNonExistentVoter() {
        // Given
        when(voterRepository.existsById(1L)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> voterService.deleteVoter(1L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(voterRepository, never()).deleteById(any());
    }
}
