package com.onwelo.voting.service;

import com.onwelo.voting.dto.ElectionOptionRequest;
import com.onwelo.voting.dto.ElectionOptionResponse;
import com.onwelo.voting.dto.ElectionRequest;
import com.onwelo.voting.dto.ElectionResponse;
import com.onwelo.voting.exception.DuplicateResourceException;
import com.onwelo.voting.exception.ResourceNotFoundException;
import com.onwelo.voting.mapper.ElectionMapper;
import com.onwelo.voting.mapper.ElectionOptionMapper;
import com.onwelo.voting.model.Election;
import com.onwelo.voting.model.ElectionOption;
import com.onwelo.voting.repository.ElectionRepository;
import com.onwelo.voting.repository.VoteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class ElectionService {

    private final ElectionRepository electionRepository;
    private final ElectionMapper electionMapper;
    private final ElectionOptionMapper electionOptionMapper;
    private final VoteRepository voteRepository;

    @Transactional
    public ElectionResponse createElection(ElectionRequest request) {
        log.info("Creating new election: {}", request.name());

        if (electionRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("Wybory o nazwie " + request.name() + " już istnieją");
        }

        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException("Data zakończenia musi być po dacie rozpoczęcia");
        }

        Election election = electionMapper.toEntity(request);
        Election savedElection = electionRepository.save(election);

        if (request.options() != null && !request.options().isEmpty()) {
            Set<ElectionOption> options = mapRequestOptionsToEntities(request.options(), savedElection);
            savedElection.setOptions(options);
            savedElection = electionRepository.save(savedElection);
        }

        log.info("Election created successfully with ID: {}", savedElection.getId());
        return electionMapper.toResponse(savedElection);
    }

    @Transactional(readOnly = true)
    public ElectionResponse getElectionById(Long id) {
        return electionMapper.toResponse(electionRepository.getById(id));
    }

    @Transactional(readOnly = true)
    public List<ElectionResponse> getAllElections() {
        return electionRepository.findAll().stream()
                .map(electionMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ElectionResponse> getActiveElections() {
        return electionRepository.findByActiveTrue().stream()
                .map(electionMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ElectionResponse> getCurrentElections() {
        LocalDateTime now = LocalDateTime.now();
        return electionRepository.findByStartDateBeforeAndEndDateAfter(now, now).stream()
                .map(electionMapper::toResponse)
                .toList();
    }

    @Transactional
    public ElectionResponse updateElection(Long id, ElectionRequest request) {
        log.info("Updating election with ID: {}", id);
        Election election = electionRepository.getById(id);

        if (!election.getName().equals(request.name()) &&
                electionRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("Wybory o nazwie " + request.name() + " już istnieją");
        }

        election.setName(request.name());
        election.setDescription(request.description());
        election.setStartDate(request.startDate());
        election.setEndDate(request.endDate());

        return enrichWithVoteCounts(electionMapper.toResponse(electionRepository.save(election)));
    }

    @Transactional
    public ElectionResponse deactivateElection(Long id) {
        Election election = electionRepository.getById(id);
        election.setActive(false);
        return enrichWithVoteCounts(electionMapper.toResponse(electionRepository.save(election)));
    }

    @Transactional
    public ElectionResponse activateElection(Long id) {
        Election election = electionRepository.getById(id);
        election.setActive(true);
        return enrichWithVoteCounts(electionMapper.toResponse(electionRepository.save(election)));
    }

    @Transactional
    public ElectionOptionResponse addElectionOption(Long electionId, ElectionOptionRequest request) {
        Election election = electionRepository.getById(electionId);
        ElectionOption option = electionOptionMapper.toEntity(request, election);

        Set<ElectionOption> updatedOptions = new HashSet<>(election.getOptions());
        updatedOptions.add(option);
        election.setOptions(updatedOptions);
        electionRepository.save(election);

        Long voteCount = voteRepository.countByElectionOptionId(option.getId());
        return electionOptionMapper.toResponseWithVoteCount(option, voteCount);
    }

    @Transactional(readOnly = true)
    public List<ElectionOptionResponse> getElectionOptions(Long electionId) {
        Election election = electionRepository.getById(electionId);

        return election.getOptions().stream()
                .map(option -> {
                    Long voteCount = voteRepository.countByElectionOptionId(option.getId());
                    return electionOptionMapper.toResponseWithVoteCount(option, voteCount);
                })
                .toList();
    }

    @Transactional
    public void deleteElection(Long id) {
        if (!electionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Wybory o ID " + id + " nie zostały znalezione");
        }
        electionRepository.deleteById(id);
    }

    private ElectionResponse enrichWithVoteCounts(ElectionResponse response) {
        if (response.options() == null || response.options().isEmpty()) {
            return response;
        }
        List<ElectionOptionResponse> enrichedOptions = response.options().stream()
                .map(option -> {
                    Long voteCount = voteRepository.countByElectionOptionId(option.id());
                    return new ElectionOptionResponse(option.id(), option.name(), option.description(), voteCount);
                })
                .toList();
        return electionMapper.toResponseWithOptions(response, enrichedOptions);
    }

    private Set<ElectionOption> mapRequestOptionsToEntities(Set<ElectionOptionRequest> optionRequests, Election election) {
        Set<ElectionOption> options = new HashSet<>();
        optionRequests.forEach(optionRequest -> {
            ElectionOption option = electionOptionMapper.toEntity(optionRequest, election);
            options.add(option);
        });
        return options;
    }
}
