package com.shobakaBarabaka.infSys3.service;

import com.shobakaBarabaka.infSys3.dto.AttackLevelGroupDto;
import com.shobakaBarabaka.infSys3.dto.BookCreatureResponse;
import com.shobakaBarabaka.infSys3.dto.ChangeEvent;
import com.shobakaBarabaka.infSys3.dto.DestroyElfCitiesResult;
import com.shobakaBarabaka.infSys3.dto.SwapRingsRequest;
import com.shobakaBarabaka.infSys3.exception.BadRequestException;
import com.shobakaBarabaka.infSys3.exception.NotFoundException;
import com.shobakaBarabaka.infSys3.mapper.BookCreatureMapper;
import com.shobakaBarabaka.infSys3.model.BookCreature;
import com.shobakaBarabaka.infSys3.model.BookCreatureType;
import com.shobakaBarabaka.infSys3.model.MagicCity;
import com.shobakaBarabaka.infSys3.model.Ring;
import com.shobakaBarabaka.infSys3.repository.BookCreatureRepository;
import com.shobakaBarabaka.infSys3.repository.MagicCityRepository;
import com.shobakaBarabaka.infSys3.repository.RingRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.Generated;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SpecialOperationsService {
   private final BookCreatureRepository creatureRepository;
   private final MagicCityRepository cityRepository;
   private final RingRepository ringRepository;
   private final BookCreatureMapper mapper;
   private final ApplicationEventPublisher events;

   @Transactional(readOnly = true)
   public List<AttackLevelGroupDto> groupByAttackLevel() {
      Map<Double, Long> groups = this.creatureRepository
         .findAllAttackLevels()
         .stream()
         .collect(Collectors.groupingBy(Function.identity(), TreeMap::new, Collectors.counting()));
      return groups.entrySet().stream().map(e -> new AttackLevelGroupDto(e.getKey(), e.getValue())).toList();
   }

   @Transactional(readOnly = true)
   public long countByRing(Long ringId) {
      if (ringId != null && this.ringRepository.existsById(ringId)) {
         return this.creatureRepository.findIdsByRingId(ringId).size();
      } else {
         throw new BadRequestException("Кольцо с id=" + ringId + " не найдено");
      }
   }

   @Transactional(readOnly = true)
   public List<BookCreatureResponse> findByNameSubstring(String substring) {
      if (substring != null && !substring.isBlank()) {
         return this.creatureRepository
            .findAll()
            .stream()
            .filter(c -> c.getName().contains(substring))
            .sorted(Comparator.comparing(BookCreature::getId))
            .map(this.mapper::toResponse)
            .toList();
      } else {
         throw new BadRequestException("Подстрока не может быть пустой");
      }
   }

   @Transactional
   public List<BookCreatureResponse> swapRings(SwapRingsRequest req) {
      Long firstId = req.firstId();
      Long secondId = req.secondId();
      if (firstId.equals(secondId)) {
         throw new BadRequestException("Нужно указать двух разных персонажей");
      }

      Long lowId = Math.min(firstId, secondId);
      Long highId = Math.max(firstId, secondId);
      BookCreature low = this.lockOrThrow(lowId);
      BookCreature high = this.lockOrThrow(highId);
      BookCreature first = firstId.equals(lowId) ? low : high;
      BookCreature second = firstId.equals(lowId) ? high : low;
      Ring tmp = first.getRing();
      first.setRing(second.getRing());
      second.setRing(tmp);
      this.events.publishEvent(new ChangeEvent("creature", "UPDATED", firstId));
      this.events.publishEvent(new ChangeEvent("creature", "UPDATED", secondId));
      creatureRepository.flush();
      return List.of(this.mapper.toResponse(first), this.mapper.toResponse(second));
   }

   @Transactional
   public DestroyElfCitiesResult destroyElfCities() {
      List<Long> cityIds = this.cityRepository.findByGovernor(BookCreatureType.ELF).stream().map(MagicCity::getId).toList();
      if (cityIds.isEmpty()) {
         return new DestroyElfCitiesResult(0, 0);
      }

      int affected = this.creatureRepository.detachFromCities(cityIds);
      this.cityRepository.deleteAllById(cityIds);
      this.events.publishEvent(new ChangeEvent("city", "DELETED", null));
      this.events.publishEvent(new ChangeEvent("creature", "UPDATED", null));
      return new DestroyElfCitiesResult(cityIds.size(), affected);
   }

   private BookCreature lockOrThrow(Long id) {
      return this.creatureRepository.findByIdForUpdate(id).orElseThrow(() -> new NotFoundException("Существо с id=" + id + " не найдено"));
   }

   @Generated
   public SpecialOperationsService(
      final BookCreatureRepository creatureRepository,
      final MagicCityRepository cityRepository,
      final RingRepository ringRepository,
      final BookCreatureMapper mapper,
      final ApplicationEventPublisher events
   ) {
      this.creatureRepository = creatureRepository;
      this.cityRepository = cityRepository;
      this.ringRepository = ringRepository;
      this.mapper = mapper;
      this.events = events;
   }
}
