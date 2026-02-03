package com.onwelo.voting.repository;

import com.onwelo.voting.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {

    boolean existsByVoterIdAndElectionId(Long voterId, Long electionId);

    List<Vote> findByElectionId(Long electionId);

    List<Vote> findByVoterId(Long voterId);

    @Query("SELECT COUNT(v) FROM Vote v WHERE v.electionOption.id = :optionId")
    long countByElectionOptionId(Long optionId);
}
