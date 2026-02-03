package com.onwelo.voting.service;

import com.onwelo.voting.dto.VoteRequest;
import com.onwelo.voting.dto.VoteResponse;
import com.onwelo.voting.exception.ResourceNotFoundException;
import com.onwelo.voting.exception.VotingException;
import com.onwelo.voting.mapper.VoteMapper;
import com.onwelo.voting.model.Election;
import com.onwelo.voting.model.ElectionOption;
import com.onwelo.voting.model.Vote;
import com.onwelo.voting.model.Voter;
import com.onwelo.voting.repository.ElectionOptionRepository;
import com.onwelo.voting.repository.ElectionRepository;
import com.onwelo.voting.repository.VoteRepository;
import com.onwelo.voting.repository.VoterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoteServiceTest {

    @Mock
    private VoteRepository voteRepository;

    @Mock
    private VoterRepository voterRepository;

    @Mock
    private ElectionRepository electionRepository;

    @Mock
    private ElectionOptionRepository electionOptionRepository;

    @Mock
    private VoteMapper voteMapper;

    @Mock
    private VoteValidationService voteValidationService;

    @InjectMocks
    private VoteService voteService;

    private Voter voter;
    private Election election;
    private ElectionOption electionOption;
    private Vote vote;
    private VoteRequest voteRequest;
    private VoteResponse voteResponse;

    @BeforeEach
    void setUp() {
        voter = createVoter();
        election = createElection();
        electionOption = createElectionOption(election);
        vote = createVote();
        voteRequest = createVoteRequest();
        voteResponse = createVoteResponse();
    }

    private Voter createVoter() {
        Voter v = new Voter();
        v.setId(1L);
        v.setPesel("92010112345");
        v.setFirstName("Jan");
        v.setLastName("Kowalski");
        v.setEmail("jan@example.com");
        v.setBlocked(false);
        return v;
    }

    private Election createElection() {
        Election e = new Election();
        e.setId(1L);
        e.setName("Wybory 2025");
        e.setDescription("Test");
        e.setStartDate(LocalDateTime.now().minusDays(1));
        e.setEndDate(LocalDateTime.now().plusDays(1));
        e.setActive(true);
        return e;
    }

    private ElectionOption createElectionOption(Election election) {
        ElectionOption eo = new ElectionOption();
        eo.setId(1L);
        eo.setName("Kandydat A");
        eo.setDescription("Opis");
        eo.setElection(election);
        return eo;
    }

    private Vote createVote() {
        Vote v = new Vote();
        v.setId(1L);
        v.setVoter(voter);
        v.setElection(election);
        v.setElectionOption(electionOption);
        v.setVotedAt(LocalDateTime.now());
        return v;
    }

    private VoteRequest createVoteRequest() {
        return new VoteRequest(1L, 1L);
    }

    private VoteResponse createVoteResponse() {
        return new VoteResponse(
                1L,
                1L,
                "Jan Kowalski",
                1L,
                "Wybory 2025",
                1L,
                "Kandydat A",
                LocalDateTime.now()
        );
    }

    @Test
    @DisplayName("Should cast vote successfully")
    void shouldCastVoteSuccessfully() {
        // Given
        when(voterRepository.getById(1L)).thenReturn(voter);
        when(electionRepository.getById(1L)).thenReturn(election);
        when(electionOptionRepository.getById(1L)).thenReturn(electionOption);
        when(voteRepository.save(any(Vote.class))).thenReturn(vote);
        when(voteMapper.toResponse(any(Vote.class))).thenReturn(voteResponse);

        // When
        VoteResponse result = voteService.castVote(1L, voteRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.voterId()).isEqualTo(1L);
        verify(voteRepository).save(any(Vote.class));
    }

    @Test
    @DisplayName("Should throw exception when voter not found")
    void shouldThrowExceptionWhenVoterNotFound() {
        // Given
        when(voterRepository.getById(1L)).thenThrow(new ResourceNotFoundException("Wyborca o ID 1 nie został znaleziony"));

        // When & Then
        assertThatThrownBy(() -> voteService.castVote(1L, voteRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Wyborca");

        verify(voteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when voter is blocked")
    void shouldThrowExceptionWhenVoterIsBlocked() {
        // Given
        voter.setBlocked(true);
        when(voterRepository.getById(1L)).thenReturn(voter);
        doThrow(new VotingException("Konto wyborcy zostało zablokowane i nie może oddać głosu"))
                .when(voteValidationService).validateVoter(voter);

        // When & Then
        assertThatThrownBy(() -> voteService.castVote(1L, voteRequest))
                .isInstanceOf(VotingException.class)
                .hasMessageContaining("zablokowane");

        verify(voteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when voter already voted")
    void shouldThrowExceptionWhenVoterAlreadyVoted() {
        // Given
        when(voterRepository.getById(1L)).thenReturn(voter);
        when(electionRepository.getById(1L)).thenReturn(election);
        doThrow(new VotingException("Głos w tych wyborach został już oddany"))
                .when(voteValidationService).validateVoteUniqueness(1L, 1L);

        // When & Then
        assertThatThrownBy(() -> voteService.castVote(1L, voteRequest))
                .isInstanceOf(VotingException.class)
                .hasMessageContaining("oddany");

        verify(voteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when election is not active")
    void shouldThrowExceptionWhenElectionNotActive() {
        // Given
        election.setActive(false);
        when(voterRepository.getById(1L)).thenReturn(voter);
        when(electionRepository.getById(1L)).thenReturn(election);
        doThrow(new VotingException("Te wybory nie są już aktywne"))
                .when(voteValidationService).validateElection(election);

        // When & Then
        assertThatThrownBy(() -> voteService.castVote(1L, voteRequest))
                .isInstanceOf(VotingException.class)
                .hasMessageContaining("aktywne");

        verify(voteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when election not started")
    void shouldThrowExceptionWhenElectionNotStarted() {
        // Given
        election.setStartDate(LocalDateTime.now().plusDays(1));
        when(voterRepository.getById(1L)).thenReturn(voter);
        when(electionRepository.getById(1L)).thenReturn(election);
        doThrow(new VotingException("Te wybory jeszcze się nie rozpoczęły"))
                .when(voteValidationService).validateElection(election);

        // When & Then
        assertThatThrownBy(() -> voteService.castVote(1L, voteRequest))
                .isInstanceOf(VotingException.class)
                .hasMessageContaining("rozpoczęły");

        verify(voteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when election ended")
    void shouldThrowExceptionWhenElectionEnded() {
        // Given
        election.setEndDate(LocalDateTime.now().minusDays(1));
        when(voterRepository.getById(1L)).thenReturn(voter);
        when(electionRepository.getById(1L)).thenReturn(election);
        doThrow(new VotingException("Te wybory już się zakończyły"))
                .when(voteValidationService).validateElection(election);

        // When & Then
        assertThatThrownBy(() -> voteService.castVote(1L, voteRequest))
                .isInstanceOf(VotingException.class)
                .hasMessageContaining("zakończyły");

        verify(voteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when option not belongs to election")
    void shouldThrowExceptionWhenOptionNotBelongsToElection() {
        // Given
        Election otherElection = new Election();
        otherElection.setId(2L);
        electionOption.setElection(otherElection);

        when(voterRepository.getById(1L)).thenReturn(voter);
        when(electionRepository.getById(1L)).thenReturn(election);
        when(electionOptionRepository.getById(1L)).thenReturn(electionOption);
        doThrow(new VotingException("Wybrana opcja nie należy do tych wyborów"))
                .when(voteValidationService).validateElectionOption(electionOption, 1L);

        // When & Then
        assertThatThrownBy(() -> voteService.castVote(1L, voteRequest))
                .isInstanceOf(VotingException.class)
                .hasMessageContaining("należy");

        verify(voteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should check if voter has voted")
    void shouldCheckIfVoterHasVoted() {
        // Given
        when(voteRepository.existsByVoterIdAndElectionId(1L, 1L)).thenReturn(true);

        // When
        boolean result = voteService.hasVoted(1L, 1L);

        // Then
        assertThat(result).isTrue();
    }
}
