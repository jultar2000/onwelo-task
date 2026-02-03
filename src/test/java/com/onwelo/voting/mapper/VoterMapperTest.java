package com.onwelo.voting.mapper;

import com.onwelo.voting.dto.VoterRequest;
import com.onwelo.voting.dto.VoterResponse;
import com.onwelo.voting.model.Voter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class VoterMapperTest {

    @Autowired
    private VoterMapper voterMapper;


    @Test
    @DisplayName("Should map VoterRequest to Voter entity")
    void shouldMapVoterRequestToEntity() {
        // Given
        VoterRequest request = new VoterRequest("92010112345", "Jan", "Kowalski", "jan@example.com");

        // When
        Voter voter = voterMapper.toEntity(request);

        // Then
        assertThat(voter).isNotNull();
        assertThat(voter.getPesel()).isEqualTo("92010112345");
        assertThat(voter.getFirstName()).isEqualTo("Jan");
        assertThat(voter.getLastName()).isEqualTo("Kowalski");
        assertThat(voter.getEmail()).isEqualTo("jan@example.com");
        assertThat(voter.getBlocked()).isFalse();
    }

    @Test
    @DisplayName("Should map Voter entity to VoterResponse")
    void shouldMapEntityToVoterResponse() {
        // Given
        Voter voter = Voter.builder()
                .id(1L)
                .pesel("92010112345")
                .firstName("Jan")
                .lastName("Kowalski")
                .email("jan@example.com")
                .blocked(false)
                .build();

        // When
        VoterResponse response = voterMapper.toResponse(voter);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.pesel()).isEqualTo("92010112345");
        assertThat(response.firstName()).isEqualTo("Jan");
        assertThat(response.lastName()).isEqualTo("Kowalski");
        assertThat(response.email()).isEqualTo("jan@example.com");
        assertThat(response.blocked()).isFalse();
    }
}
