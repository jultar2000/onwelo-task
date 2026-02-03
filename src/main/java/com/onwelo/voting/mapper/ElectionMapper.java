package com.onwelo.voting.mapper;

import com.onwelo.voting.dto.ElectionOptionResponse;
import com.onwelo.voting.dto.ElectionRequest;
import com.onwelo.voting.dto.ElectionResponse;
import com.onwelo.voting.model.Election;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", uses = {ElectionOptionMapper.class})
public interface ElectionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "votes", ignore = true)
    @Mapping(target = "options", ignore = true)
    Election toEntity(ElectionRequest request);

    ElectionResponse toResponse(Election election);

    @Mapping(target = "options", source = "enrichedOptions")
    ElectionResponse toResponseWithOptions(ElectionResponse originalResponse, List<ElectionOptionResponse> enrichedOptions);

}
