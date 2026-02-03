package com.onwelo.voting.mapper;

import com.onwelo.voting.dto.VoterRequest;
import com.onwelo.voting.dto.VoterResponse;
import com.onwelo.voting.model.Voter;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VoterMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "blocked", constant = "false")
    @Mapping(target = "votes", ignore = true)
    Voter toEntity(VoterRequest request);

    VoterResponse toResponse(Voter voter);
}
