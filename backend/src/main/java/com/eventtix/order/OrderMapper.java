package com.eventtix.order;

import com.eventtix.order.dtos.UserOrderCheckoutSuccessInfoDto;
import com.eventtix.order.entities.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    @Mapping(target = "ticketsCount", expression = "java(order.getTickets().size())")
    @Mapping(target = "status", source = "status.status")
    UserOrderCheckoutSuccessInfoDto toUserOrderCheckoutSuccessInfoDto(Order order);
}
