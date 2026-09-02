package com.logbox.logbox.dto.review;

import com.logbox.logbox.entity.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReviewMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "game.id", target = "gameId")
    @Mapping(source = "game.title", target = "gameTitle")
    ReviewResponseDTO toResponseDTO(Review review);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true) // set in service from auth principal
    @Mapping(target = "game", ignore = true) // set in service after fetching by gameId
    @Mapping(target = "createdAt", ignore = true)
    Review toEntity(ReviewRequestDTO dto);
}
