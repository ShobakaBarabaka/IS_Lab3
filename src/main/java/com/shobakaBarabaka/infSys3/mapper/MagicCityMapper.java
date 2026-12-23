package com.shobakaBarabaka.infSys3.mapper;

import com.shobakaBarabaka.infSys3.dto.MagicCityRequest;
import com.shobakaBarabaka.infSys3.dto.MagicCityResponse;
import com.shobakaBarabaka.infSys3.model.MagicCity;
import org.springframework.stereotype.Component;

@Component
public class MagicCityMapper {
   public MagicCity toEntity(MagicCityRequest req) {
      MagicCity city = new MagicCity();
      this.updateEntity(city, req);
      return city;
   }

   public void updateEntity(MagicCity city, MagicCityRequest req) {
      city.setName(req.name().strip());
      city.setArea(req.area());
      city.setPopulation(req.population());
      city.setEstablishmentDate(req.establishmentDate());
      city.setGovernor(req.governor());
      city.setCapital(req.capital());
      city.setPopulationDensity(req.populationDensity());
   }

   public MagicCityResponse toResponse(MagicCity city) {
      return city == null
         ? null
         : new MagicCityResponse(
            city.getId(),
            city.getName(),
            city.getArea(),
            city.getPopulation(),
            city.getEstablishmentDate(),
            city.getGovernor(),
            city.getCapital(),
            city.getPopulationDensity(),
            city.getVersion()
         );
   }
}
