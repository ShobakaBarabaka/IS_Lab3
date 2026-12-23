package com.shobakaBarabaka.infSys3.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;
import lombok.Generated;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@Table(name = "magic_city")
public class MagicCity {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;
   @NotBlank(message = "Название города не может быть пустым")
   @Column(nullable = false)
   private String name;
   @Min(value = 1L, message = "Площадь должна быть больше 0")
   @Column(nullable = false)
   private int area;
   @Min(value = 1L, message = "Население должно быть больше 0")
   @Column(nullable = false)
   private int population;
   @Column(name = "establishment_date")
   private ZonedDateTime establishmentDate;
   @NotNull(message = "Правитель обязателен")
   @Enumerated(EnumType.STRING)
   @Column(nullable = false)
   private BookCreatureType governor;
   @NotNull(message = "Поле capital обязательно")
   @Column(nullable = false)
   private Boolean capital;
   @Min(value = 1L, message = "Плотность населения должна быть больше 0")
   @Column(name = "population_density")
   private Long populationDensity;
   @Version
   @Column(nullable = false)
   private Long version;


   @Generated
   public Long getVersion() {
      return this.version;
   }

   @Generated
   public Long getId() {
      return this.id;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public int getArea() {
      return this.area;
   }

   @Generated
   public int getPopulation() {
      return this.population;
   }

   @Generated
   public ZonedDateTime getEstablishmentDate() {
      return this.establishmentDate;
   }

   @Generated
   public BookCreatureType getGovernor() {
      return this.governor;
   }

   @Generated
   public Boolean getCapital() {
      return this.capital;
   }

   @Generated
   public Long getPopulationDensity() {
      return this.populationDensity;
   }

   @Generated
   public void setId(final Long id) {
      this.id = id;
   }

   @Generated
   public void setName(final String name) {
      this.name = name;
   }

   @Generated
   public void setArea(final int area) {
      this.area = area;
   }

   @Generated
   public void setPopulation(final int population) {
      this.population = population;
   }

   @Generated
   public void setEstablishmentDate(final ZonedDateTime establishmentDate) {
      this.establishmentDate = establishmentDate;
   }

   @Generated
   public void setGovernor(final BookCreatureType governor) {
      this.governor = governor;
   }

   @Generated
   public void setCapital(final Boolean capital) {
      this.capital = capital;
   }

   @Generated
   public void setPopulationDensity(final Long populationDensity) {
      this.populationDensity = populationDensity;
   }

}
