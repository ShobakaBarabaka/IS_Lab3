package com.shobakaBarabaka.infSys3.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;
import lombok.Generated;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@Table(name = "book_creature")
public class BookCreature {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;
   @NotBlank(message = "Имя не может быть пустым")
   @Column(nullable = false)
   private String name;
   @NotNull(message = "Координаты обязательны")
   @Valid
   @Embedded
   private Coordinates coordinates;
   @Column(name = "creation_date", nullable = false, updatable = false)
   private ZonedDateTime creationDate;
   @Min(value = 1L, message = "Возраст должен быть больше 0")
   private Integer age;
   @NotNull(message = "Тип существа обязателен")
   @Enumerated(EnumType.STRING)
   @Column(name = "creature_type", nullable = false)
   private BookCreatureType creatureType;
   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "creature_location_id")
   private MagicCity creatureLocation;
   @NotNull(message = "Уровень атаки обязателен")
   @DecimalMin(value = "0", inclusive = false, message = "Уровень атаки должен быть больше 0")
   @Column(name = "attack_level", nullable = false)
   private Double attackLevel;
   @Min(value = 1L, message = "Уровень защиты должен быть больше 0")
   @Column(name = "defense_level", nullable = false)
   private long defenseLevel;
   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "ring_id")
   private Ring ring;
   @Version
   @Column(nullable = false)
   private Long version;


   @PrePersist
   void onCreate() {
      if (this.creationDate == null) {
         this.creationDate = ZonedDateTime.now();
      }
   }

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
   public Coordinates getCoordinates() {
      return this.coordinates;
   }

   @Generated
   public ZonedDateTime getCreationDate() {
      return this.creationDate;
   }

   @Generated
   public Integer getAge() {
      return this.age;
   }

   @Generated
   public BookCreatureType getCreatureType() {
      return this.creatureType;
   }

   @Generated
   public MagicCity getCreatureLocation() {
      return this.creatureLocation;
   }

   @Generated
   public Double getAttackLevel() {
      return this.attackLevel;
   }

   @Generated
   public long getDefenseLevel() {
      return this.defenseLevel;
   }

   @Generated
   public Ring getRing() {
      return this.ring;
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
   public void setCoordinates(final Coordinates coordinates) {
      this.coordinates = coordinates;
   }

   @Generated
   public void setCreationDate(final ZonedDateTime creationDate) {
      this.creationDate = creationDate;
   }

   @Generated
   public void setAge(final Integer age) {
      this.age = age;
   }

   @Generated
   public void setCreatureType(final BookCreatureType creatureType) {
      this.creatureType = creatureType;
   }

   @Generated
   public void setCreatureLocation(final MagicCity creatureLocation) {
      this.creatureLocation = creatureLocation;
   }

   @Generated
   public void setAttackLevel(final Double attackLevel) {
      this.attackLevel = attackLevel;
   }

   @Generated
   public void setDefenseLevel(final long defenseLevel) {
      this.defenseLevel = defenseLevel;
   }

   @Generated
   public void setRing(final Ring ring) {
      this.ring = ring;
   }

}
