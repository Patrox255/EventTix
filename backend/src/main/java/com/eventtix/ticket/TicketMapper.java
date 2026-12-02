package com.eventtix.ticket;

import com.eventtix.event.EventMapper;
import com.eventtix.ticket.dtos.CreateTicketRequest;
import com.eventtix.ticket.dtos.OrderGeneralTicketDto;
import com.eventtix.ticket.dtos.TicketDto;
import com.eventtix.ticket.entities.Ticket;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {
                EventMapper.class
        }
)
public interface TicketMapper {
    public Ticket toEntity(CreateTicketRequest request);

    @Mapping(target = "effectivePrice", expression = "java(ticket.getEffectivePrice().amount())")
    @Mapping(target = "seatedSectionDetails", source = "seat.seatedSection")
    @Mapping(target = "seatDetails", source = "seat")
    @Mapping(target = "standingSectionDetails", source = "standingSection")
    @Mapping(target = "eventDetails", source = "event")
    @Mapping(target = "status", expression = "java(ticket.getTicketStatus().getName())")
    public TicketDto toDto(Ticket ticket);

    @Mapping(target = "effectivePrice", expression = "java(ticket.getEffectivePrice().amount())")
    @Mapping(target = "sectionName", expression = "java(ticket.getSectionName())")
    @Mapping(target = "seatNumber", source = "seat.seatNumber")
    @Mapping(target = "eventDetails", source = "event")
    public OrderGeneralTicketDto toOrderGeneralTicketDto(Ticket ticket);
}
