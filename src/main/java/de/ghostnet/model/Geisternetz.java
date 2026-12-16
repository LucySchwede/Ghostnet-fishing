package de.ghostnet.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Geisternetz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Double breitengrad;

    @Column(nullable = false)
    private Double laengengrad;

    // in m²
    @Column(nullable = false)
    private Integer groesse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    private LocalDateTime gemeldetAm;

    // leer = anonym
    @ManyToOne
    private Person meldendePerson;

    @ManyToOne
    private Person bergendePerson;

    // für JPA
    protected Geisternetz() {
    }

    public Geisternetz(Double breitengrad, Double laengengrad, Integer groesse, Person meldendePerson) {
        this.breitengrad = breitengrad;
        this.laengengrad = laengengrad;
        this.groesse = groesse;
        this.meldendePerson = meldendePerson;
        this.status = Status.GEMELDET;
        this.gemeldetAm = LocalDateTime.now();
    }

    public void bergungUebernehmen(Person person) {
        if (status != Status.GEMELDET) {
            throw new IllegalStateException("Für dieses Netz hat sich schon jemand eingetragen.");
        }
        this.bergendePerson = person;
        this.status = Status.BERGUNG_BEVORSTEHEND;
    }

    public void alsGeborgenMelden() {
        if (status != Status.BERGUNG_BEVORSTEHEND) {
            throw new IllegalStateException("Nur Netze mit bevorstehender Bergung können als geborgen gemeldet werden.");
        }
        this.status = Status.GEBORGEN;
    }

    public Long getId() {
        return id;
    }

    public Double getBreitengrad() {
        return breitengrad;
    }

    public Double getLaengengrad() {
        return laengengrad;
    }

    public Integer getGroesse() {
        return groesse;
    }

    public Status getStatus() {
        return status;
    }

    public LocalDateTime getGemeldetAm() {
        return gemeldetAm;
    }

    public Person getMeldendePerson() {
        return meldendePerson;
    }

    public Person getBergendePerson() {
        return bergendePerson;
    }
}
