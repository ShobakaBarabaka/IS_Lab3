package com.shobakaBarabaka.infSys3.repository;

import com.shobakaBarabaka.infSys3.model.BookCreature;
import com.shobakaBarabaka.infSys3.model.MagicCity;
import com.shobakaBarabaka.infSys3.model.Ring;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookCreatureRepository extends JpaRepository<BookCreature, Long>, JpaSpecificationExecutor<BookCreature> {
   @EntityGraph(attributePaths = {"creatureLocation", "ring"})
   Page<BookCreature> findAll(Specification<BookCreature> spec, Pageable pageable);

   @EntityGraph(attributePaths = {"creatureLocation", "ring"})
   Optional<BookCreature> findById(Long id);

   @EntityGraph(attributePaths = {"creatureLocation", "ring"})
   List<BookCreature> findAll();

   long countByRingId(Long ringId);

   boolean existsByRingId(Long ringId);

   boolean existsByCreatureLocationId(Long cityId);

   boolean existsByName(String name);

   boolean existsByNameAndIdNot(String name, Long id);

   @Modifying(flushAutomatically = true, clearAutomatically = true)
   @Query("update BookCreature c set c.ring = :target, c.version = c.version + 1 where c.ring.id = :sourceId")
   int replaceRing(@Param("sourceId") Long sourceId, @Param("target") Ring target);

   @Modifying(flushAutomatically = true, clearAutomatically = true)
   @Query("update BookCreature c set c.creatureLocation = :target, c.version = c.version + 1 where c.creatureLocation.id = :sourceId")
   int replaceCity(@Param("sourceId") Long sourceId, @Param("target") MagicCity target);

   @Modifying(flushAutomatically = true, clearAutomatically = true)
   @Query("update BookCreature c set c.creatureLocation = null, c.version = c.version + 1 where c.creatureLocation.id in :cityIds")
   int detachFromCities(@Param("cityIds") Collection<Long> cityIds);

   @Lock(LockModeType.PESSIMISTIC_WRITE)
   @Query("select c from BookCreature c where c.id = :id")
   Optional<BookCreature> findByIdForUpdate(@Param("id") Long id);

   @Query("select c.attackLevel from BookCreature c")
   List<Double> findAllAttackLevels();

   @Query("select c.id from BookCreature c where c.ring.id = :ringId")
   List<Long> findIdsByRingId(@Param("ringId") Long ringId);
}
