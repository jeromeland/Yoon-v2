package sn.edu.isepat.Yoon.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class TexteJuridiqueUpdatedEvent extends ApplicationEvent {
    private final Long texteId;
    private final String titre;
    private final String description;

    public TexteJuridiqueUpdatedEvent(Object source, Long texteId, String titre, String description) {
        super(source);
        this.texteId = texteId;
        this.titre = titre;
        this.description = description;
    }
}