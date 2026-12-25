package io.github.r0adtocode.trilog.session;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business operations on sessions. It works with DTOs at its boundary, so controllers never touch
 * entities. Ownership checks (each user sees only their own sessions) are added in milestone 3.
 */
@Service
public class TrainingSessionService {

    private final TrainingSessionRepository repository;
    private final TrainingSessionMapper mapper;

    // Constructor injection: dependencies are final and the class is easy to build in a unit test.
    public TrainingSessionService(TrainingSessionRepository repository, TrainingSessionMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public SessionResponse create(SessionRequest request) {
        TrainingSession saved = repository.save(mapper.toEntity(request));
        return mapper.toResponse(saved);
    }

    // readOnly lets Hibernate skip dirty checking, and documents that nothing is written.
    @Transactional(readOnly = true)
    public SessionResponse get(Long id) {
        return mapper.toResponse(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<SessionResponse> list(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toResponse);
    }

    @Transactional
    public SessionResponse update(Long id, SessionRequest request) {
        TrainingSession session = findOrThrow(id);
        mapper.updateEntity(request, session);
        // Flush now so that @UpdateTimestamp has set updatedAt before we build the response.
        return mapper.toResponse(repository.saveAndFlush(session));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findOrThrow(id));
    }

    private TrainingSession findOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new SessionNotFoundException(id));
    }
}
