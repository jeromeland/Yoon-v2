package sn.edu.isepat.Yoon.listeners;

import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import sn.edu.isepat.Yoon.events.*;
import sn.edu.isepat.Yoon.services.notifications.NotificationService;

@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationService notificationService;

    @Async
    @EventListener
    public void handleTexteJuridiqueUpdate(TexteJuridiqueUpdatedEvent event) {
        notificationService.notifierMiseAJourTexteJuridique(
                event.getTexteId(),
                event.getTitre(),
                event.getDescription()
        );
    }

    @Async
    @EventListener
    public void handleMessageSent(MessageSentEvent event) {
        notificationService.notifierMessageDiscussion(
                event.getExpediteurId(),
                event.getDestinataireId(),
                event.getMessage()
        );
    }
}