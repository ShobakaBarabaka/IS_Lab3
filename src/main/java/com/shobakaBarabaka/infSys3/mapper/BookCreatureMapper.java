package com.shobakaBarabaka.infSys3.mapper;

import com.shobakaBarabaka.infSys3.dto.BookCreatureRequest;
import com.shobakaBarabaka.infSys3.dto.BookCreatureResponse;
import com.shobakaBarabaka.infSys3.dto.CoordinatesDto;
import com.shobakaBarabaka.infSys3.model.BookCreature;
import com.shobakaBarabaka.infSys3.model.Coordinates;
import com.shobakaBarabaka.infSys3.model.MagicCity;
import com.shobakaBarabaka.infSys3.model.Ring;
import org.springframework.stereotype.Component;

@Component
public class BookCreatureMapper {
   private final MagicCityMapper cityMapper;
   private final RingMapper ringMapper;

   public BookCreatureMapper(MagicCityMapper cityMapper, RingMapper ringMapper) {
      this.cityMapper = cityMapper;
      this.ringMapper = ringMapper;
   }

   public BookCreature toEntity(BookCreatureRequest req, MagicCity city, Ring ring) {
      BookCreature creature = new BookCreature();
      this.updateEntity(creature, req, city, ring);
      return creature;
   }

   public void updateEntity(BookCreature creature, BookCreatureRequest req, MagicCity city, Ring ring) {
      creature.setName(req.name().strip());
      Coordinates coordinates = creature.getCoordinates();
      if (coordinates == null) {
         coordinates = new Coordinates();
         creature.setCoordinates(coordinates);
      }

      coordinates.setX(req.coordinates().x());
      coordinates.setY(req.coordinates().y());
      creature.setAge(req.age());
      creature.setCreatureType(req.creatureType());
      creature.setCreatureLocation(city);
      creature.setAttackLevel(req.attackLevel());
      creature.setDefenseLevel(req.defenseLevel());
      creature.setRing(ring);
   }

   public BookCreatureResponse toResponse(BookCreature creature) {
      return new BookCreatureResponse(
         creature.getId(),
         creature.getName(),
         this.toCoordinatesDto(creature.getCoordinates()),
         creature.getCreationDate(),
         creature.getAge(),
         creature.getCreatureType(),
         this.cityMapper.toResponse(creature.getCreatureLocation()),
         creature.getAttackLevel(),
         creature.getDefenseLevel(),
         this.ringMapper.toResponse(creature.getRing()),
         creature.getVersion()
      );
   }

   private CoordinatesDto toCoordinatesDto(Coordinates c) {
      return new CoordinatesDto(c.getX(), c.getY());
   }
}
