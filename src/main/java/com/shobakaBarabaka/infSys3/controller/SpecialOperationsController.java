package com.shobakaBarabaka.infSys3.controller;

import com.shobakaBarabaka.infSys3.dto.AttackLevelGroupDto;
import com.shobakaBarabaka.infSys3.dto.BookCreatureResponse;
import com.shobakaBarabaka.infSys3.dto.DestroyElfCitiesResult;
import com.shobakaBarabaka.infSys3.dto.SwapRingsRequest;
import com.shobakaBarabaka.infSys3.service.SpecialOperationsService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/special")
public class SpecialOperationsController {
   private final SpecialOperationsService service;

   @GetMapping("/group-by-attack-level")
   public List<AttackLevelGroupDto> groupByAttackLevel() {
      return this.service.groupByAttackLevel();
   }

   @GetMapping("/count-by-ring")
   public Map<String, Long> countByRing(@RequestParam Long ringId) {
      return Map.of("count", this.service.countByRing(ringId));
   }

   @GetMapping("/search-by-name")
   public List<BookCreatureResponse> searchByName(@RequestParam String substring) {
      return this.service.findByNameSubstring(substring);
   }

   @PostMapping("/swap-rings")
   public List<BookCreatureResponse> swapRings(@Valid @RequestBody SwapRingsRequest request) {
      return this.service.swapRings(request);
   }

   @PostMapping("/destroy-elf-cities")
   public DestroyElfCitiesResult destroyElfCities() {
      return this.service.destroyElfCities();
   }

   @Generated
   public SpecialOperationsController(final SpecialOperationsService service) {
      this.service = service;
   }
}
