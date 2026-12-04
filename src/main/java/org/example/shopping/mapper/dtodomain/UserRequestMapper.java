package org.example.shopping.mapper.dtodomain;

import org.example.shopping.domain.UserDomain;
import org.example.shopping.dto.request.post.CreateUserRequest;
import org.example.shopping.dto.request.put.UpdateUserRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

/**
 * Converts user requests into domain objects for create and update operations.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserRequestMapper
{
    /**
     * Converts a user request into a domain object.
     *
     * @param request the user request
     * @return the mapped domain object, or {@code null} for a null request
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    UserDomain toDomain(CreateUserRequest request);

    /**
     * Converts an update request into a domain object.
     *
     * @param request the update request
     * @return the mapped domain object, or {@code null} for a null request
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    UserDomain toDomain(UpdateUserRequest request);
}
