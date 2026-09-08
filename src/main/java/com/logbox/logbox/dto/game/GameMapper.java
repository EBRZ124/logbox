package com.logbox.logbox.dto.game;

import com.logbox.logbox.dto.review.ReviewMapper;
import com.logbox.logbox.entity.Game;
import com.logbox.logbox.entity.GameScreenshot;
import com.logbox.logbox.entity.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GameMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    @Mapping(target = "screenshots", ignore = true)
    Game toEntity(GameRequestDTO dto);

    @Mapping(target = "averageRating", expression = "java(calculateAverage(game))")
    @Mapping(target = "starPercentage", expression = "java(calculateStarPercentage(game))")
    @Mapping(target = "reviewCount", expression = "java(game.getReviews().size())")
    @Mapping(target = "screenshotUrls", expression = "java(mapScreenshotUrls(game))")
    GameResponseDTO toResponseDTO(Game game);

    default Double calculateAverage(Game game) {
        return game.getReviews().isEmpty() ? null :
                game.getReviews().stream()
                        .mapToInt(Review::getRating)
                        .average()
                        .orElse(0.0);
    }

    default Double calculateStarPercentage(Game game) {
        Double avg = calculateAverage(game);
        return avg == null ? 0.0 : avg * 10;
    }

    default List<String> mapScreenshotUrls(Game game) {
        return game.getScreenshots().stream()
                .map(GameScreenshot::getImageUrl)
                .toList();
    }
}
