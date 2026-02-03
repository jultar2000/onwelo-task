package com.onwelo.voting.service;

import com.onwelo.voting.dto.VoterRequest;
import com.onwelo.voting.dto.VoterResponse;
import com.onwelo.voting.exception.DuplicateResourceException;
import com.onwelo.voting.exception.ResourceNotFoundException;
import com.onwelo.voting.mapper.VoterMapper;
import com.onwelo.voting.model.Voter;
import com.onwelo.voting.repository.VoterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class VoterService {

    private final VoterRepository voterRepository;
    private final VoterMapper voterMapper;

    @Transactional
    public VoterResponse createVoter(VoterRequest request) {
        log.info("Creating new voter with PESEL: {}", request.pesel());

        if (voterRepository.existsByPesel(request.pesel())) {
            throw new DuplicateResourceException("Wyborca z PESEL " + request.pesel() + " już istnieje");
        }

        if (voterRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Wyborca z emailem " + request.email() + " już istnieje");
        }

        Voter voter = voterMapper.toEntity(request);
        Voter savedVoter = voterRepository.save(voter);

        log.info("Voter created successfully with ID: {}", savedVoter.getId());
        return voterMapper.toResponse(savedVoter);
    }

    @Transactional(readOnly = true)
    public VoterResponse getVoterById(Long id) {
        return voterMapper.toResponse(voterRepository.getById(id));
    }

    @Transactional(readOnly = true)
    public VoterResponse getVoterByPesel(String pesel) {
        return voterMapper.toResponse(voterRepository.getByPesel(pesel));
    }

    @Transactional(readOnly = true)
    public List<VoterResponse> getAllVoters() {
        return voterRepository.findAll().stream()
                .map(voterMapper::toResponse)
                .toList();
    }

    @Transactional
    public VoterResponse blockVoter(Long id) {
        log.info("Blocking voter with ID: {}", id);
        Voter voter = voterRepository.getById(id);
        voter.setBlocked(true);
        return voterMapper.toResponse(voterRepository.save(voter));
    }

    @Transactional
    public VoterResponse unblockVoter(Long id) {
        log.info("Unblocking voter with ID: {}", id);
        Voter voter = voterRepository.getById(id);
        voter.setBlocked(false);
        return voterMapper.toResponse(voterRepository.save(voter));
    }

    @Transactional
    public void deleteVoter(Long id) {
        log.info("Deleting voter with ID: {}", id);
        if (!voterRepository.existsById(id)) {
            throw new ResourceNotFoundException("Wyborca o ID " + id + " nie został znaleziony");
        }
        voterRepository.deleteById(id);
    }
}
