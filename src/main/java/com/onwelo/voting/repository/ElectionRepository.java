package com.onwelo.voting.repository;

import com.onwelo.voting.exception.ResourceNotFoundException;
import com.onwelo.voting.model.Election;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ElectionRepository extends JpaRepository<Election, Long> {

    List<Election> findByActiveTrue();

    List<Election> findByStartDateBeforeAndEndDateAfter(LocalDateTime before, LocalDateTime after);

    boolean existsByName(String name);

    default Election getById(Long id) {
        return findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Wybory o ID " + id + " nie zostały znalezione"));
    }
}
