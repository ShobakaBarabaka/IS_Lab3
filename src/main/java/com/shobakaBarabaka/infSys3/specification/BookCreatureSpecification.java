package com.shobakaBarabaka.infSys3.specification;

import com.shobakaBarabaka.infSys3.dto.BookCreatureFilter;
import com.shobakaBarabaka.infSys3.model.BookCreature;
import com.shobakaBarabaka.infSys3.model.BookCreatureType;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class BookCreatureSpecification {
   private BookCreatureSpecification() {
   }

   public static Specification<BookCreature> byFilter(BookCreatureFilter filter) {
      List<Specification<BookCreature>> specs = new ArrayList<>();
      if (filter != null) {
         if (StringUtils.hasText(filter.name())) {
            specs.add(nameEquals(filter.name()));
         }

         if (filter.creatureType() != null) {
            specs.add(typeEquals(filter.creatureType()));
         }

         if (StringUtils.hasText(filter.creatureLocationName())) {
            specs.add(cityNameEquals(filter.creatureLocationName()));
         }

         if (StringUtils.hasText(filter.ringName())) {
            specs.add(ringNameEquals(filter.ringName()));
         }
      }

      return Specification.allOf(specs);
   }

   private static Specification<BookCreature> nameEquals(String name) {
      return (root, query, cb) -> cb.equal(root.get("name"), name);
   }

   private static Specification<BookCreature> typeEquals(BookCreatureType type) {
      return (root, query, cb) -> cb.equal(root.get("creatureType"), type);
   }

   private static Specification<BookCreature> cityNameEquals(String cityName) {
      return (root, query, cb) -> cb.equal(root.join("creatureLocation").get("name"), cityName);
   }

   private static Specification<BookCreature> ringNameEquals(String ringName) {
      return (root, query, cb) -> cb.equal(root.join("ring").get("name"), ringName);
   }
}
