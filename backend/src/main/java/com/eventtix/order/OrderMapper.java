package com.eventtix.order;

import com.eventtix.order.dtos.BriefUserOrderDto;
import com.eventtix.order.dtos.UserOrderDetailsDto;
import com.eventtix.order.entities.Order;
import com.eventtix.ticket.TicketMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {
                TicketMapper.class
        }
)
public interface OrderMapper {
    @Mapping(target = "status", source = "status.status")
    BriefUserOrderDto toBriefUserOrderDto(Order order);

    @Mapping(target = "status", source = "status.status")
    UserOrderDetailsDto toUserOrderDetailsDto(Order order);
}
