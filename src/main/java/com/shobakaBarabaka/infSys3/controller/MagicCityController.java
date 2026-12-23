package com.shobakaBarabaka.infSys3.controller;

import com.shobakaBarabaka.infSys3.dto.MagicCityRequest;
import com.shobakaBarabaka.infSys3.dto.MagicCityResponse;
import com.shobakaBarabaka.infSys3.service.ConflictRetry;
import com.shobakaBarabaka.infSys3.service.MagicCityService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.Generated;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cities")
public class MagicCityController {
   private final MagicCityService service;
   private final ConflictRetry retry;

   @GetMapping
   public List<MagicCityResponse> getAll() {
      return this.service.getAll();
   }

   @GetMapping("/{id}")
   public MagicCityResponse getById(@PathVariable Long id) {
      return this.service.getById(id);
   }

   @PostMapping
   @ResponseStatus(HttpStatus.CREATED)
   public MagicCityResponse create(@Valid @RequestBody MagicCityRequest request) {
      return retry.run(() -> service.create(request));
   }

   @PutMapping("/{id}")
   public MagicCityResponse update(@PathVariable Long id,
                                      @Valid @RequestBody MagicCityRequest request) {
      return retry.run(() -> service.update(id, request));
   }

   @DeleteMapping("/{id}")
   @ResponseStatus(HttpStatus.NO_CONTENT)
   public void delete(@PathVariable Long id, @RequestParam(required = false) Long replaceWith) {
      this.service.delete(id, replaceWith);
   }

   @Generated
   public MagicCityController(final MagicCityService service, ConflictRetry retry) {
      this.service = service;
       this.retry = retry;
   }
}
