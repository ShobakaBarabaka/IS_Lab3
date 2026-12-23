package com.shobakaBarabaka.infSys3.service;

import com.shobakaBarabaka.infSys3.dto.ChangeEvent;
import com.shobakaBarabaka.infSys3.dto.RingRequest;
import com.shobakaBarabaka.infSys3.dto.RingResponse;
import com.shobakaBarabaka.infSys3.exception.BadRequestException;
import com.shobakaBarabaka.infSys3.exception.ConflictException;
import com.shobakaBarabaka.infSys3.exception.FieldErrorException;
import com.shobakaBarabaka.infSys3.exception.NotFoundException;
import com.shobakaBarabaka.infSys3.mapper.RingMapper;
import com.shobakaBarabaka.infSys3.model.Ring;
import com.shobakaBarabaka.infSys3.repository.BookCreatureRepository;
import com.shobakaBarabaka.infSys3.repository.RingRepository;
import java.util.List;
import lombok.Generated;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RingService {
   private final RingRepository ringRepository;
   private final BookCreatureRepository creatureRepository;
   private final RingMapper mapper;
   private final ApplicationEventPublisher events;

   @Transactional(readOnly = true)
   public List<RingResponse> getAll() {
      return this.ringRepository.findAll(Sort.by(new String[]{"id"})).stream().map(this.mapper::toResponse).toList();
   }

   @Transactional(readOnly = true)
   public RingResponse getById(Long id) {
      return this.mapper.toResponse(this.findOrThrow(id));
   }

   @Transactional(isolation = Isolation.SERIALIZABLE)
   public RingResponse create(RingRequest req) {
      ensureNameFree(req.name(), null);
      Ring saved = ringRepository.save(mapper.toEntity(req));
      events.publishEvent(new ChangeEvent("ring", "CREATED", saved.getId()));
      return mapper.toResponse(saved);
   }

   @Transactional(isolation = Isolation.SERIALIZABLE)
   public RingResponse update(Long id, RingRequest req) {
      Ring ring = findOrThrow(id);
      Versions.check(req.version(), ring.getVersion());
      ensureNameFree(req.name(), id);
      mapper.updateEntity(ring, req);
      ringRepository.flush();

      events.publishEvent(new ChangeEvent("ring", "UPDATED", id));
      events.publishEvent(new ChangeEvent("creature", "UPDATED", null));
      return mapper.toResponse(ring);
   }

   @Transactional
   public void delete(Long id, Long replaceWithId) {
      Ring ring = this.findOrThrow(id);
      if (this.creatureRepository.existsByRingId(id)) {
         if (replaceWithId == null) {
            throw new ConflictException("Кольцо с id=" + id + " есть у существ. Укажите кольцо для замены (replaceWith)");
         }

         if (replaceWithId.equals(id)) {
            throw new BadRequestException("Нельзя заменить кольцо на само себя");
         }

         Ring replacement = (Ring)this.ringRepository
            .findById(replaceWithId)
            .orElseThrow(() -> new BadRequestException("Кольцо для замены с id=" + replaceWithId + " не найдено"));
         this.creatureRepository.replaceRing(id, replacement);
         this.events.publishEvent(new ChangeEvent("creature", "UPDATED", null));
      }

      this.ringRepository.delete(ring);
      this.events.publishEvent(new ChangeEvent("ring", "DELETED", id));
   }

   private Ring findOrThrow(Long id) {
      return (Ring)this.ringRepository.findById(id).orElseThrow(() -> new NotFoundException("Кольцо с id=" + id + " не найдено"));
   }

   @Generated
   public RingService(
      final RingRepository ringRepository, final BookCreatureRepository creatureRepository, final RingMapper mapper, final ApplicationEventPublisher events
   ) {
      this.ringRepository = ringRepository;
      this.creatureRepository = creatureRepository;
      this.mapper = mapper;
      this.events = events;
   }

   private void ensureNameFree(String name, Long ownId) {
      String normalized = name.strip();
      boolean taken = ownId == null
              ? ringRepository.existsByName(normalized)
              : ringRepository.existsByNameAndIdNot(normalized, ownId);
      if (taken) {
         throw FieldErrorException.conflict("name",
                 "Кольцо с названием «" + normalized + "» уже существует");
      }
   }
}
