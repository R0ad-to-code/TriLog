package io.github.r0adtocode.trilog.session;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

/**
 * MapStruct writes the implementation (TrainingSessionMapperImpl) at compile time; open it in
 * target/generated-sources/annotations to see the plain Java it produces.
 *
 * <p>componentModel SPRING: the implementation is a Spring bean, injected like any other.
 * unmappedTargetPolicy ERROR: a target field nobody maps breaks the build instead of staying null.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TrainingSessionMapper {

    SessionResponse toResponse(TrainingSession session);

    TrainingSession toEntity(SessionRequest request);

    /** Copies the request onto an entity already loaded from the database (used by PUT). */
    void updateEntity(SessionRequest request, @MappingTarget TrainingSession session);
}
