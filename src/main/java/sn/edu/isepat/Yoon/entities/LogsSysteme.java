package sn.edu.isepat.Yoon.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "logs_systeme")
public class LogsSysteme {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Lob
    @Column(name = "niveau", nullable = false)
    private String niveau;

    @Column(name = "module", nullable = false, length = 100)
    private String module;

    @Lob
    @Column(name = "message", nullable = false)
    private String message;

    @Lob
    @Column(name = "details")
    private String details;

    @Column(name = "adresse_ip", length = 45)
    private String adresseIp;

    @ColumnDefault("current_timestamp()")
    @Column(name = "date_log", nullable = false)
    private Instant dateLog;

}