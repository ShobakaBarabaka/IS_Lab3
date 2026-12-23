package com.shobakaBarabaka.infSys3.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Generated;

@Embeddable
public class Coordinates {
   @DecimalMin(value = "-943", inclusive = false, message = "x должен быть больше -943")
   @Column(name = "coordinates_x", nullable = false)
   private double x;
   @NotNull(message = "y не может быть null")
   @Min(value = -521L, message = "y должен быть больше -522")
   @Column(name = "coordinates_y", nullable = false)
   private Long y;

   @Generated
   public double getX() {
      return this.x;
   }

   @Generated
   public Long getY() {
      return this.y;
   }

   @Generated
   public void setX(final double x) {
      this.x = x;
   }

   @Generated
   public void setY(final Long y) {
      this.y = y;
   }
}
