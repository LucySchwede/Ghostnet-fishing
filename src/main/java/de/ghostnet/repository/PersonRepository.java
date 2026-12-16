package de.ghostnet.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import de.ghostnet.model.Person;

public interface PersonRepository extends JpaRepository<Person, Long> {
}