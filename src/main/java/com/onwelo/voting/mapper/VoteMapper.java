package com.onwelo.voting.mapper;

import com.onwelo.voting.dto.VoteResponse;
import com.onwelo.voting.model.Vote;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VoteMapper {

    @Mapping(target = "voterId", source = "voter.id")
    @Mapping(target = "voterName", expression = "java(vote.getVoter().getFirstName() + \" \" + vote.getVoter().getLastName())")
    @Mapping(target = "electionId", source = "election.id")
    @Mapping(target = "electionName", source = "election.name")
    @Mapping(target = "electionOptionId", source = "electionOption.id")
    @Mapping(target = "electionOptionName", source = "electionOption.name")
    VoteResponse toResponse(Vote vote);
}
