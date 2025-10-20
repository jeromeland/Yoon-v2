package sn.edu.isepat.Yoon.services;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.edu.isepat.Yoon.events.*;

@Service
@RequiredArgsConstructor
public class TexteJuridiqueService {

    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void updateTexteJuridique(Long texteId, String titre, String contenu) {
        // ... logique de mise à jour ...

        // Déclencher l'événement pour les notifications
        eventPublisher.publishEvent(
                new TexteJuridiqueUpdatedEvent(this, texteId, titre,
                        "Le texte juridique " + titre + " a été mis à jour")
        );
    }
}