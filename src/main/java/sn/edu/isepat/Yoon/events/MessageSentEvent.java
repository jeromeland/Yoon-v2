package sn.edu.isepat.Yoon.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class MessageSentEvent extends ApplicationEvent {
    private final Long expediteurId;
    private final Long destinataireId;
    private final String message;

    public MessageSentEvent(Object source, Long expediteurId, Long destinataireId, String message) {
        super(source);
        this.expediteurId = expediteurId;
        this.destinataireId = destinataireId;
        this.message = message;
    }
}
