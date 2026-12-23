package com.shobakaBarabaka.infSys3.event;

import com.shobakaBarabaka.infSys3.dto.ChangeEvent;
import lombok.Generated;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ChangeEventListener {
   public static final String TOPIC = "/topic/changes";
   private final SimpMessagingTemplate messagingTemplate;

   @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
   public void onChange(ChangeEvent event) {
      this.messagingTemplate.convertAndSend("/topic/changes", event);
   }

   @Generated
   public ChangeEventListener(final SimpMessagingTemplate messagingTemplate) {
      this.messagingTemplate = messagingTemplate;
   }
}
