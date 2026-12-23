package com.shobakaBarabaka.infSys3.controller;

import com.shobakaBarabaka.infSys3.dto.BookCreatureFilter;
import com.shobakaBarabaka.infSys3.dto.BookCreatureRequest;
import com.shobakaBarabaka.infSys3.dto.BookCreatureResponse;
import com.shobakaBarabaka.infSys3.dto.PageResponse;
import com.shobakaBarabaka.infSys3.model.BookCreatureType;
import com.shobakaBarabaka.infSys3.service.BookCreatureService;
import com.shobakaBarabaka.infSys3.service.ConflictRetry;
import jakarta.validation.Valid;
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
@RequestMapping("/api/creatures")
public class BookCreatureController {
   private final BookCreatureService service;
   private final ConflictRetry retry;

   @GetMapping
   public PageResponse<BookCreatureResponse> getAll(
      @RequestParam(required = false) String name,
      @RequestParam(required = false) BookCreatureType creatureType,
      @RequestParam(required = false) String creatureLocationName,
      @RequestParam(required = false) String ringName,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(defaultValue = "id") String sortBy,
      @RequestParam(defaultValue = "asc") String direction
   ) {
      BookCreatureFilter filter = new BookCreatureFilter(name, creatureType, creatureLocationName, ringName);
      return this.service.getAll(filter, page, size, sortBy, direction);
   }

   @GetMapping("/{id}")
   public BookCreatureResponse getById(@PathVariable Long id) {
      return this.service.getById(id);
   }

   @PostMapping
   @ResponseStatus(HttpStatus.CREATED)
   public BookCreatureResponse create(@Valid @RequestBody BookCreatureRequest request) {
      return retry.run(() -> service.create(request));
   }

   @PutMapping("/{id}")
   public BookCreatureResponse update(@PathVariable Long id,
                                      @Valid @RequestBody BookCreatureRequest request) {
      return retry.run(() -> service.update(id, request));
   }

   @DeleteMapping("/{id}")
   @ResponseStatus(HttpStatus.NO_CONTENT)
   public void delete(@PathVariable Long id) {
      this.service.delete(id);
   }

   @Generated
   public BookCreatureController(final BookCreatureService service, ConflictRetry retry) {
      this.service = service;
      this.retry = retry;
   }
}
