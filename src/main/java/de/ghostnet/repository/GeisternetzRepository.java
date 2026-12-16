package de.ghostnet.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import de.ghostnet.model.Geisternetz;
import de.ghostnet.model.Status;

public interface GeisternetzRepository extends JpaRepository<Geisternetz, Long> {

    List<Geisternetz> findByStatusInOrderByGemeldetAmDesc(List<Status> status);
}