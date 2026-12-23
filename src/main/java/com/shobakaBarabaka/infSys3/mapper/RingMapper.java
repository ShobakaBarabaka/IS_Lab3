package com.shobakaBarabaka.infSys3.mapper;

import com.shobakaBarabaka.infSys3.dto.RingRequest;
import com.shobakaBarabaka.infSys3.dto.RingResponse;
import com.shobakaBarabaka.infSys3.model.Ring;
import org.springframework.stereotype.Component;

@Component
public class RingMapper {
   public Ring toEntity(RingRequest req) {
      Ring ring = new Ring();
      this.updateEntity(ring, req);
      return ring;
   }

   public void updateEntity(Ring ring, RingRequest req) {
      ring.setName(req.name().strip());
      ring.setWeight(req.weight());
   }

   public RingResponse toResponse(Ring ring) {
      return ring == null ? null : new RingResponse(ring.getId(), ring.getName(), ring.getWeight(), ring.getVersion());
   }
}
