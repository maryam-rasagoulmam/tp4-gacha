package fr.episen.gacha.Controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.RestController;

import fr.episen.gacha.api.BannersApi;
import fr.episen.gacha.model.BannerDTO;
import fr.episen.gacha.model.BannerRequestDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@RestController
public class BannersController implements BannersApi {

  @Override
  public ResponseEntity<Void> bannersBannerIdDelete(@NotNull @Min(1) Long bannerId) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'bannersBannerIdDelete'");
  }

  @Override
  public ResponseEntity<BannerDTO> bannersBannerIdGet(@NotNull @Min(1) Long bannerId) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'bannersBannerIdGet'");
  }

  @Override
  public ResponseEntity<BannerDTO> bannersBannerIdPut(@NotNull @Min(1) Long bannerId,
      @Valid BannerRequestDTO bannerRequestDTO) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'bannersBannerIdPut'");
  }

  @Override
  public ResponseEntity<List<BannerDTO>> bannersGet(@Nullable @Valid Boolean active) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'bannersGet'");
  }

  @Override
  public ResponseEntity<BannerDTO> bannersPost(@Valid BannerRequestDTO bannerRequestDTO) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'bannersPost'");
  }
}