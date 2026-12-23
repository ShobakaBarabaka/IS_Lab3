package com.shobakaBarabaka.infSys3.service;

import com.shobakaBarabaka.infSys3.dto.ChangeEvent;
import com.shobakaBarabaka.infSys3.dto.MagicCityRequest;
import com.shobakaBarabaka.infSys3.dto.MagicCityResponse;
import com.shobakaBarabaka.infSys3.exception.BadRequestException;
import com.shobakaBarabaka.infSys3.exception.ConflictException;
import com.shobakaBarabaka.infSys3.exception.FieldErrorException;
import com.shobakaBarabaka.infSys3.exception.NotFoundException;
import com.shobakaBarabaka.infSys3.mapper.MagicCityMapper;
import com.shobakaBarabaka.infSys3.model.MagicCity;
import com.shobakaBarabaka.infSys3.repository.BookCreatureRepository;
import com.shobakaBarabaka.infSys3.repository.MagicCityRepository;
import java.util.List;
import lombok.Generated;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MagicCityService {
   private final MagicCityRepository cityRepository;
   private final BookCreatureRepository creatureRepository;
   private final MagicCityMapper mapper;
   private final ApplicationEventPublisher events;

   @Transactional(readOnly = true)
   public List<MagicCityResponse> getAll() {
      return this.cityRepository.findAll(Sort.by(new String[]{"id"})).stream().map(this.mapper::toResponse).toList();
   }

   @Transactional(readOnly = true)
   public MagicCityResponse getById(Long id) {
      return this.mapper.toResponse(this.findOrThrow(id));
   }

   @Transactional(isolation = Isolation.SERIALIZABLE)
   public MagicCityResponse create(MagicCityRequest req) {
      ensureNameFree(req.name(), null);
      MagicCity saved = cityRepository.save(mapper.toEntity(req));
      events.publishEvent(new ChangeEvent("city", "CREATED", saved.getId()));
      return mapper.toResponse(saved);
   }

   @Transactional(isolation = Isolation.SERIALIZABLE)
   public MagicCityResponse update(Long id, MagicCityRequest req) {
      MagicCity city = findOrThrow(id);
      Versions.check(req.version(), city.getVersion());
      ensureNameFree(req.name(), id);
      mapper.updateEntity(city, req);
      cityRepository.flush();

      events.publishEvent(new ChangeEvent("city", "UPDATED", id));
      events.publishEvent(new ChangeEvent("creature", "UPDATED", null));
      return mapper.toResponse(city);
   }

   @Transactional
   public void delete(Long id, Long replaceWithId) {
      MagicCity city = this.findOrThrow(id);
      if (this.creatureRepository.existsByCreatureLocationId(id)) {
         if (replaceWithId == null) {
            throw new ConflictException("В городе с id=" + id + " есть существа. Укажите город для замены (replaceWith)");
         }

         if (replaceWithId.equals(id)) {
            throw new BadRequestException("Нельзя заменить город на самого себя");
         }

         MagicCity replacement = (MagicCity)this.cityRepository
            .findById(replaceWithId)
            .orElseThrow(() -> new BadRequestException("Город для замены с id=" + replaceWithId + " не найден"));
         this.creatureRepository.replaceCity(id, replacement);
         this.events.publishEvent(new ChangeEvent("creature", "UPDATED", null));
      }

      this.cityRepository.delete(city);
      this.events.publishEvent(new ChangeEvent("city", "DELETED", id));
   }

   private MagicCity findOrThrow(Long id) {
      return (MagicCity)this.cityRepository.findById(id).orElseThrow(() -> new NotFoundException("Город с id=" + id + " не найден"));
   }

   @Generated
   public MagicCityService(
      final MagicCityRepository cityRepository,
      final BookCreatureRepository creatureRepository,
      final MagicCityMapper mapper,
      final ApplicationEventPublisher events
   ) {
      this.cityRepository = cityRepository;
      this.creatureRepository = creatureRepository;
      this.mapper = mapper;
      this.events = events;
   }

   private void ensureNameFree(String name, Long ownId) {
      String normalized = name.strip();
      boolean taken = ownId == null
              ? cityRepository.existsByName(normalized)
              : cityRepository.existsByNameAndIdNot(normalized, ownId);
      if (taken) {
         throw FieldErrorException.conflict("name",
                 "Город с названием «" + normalized + "» уже существует");
      }
   }
}
