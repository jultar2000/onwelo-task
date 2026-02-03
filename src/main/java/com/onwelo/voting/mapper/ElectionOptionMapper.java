package com.onwelo.voting.mapper;

import com.onwelo.voting.dto.ElectionOptionRequest;
import com.onwelo.voting.dto.ElectionOptionResponse;
import com.onwelo.voting.model.Election;
import com.onwelo.voting.model.ElectionOption;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ElectionOptionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "election", source = "election")
    @Mapping(target = "votes", ignore = true)
    @Mapping(target = "name", source = "request.name")
    @Mapping(target = "description", source = "request.description")
    ElectionOption toEntity(ElectionOptionRequest request, Election election);

    @Mapping(target = "voteCount", ignore = true)
    ElectionOptionResponse toResponse(ElectionOption option);

    @Mapping(target = "voteCount", source = "voteCount")
    ElectionOptionResponse toResponseWithVoteCount(ElectionOption option, Long voteCount);
}
