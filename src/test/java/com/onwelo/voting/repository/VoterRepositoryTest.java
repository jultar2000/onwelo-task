package com.onwelo.voting.repository;

import com.onwelo.voting.model.Voter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class VoterRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private VoterRepository voterRepository;

    @Test
    @DisplayName("Should find voter by PESEL")
    void shouldFindVoterByPesel() {
        // Given
        Voter voter = Voter.builder()
                .pesel("92010112345")
                .firstName("Jan")
                .lastName("Kowalski")
                .email("jan@example.com")
                .blocked(false)
                .build();
        entityManager.persistAndFlush(voter);

        // When
        Optional<Voter> found = voterRepository.findByPesel("92010112345");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getFirstName()).isEqualTo("Jan");
    }

    @Test
    @DisplayName("Should find voter by email")
    void shouldFindVoterByEmail() {
        // Given
        Voter voter = Voter.builder()
                .pesel("92010112345")
                .firstName("Jan")
                .lastName("Kowalski")
                .email("jan@example.com")
                .blocked(false)
                .build();
        entityManager.persistAndFlush(voter);

        // When
        Optional<Voter> found = voterRepository.findByEmail("jan@example.com");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getPesel()).isEqualTo("92010112345");
    }

    @Test
    @DisplayName("Should check if PESEL exists")
    void shouldCheckIfPeselExists() {
        // Given
        Voter voter = Voter.builder()
                .pesel("92010112345")
                .firstName("Jan")
                .lastName("Kowalski")
                .email("jan@example.com")
                .blocked(false)
                .build();
        entityManager.persistAndFlush(voter);

        // When
        boolean exists = voterRepository.existsByPesel("92010112345");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should check if email exists")
    void shouldCheckIfEmailExists() {
        // Given
        Voter voter = Voter.builder()
                .pesel("92010112345")
                .firstName("Jan")
                .lastName("Kowalski")
                .email("jan@example.com")
                .blocked(false)
                .build();
        entityManager.persistAndFlush(voter);

        // When
        boolean exists = voterRepository.existsByEmail("jan@example.com");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should return false when PESEL does not exist")
    void shouldReturnFalseWhenPeselDoesNotExist() {
        // When
        boolean exists = voterRepository.existsByPesel("99999999999");

        // Then
        assertThat(exists).isFalse();
    }
}
