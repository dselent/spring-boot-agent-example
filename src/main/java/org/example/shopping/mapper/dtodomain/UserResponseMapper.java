package org.example.shopping.mapper.dtodomain;

import org.example.shopping.domain.UserDomain;
import org.example.shopping.dto.response.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Converts user domain results into API responses.
 *
 * @author dselent
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserResponseMapper
{
    /**
     * Converts a user domain object into an API response.
     *
     * @param domain the user domain object
     * @return the mapped response, or {@code null} for a null domain object
     */
    UserResponse toResponseDto(UserDomain domain);

    /**
     * Converts user domain objects to API responses in input order.
     *
     * @param users the list to map
     * @return the unmodifiable list of mapped results
     */
    default List<UserResponse> toList(List<UserDomain> users)
    {
        return users.stream()
                .map(this::toResponseDto)
                .toList();
    }
}
