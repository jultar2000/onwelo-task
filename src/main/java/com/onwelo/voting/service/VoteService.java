package com.onwelo.voting.service;

import com.onwelo.voting.dto.VoteRequest;
import com.onwelo.voting.dto.VoteResponse;
import com.onwelo.voting.exception.ResourceNotFoundException;
import com.onwelo.voting.mapper.VoteMapper;
import com.onwelo.voting.model.Election;
import com.onwelo.voting.model.ElectionOption;
import com.onwelo.voting.model.Vote;
import com.onwelo.voting.model.Voter;
import com.onwelo.voting.repository.ElectionOptionRepository;
import com.onwelo.voting.repository.ElectionRepository;
import com.onwelo.voting.repository.VoteRepository;
import com.onwelo.voting.repository.VoterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class VoteService {

    private final VoteRepository voteRepository;
    private final VoterRepository voterRepository;
    private final ElectionRepository electionRepository;
    private final ElectionOptionRepository electionOptionRepository;
    private final VoteMapper voteMapper;
    private final VoteValidationService voteValidationService;

    @Transactional
    public VoteResponse castVote(Long electionId, VoteRequest request) {
        log.info("Processing vote for election {} from voter {}", electionId, request.voterId());

        Voter voter = voterRepository.getById(request.voterId());
        voteValidationService.validateVoter(voter);

        Election election = electionRepository.getById(electionId);
        voteValidationService.validateElection(election);
        voteValidationService.validateVoteUniqueness(request.voterId(), electionId);

        ElectionOption electionOption = electionOptionRepository.getById(request.electionOptionId());
        voteValidationService.validateElectionOption(electionOption, electionId);

        Vote vote = Vote.builder()
                .voter(voter)
                .election(election)
                .electionOption(electionOption)
                .build();

        Vote savedVote = voteRepository.save(vote);
        log.info("Vote cast successfully with ID: {}", savedVote.getId());

        return voteMapper.toResponse(savedVote);
    }

    @Transactional(readOnly = true)
    public List<VoteResponse> getVotesByElection(Long electionId) {
        if (!electionRepository.existsById(electionId)) {
            throw new ResourceNotFoundException("Wybory o ID " + electionId + " nie zostały znalezione");
        }

        return voteRepository.findByElectionId(electionId).stream()
                .map(voteMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VoteResponse> getVotesByVoter(Long voterId) {
        if (!voterRepository.existsById(voterId)) {
            throw new ResourceNotFoundException("Wyborca o ID " + voterId + " nie został znaleziony");
        }

        return voteRepository.findByVoterId(voterId).stream()
                .map(voteMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public boolean hasVoted(Long voterId, Long electionId) {
        return voteRepository.existsByVoterIdAndElectionId(voterId, electionId);
    }
}
