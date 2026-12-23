package com.shobakaBarabaka.infSys3.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Generated;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@Table(name = "ring")
public class Ring {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;
   @NotBlank(message = "Название кольца не может быть пустым")
   @Column(nullable = false)
   private String name;
   @DecimalMin(value = "0", inclusive = false, message = "Вес должен быть больше 0")
   @Column(nullable = false)
   private double weight;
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
   public double getWeight() {
      return this.weight;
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
   public void setWeight(final double weight) {
      this.weight = weight;
   }
}
