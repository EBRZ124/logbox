package com.logbox.logbox.dto.game;

import com.logbox.logbox.dto.review.ReviewMapper;
import com.logbox.logbox.entity.Game;
import com.logbox.logbox.entity.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = ReviewMapper.class)
public interface GameMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    Game toEntity(GameRequestDTO dto);

    @Mapping(target = "averageRating", expression = "java(calculateAverage(game))")
    @Mapping(target = "reviewCount", expression = "java(game.getReviews().size())")
    GameResponseDTO toResponseDTO(Game game);

    default Double calculateAverage(Game game) {
        if (game.getReviews().isEmpty()){
            return 0.0;
        } else {
            return game.getReviews().stream()
                    .mapToInt(Review::getRating)
                    .average()
                    .orElse(0.0);
        }
    }
}
