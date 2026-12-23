package com.shobakaBarabaka.infSys3.repository;

import com.shobakaBarabaka.infSys3.model.BookCreatureType;
import com.shobakaBarabaka.infSys3.model.MagicCity;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MagicCityRepository extends JpaRepository<MagicCity, Long> {
   List<MagicCity> findByGovernor(BookCreatureType governor);
   boolean existsByName(String name);

   boolean existsByNameAndIdNot(String name, Long id);

   Optional<MagicCity> findFirstByName(String name);
}
