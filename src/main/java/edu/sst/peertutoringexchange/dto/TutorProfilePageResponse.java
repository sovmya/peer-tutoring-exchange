package edu.sst.peertutoringexchange.dto;

import java.util.List;

public record TutorProfilePageResponse(
        List<TutorProfileResponse> content,
        Integer page,
        Integer size,
        Long totalElements,
        Integer totalPages,
        Boolean first,
        Boolean last
) {
}