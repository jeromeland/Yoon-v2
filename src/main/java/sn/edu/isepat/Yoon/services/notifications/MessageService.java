package sn.edu.isepat.Yoon.services.notifications;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import sn.edu.isepat.Yoon.events.MessageSentEvent;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void envoyerMessage(Long expediteurId, Long destinataireId, String contenu) {
        // ... logique d'envoi du message ...

        // Déclencher l'événement pour les notifications
        eventPublisher.publishEvent(
                new MessageSentEvent(this, expediteurId, destinataireId, contenu)
        );
    }
}