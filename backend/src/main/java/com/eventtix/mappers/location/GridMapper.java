package com.eventtix.mappers.location;

import com.eventtix.dtos.location.GridCellDto;
import com.eventtix.dtos.location.GridDefinitionDto;
import com.eventtix.entities.GridCell;
import com.eventtix.entities.GridDefinition;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GridMapper {
    public GridCell toEntity(GridCellDto gridCellDto);
    GridDefinition toEntity(GridDefinitionDto gridDefinitionDto);
}
