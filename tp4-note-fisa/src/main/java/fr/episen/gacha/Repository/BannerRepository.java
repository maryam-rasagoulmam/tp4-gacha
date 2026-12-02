package fr.episen.gacha.Repository;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.stereotype.Repository;

import fr.episen.gacha.Entities.Banner;

@Repository
@RepositoryRestResource(path = "banners", collectionResourceRel = "banners")
public interface BannerRepository extends CrudRepository<Banner, Long> {

  @Query("""
          SELECT b
          FROM Banner b
          WHERE b.enabled = true
            AND b.startsAt <= :now
            AND b.endsAt > :now
      """)
  List<Banner> findActiveBanners(@Param("now") OffsetDateTime now);
}