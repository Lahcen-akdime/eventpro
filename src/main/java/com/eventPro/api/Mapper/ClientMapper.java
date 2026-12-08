package com.eventPro.api.Mapper;

import com.eventPro.api.Dto.Client.ClientRegisterRequest;
import com.eventPro.api.Dto.Client.ClientResponse;
import com.eventPro.api.Dto.Client.ClientUpdateRequest;
import com.eventPro.api.Dto.User.UserDto;
import com.eventPro.api.Entity.Client;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ClientMapper {
    ClientRegisterRequest toDto(Client client) ;

    ClientResponse toDtoResponse(Client client) ;

    @Mappings({
            @Mapping(target = "password",ignore = true),
            @Mapping(target = "reservations",ignore = true),
            @Mapping(target = "id",ignore = true),
            @Mapping(target = "role",ignore = true),
    })
    Client toEntity(UserDto userDto) ;

    Client toUpdateEntity(ClientUpdateRequest request) ;

}
