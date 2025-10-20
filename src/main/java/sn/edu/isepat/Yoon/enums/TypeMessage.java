package sn.edu.isepat.Yoon.enums;

public enum TypeMessage {
    TEXTE("Message texte"),
    DOCUMENT("Document joint"),
    AUDIO("Message audio"),
    SYSTEME("Message système");

    private final String description;

    TypeMessage(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
