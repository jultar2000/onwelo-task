package com.onwelo.voting.service;

import com.onwelo.voting.exception.VotingException;
import com.onwelo.voting.model.Election;
import com.onwelo.voting.model.ElectionOption;
import com.onwelo.voting.model.Voter;
import com.onwelo.voting.repository.VoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class VoteValidationService {

    private final VoteRepository voteRepository;

    public void validateVoter(Voter voter) {
        if (voter.getBlocked()) {
            throw new VotingException("Konto wyborcy zostało zablokowane i nie może oddać głosu");
        }
    }

    public void validateElection(Election election) {
        if (!election.getActive()) {
            throw new VotingException("Te wybory nie są już aktywne");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(election.getStartDate())) {
            throw new VotingException("Te wybory jeszcze się nie rozpoczęły");
        }
        if (now.isAfter(election.getEndDate())) {
            throw new VotingException("Te wybory już się zakończyły");
        }
    }

    @Transactional(readOnly = true)
    public void validateVoteUniqueness(Long voterId, Long electionId) {
        if (voteRepository.existsByVoterIdAndElectionId(voterId, electionId)) {
            throw new VotingException("Głos w tych wyborach został już oddany");
        }
    }

    public void validateElectionOption(ElectionOption electionOption, Long electionId) {
        if (!electionOption.getElection().getId().equals(electionId)) {
            throw new VotingException("Wybrana opcja nie należy do tych wyborów");
        }
    }
}
