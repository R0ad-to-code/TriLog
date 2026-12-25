package io.github.r0adtocode.trilog.session;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data generates the implementation at runtime: save, findById, findAll(Pageable), delete... */
public interface TrainingSessionRepository extends JpaRepository<TrainingSession, Long> {}
