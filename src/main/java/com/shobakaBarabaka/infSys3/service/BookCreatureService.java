package com.shobakaBarabaka.infSys3.service;

import com.shobakaBarabaka.infSys3.dto.BookCreatureFilter;
import com.shobakaBarabaka.infSys3.dto.BookCreatureRequest;
import com.shobakaBarabaka.infSys3.dto.BookCreatureResponse;
import com.shobakaBarabaka.infSys3.dto.ChangeEvent;
import com.shobakaBarabaka.infSys3.dto.PageResponse;
import com.shobakaBarabaka.infSys3.exception.BadRequestException;
import com.shobakaBarabaka.infSys3.exception.FieldErrorException;
import com.shobakaBarabaka.infSys3.exception.NotFoundException;
import com.shobakaBarabaka.infSys3.mapper.BookCreatureMapper;
import com.shobakaBarabaka.infSys3.model.BookCreature;
import com.shobakaBarabaka.infSys3.model.MagicCity;
import com.shobakaBarabaka.infSys3.model.Ring;
import com.shobakaBarabaka.infSys3.repository.BookCreatureRepository;
import com.shobakaBarabaka.infSys3.repository.MagicCityRepository;
import com.shobakaBarabaka.infSys3.repository.RingRepository;
import com.shobakaBarabaka.infSys3.specification.BookCreatureSpecification;
import java.util.Map;


import lombok.Generated;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookCreatureService {
   private static final int MAX_PAGE_SIZE = 100;
   private static final Map<String, String> SORTABLE = Map.ofEntries(
      Map.entry("id", "id"),
      Map.entry("name", "name"),
      Map.entry("coordinates.x", "coordinates.x"),
      Map.entry("coordinates.y", "coordinates.y"),
      Map.entry("creationDate", "creationDate"),
      Map.entry("age", "age"),
      Map.entry("creatureType", "creatureType"),
      Map.entry("creatureLocation", "creatureLocation.name"),
      Map.entry("attackLevel", "attackLevel"),
      Map.entry("defenseLevel", "defenseLevel"),
      Map.entry("ring", "ring.name")
   );
   private final BookCreatureRepository repository;
   private final MagicCityRepository cityRepository;
   private final RingRepository ringRepository;
   private final BookCreatureMapper mapper;
   private final ApplicationEventPublisher events;

   @Transactional(readOnly = true)
   public PageResponse<BookCreatureResponse> getAll(BookCreatureFilter filter, int page, int size, String sortBy, String direction) {
      Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), this.buildSort(sortBy, direction));
      Page<BookCreature> result = this.repository.findAll(BookCreatureSpecification.byFilter(filter), pageable);
      return PageResponse.from(result.map(this.mapper::toResponse));
   }

   @Transactional(readOnly = true)
   public BookCreatureResponse getById(Long id) {
      return this.mapper.toResponse(this.findOrThrow(id));
   }

   @Transactional(isolation = Isolation.SERIALIZABLE)
   public BookCreatureResponse create(BookCreatureRequest req) {
      ensureNameFree(req.name(), null);
      MagicCity city = findCity(req.creatureLocationId());
      Ring ring = findRing(req.ringId());

      BookCreature saved = repository.save(mapper.toEntity(req, city, ring));

      events.publishEvent(new ChangeEvent("creature", "CREATED", saved.getId()));
      return mapper.toResponse(saved);
   }

   @Transactional(isolation = Isolation.SERIALIZABLE)
   public BookCreatureResponse update(Long id, BookCreatureRequest req) {
      BookCreature creature = findOrThrow(id);
      Versions.check(req.version(), creature.getVersion());
      ensureNameFree(req.name(), id);
      MagicCity city = findCity(req.creatureLocationId());
      Ring ring = findRing(req.ringId());
      mapper.updateEntity(creature, req, city, ring);
      repository.flush();

      events.publishEvent(new ChangeEvent("creature", "UPDATED", id));
      return mapper.toResponse(creature);
   }

   @Transactional
   public void delete(Long id) {
      BookCreature creature = findOrThrow(id);
      repository.delete(creature);
      repository.flush();
      events.publishEvent(new ChangeEvent("creature", "DELETED", id));
   }

   private BookCreature findOrThrow(Long id) {
      return this.repository.findById(id).orElseThrow(() -> new NotFoundException("Существо с id=" + id + " не найдено"));
   }

   private MagicCity findCity(Long id) {
      return id == null ? null : (MagicCity)this.cityRepository.findById(id).orElseThrow(() -> new BadRequestException("Город с id=" + id + " не найден"));
   }

   private Ring findRing(Long id) {
      return id == null ? null : (Ring)this.ringRepository.findById(id).orElseThrow(() -> new BadRequestException("Кольцо с id=" + id + " не найдено"));
   }

   private Sort buildSort(String sortBy, String direction) {
      String path = sortBy != null && !sortBy.isBlank() ? SORTABLE.get(sortBy) : "id";
      if (path == null) {
         throw new BadRequestException("Сортировка по полю '" + sortBy + "' не поддерживается");
      }

      Direction dir = Direction.fromOptionalString(direction).orElse(Direction.ASC);
      Sort sort = Sort.by(dir, new String[]{path});
      return path.equals("id") ? sort : sort.and(Sort.by(Direction.ASC, new String[]{"id"}));
   }

   @Generated
   public BookCreatureService(
      final BookCreatureRepository repository,
      final MagicCityRepository cityRepository,
      final RingRepository ringRepository,
      final BookCreatureMapper mapper,
      final ApplicationEventPublisher events
   ) {
      this.repository = repository;
      this.cityRepository = cityRepository;
      this.ringRepository = ringRepository;
      this.mapper = mapper;
      this.events = events;
   }

   private void ensureNameFree(String name, Long ownId) {
      String normalized = name.strip();
      boolean taken = ownId == null
              ? repository.existsByName(normalized)
              : repository.existsByNameAndIdNot(normalized, ownId);
      if (taken) {
         throw FieldErrorException.conflict("name",
                 "Существо с именем «" + normalized + "» уже существует");
      }
   }
}
