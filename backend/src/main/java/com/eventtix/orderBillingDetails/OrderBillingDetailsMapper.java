package com.eventtix.orderBillingDetails;

import com.eventtix.orderBillingDetails.dtos.CreateOrderBillingDetailsRequest;
import com.eventtix.orderBillingDetails.dtos.OrderBillingDetailsDto;
import com.eventtix.orderBillingDetails.dtos.OrderBillingDetailsListItemDto;
import com.eventtix.orderBillingDetails.entities.OrderBillingDetails;
import com.eventtix.orderBillingDetails.entities.OrderBillingDetailsSnapshot;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface OrderBillingDetailsMapper {
    OrderBillingDetails toEntity(CreateOrderBillingDetailsRequest request);
    OrderBillingDetailsDto toDto(OrderBillingDetails entity);
    OrderBillingDetailsListItemDto toListItemDto(OrderBillingDetails entity);
    @Mapping(target = "userId", source = "user.id")
    OrderBillingDetailsSnapshot toSnapshot(OrderBillingDetails entity);

    void updateEntity(CreateOrderBillingDetailsRequest request, @MappingTarget OrderBillingDetails entity);
}
