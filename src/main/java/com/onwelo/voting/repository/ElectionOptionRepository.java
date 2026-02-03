package com.onwelo.voting.repository;

import com.onwelo.voting.exception.ResourceNotFoundException;
import com.onwelo.voting.model.ElectionOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ElectionOptionRepository extends JpaRepository<ElectionOption, Long> {

    default ElectionOption getById(Long id) {
        return findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Opcja wyborcza o ID " + id + " nie została znaleziona"));
    }
}
