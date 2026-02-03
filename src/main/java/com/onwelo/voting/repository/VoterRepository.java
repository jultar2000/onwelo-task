package com.onwelo.voting.repository;

import com.onwelo.voting.exception.ResourceNotFoundException;
import com.onwelo.voting.model.Voter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VoterRepository extends JpaRepository<Voter, Long> {

    Optional<Voter> findByPesel(String pesel);

    Optional<Voter> findByEmail(String email);

    boolean existsByPesel(String pesel);

    boolean existsByEmail(String email);

    default Voter getById(Long id) {
        return findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Wyborca o ID " + id + " nie został znaleziony"));
    }

    default Voter getByPesel(String pesel) {
        return findByPesel(pesel)
                .orElseThrow(() -> new ResourceNotFoundException("Wyborca z PESEL " + pesel + " nie został znaleziony"));
    }
}
