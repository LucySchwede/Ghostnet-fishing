package de.ghostnet.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import de.ghostnet.model.Geisternetz;
import de.ghostnet.model.Person;
import de.ghostnet.model.Status;
import de.ghostnet.repository.GeisternetzRepository;
import de.ghostnet.repository.PersonRepository;

@Service
@Transactional
public class GeisternetzService {

    private static final List<Status> NICHT_GEBORGEN = List.of(Status.GEMELDET, Status.BERGUNG_BEVORSTEHEND);

    private final GeisternetzRepository netzRepository;
    private final PersonRepository personRepository;

    public GeisternetzService(GeisternetzRepository netzRepository, PersonRepository personRepository) {
        this.netzRepository = netzRepository;
        this.personRepository = personRepository;
    }

    public Geisternetz melden(Double breitengrad, Double laengengrad, Integer groesse, String name, String telefonnummer) {
        if (breitengrad == null || breitengrad < -90 || breitengrad > 90) {
            throw new IllegalArgumentException("Der Breitengrad muss zwischen -90 und 90 liegen.");
        }
        if (laengengrad == null || laengengrad < -180 || laengengrad > 180) {
            throw new IllegalArgumentException("Der Längengrad muss zwischen -180 und 180 liegen.");
        }
        if (groesse == null || groesse <= 0) {
            throw new IllegalArgumentException("Die Größe muss größer als 0 sein.");
        }

        Person meldendePerson = null;
        if (!leer(name)) {
            meldendePerson = personRepository.save(new Person(name.trim(), leer(telefonnummer) ? null : telefonnummer.trim()));
        }
        return netzRepository.save(new Geisternetz(breitengrad, laengengrad, groesse, meldendePerson));
    }

    @Transactional(readOnly = true)
    public List<Geisternetz> nochNichtGeborgen() {
        return netzRepository.findByStatusInOrderByGemeldetAmDesc(NICHT_GEBORGEN);
    }

    public void bergungUebernehmen(Long netzId, String name, String telefonnummer) {
        if (leer(name) || leer(telefonnummer)) {
            throw new IllegalArgumentException("Für die Bergung sind Name und Telefonnummer Pflicht.");
        }
        Geisternetz netz = finden(netzId);
        Person bergendePerson = personRepository.save(new Person(name.trim(), telefonnummer.trim()));
        netz.bergungUebernehmen(bergendePerson);
    }

    public void alsGeborgenMelden(Long netzId) {
        finden(netzId).alsGeborgenMelden();
    }

    private Geisternetz finden(Long netzId) {
        return netzRepository.findById(netzId)
                .orElseThrow(() -> new IllegalArgumentException("Netz Nr. " + netzId + " gibt es nicht."));
    }

    private boolean leer(String text) {
        return text == null || text.isBlank();
    }
}