package sn.edu.isepat.Yoon.enums;

// ============= TypeConsultation =============
public enum TypeConsultation {
    EN_LIGNE("Consultation en ligne"),
    TELEPHONE("Consultation téléphonique"),
    VISIO("Consultation en visioconférence"),
    CABINET("Consultation au cabinet"),
    DOMICILE("Consultation à domicile");

    private final String description;

    TypeConsultation(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}


