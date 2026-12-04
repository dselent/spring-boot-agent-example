package org.example.shopping.mapper.domainentity;

import org.example.shopping.domain.UserDomain;
import org.example.shopping.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps user persistence data into domain objects.
 *
 * @author dselent
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserMapper
{
    /**
     * Converts a user entity into a domain object.
     *
     * @param entity the user entity
     * @return the mapped domain object, or {@code null} for a null entity
     */
    UserDomain toDomain(UserEntity entity);

    /**
     * Converts user entities to domain objects in input order.
     *
     * @param users the list to map
     * @return the unmodifiable list of mapped results
     */
    default List<UserDomain> toList(List<UserEntity> users)
    {
        return users.stream()
                .map(this::toDomain)
                .toList();
    }
}
