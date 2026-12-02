package fr.episen.gacha.Entities.Mappers;

import fr.episen.gacha.Entities.Banner;
import fr.episen.gacha.model.BannerDTO;
import fr.episen.gacha.model.BannerSummaryDTO;
import lombok.RequiredArgsConstructor;

import java.time.Clock;

import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BannerMapper {

  @Mapping(target = "active", expression = "java(banner.isActive(clock))")
  BannerDTO toDto(Banner banner, @Context Clock clock);

  BannerSummaryDTO toSummaryDto(Banner banner);
}
