import { z } from "zod";

export const LocationGridCellSchema = z.object({
  x: z.number().min(0),
  y: z.number().min(0),
});

export const LocationGridDefinitionSchema = z.object({
  x: z.number().min(1),
  y: z.number().min(1),
});

export const LocationSeatSchema = z.object({
  id: z.string(),
  seatNumber: z.string().regex(/^[A-Za-z]+[0-9]+$/),
  coordinateX: z.int().min(0),
  coordinateY: z.int().min(0),
  // Usable only to determine if the seat has a custom name or not, therefore the automatic generation of the seat number
  // can be performed.
  hasCustomName: z.boolean().default(false).optional(),
});

export const LocationSectionBaseSchema = z.object({
  id: z.string(),
  name: z.string().min(1),
  active: z.boolean().default(true),
  gridCells: z.array(LocationGridCellSchema).min(1),
  color: z.string().regex(/^#[A-Fa-f0-9]{6}$/),
});

export const LocationSeatedSectionBaseSchema = LocationSectionBaseSchema.extend(
  {
    gridDefinition: LocationGridDefinitionSchema,
  },
);

export const LocationSeatedSectionDtoSchema =
  LocationSeatedSectionBaseSchema.extend({
    seatsNumber: z.int().positive(),
  });

export const LocationSeatedSectionWithSeatsDtoSchema =
  LocationSeatedSectionBaseSchema.extend({
    seats: z.array(LocationSeatSchema),
  });

export const LocationStandingSectionDtoSchema =
  LocationSectionBaseSchema.extend({
    maxCapacity: z.int().positive(),
  });

export const LocationSectionSubdivisionBaseSchema = z.object({
  id: z.uuid(),
  name: z.string().min(1),
  active: z.boolean().default(true),
  gridDefinition: LocationGridDefinitionSchema,
  maxCapacity: z.int().min(0).default(0),
  standingSections: z.array(LocationStandingSectionDtoSchema),
});

export const LocationSectionSubdivisionDtoSchema =
  LocationSectionSubdivisionBaseSchema.extend({
    seatedSections: z.array(LocationSeatedSectionDtoSchema),
  });

export const LocationSectionSubdivisionCreateDtoSchema =
  LocationSectionSubdivisionBaseSchema.extend({
    seatedSections: z.array(LocationSeatedSectionWithSeatsDtoSchema),
    id: z.string(),
  });

export type ILocationGridCell = z.infer<typeof LocationGridCellSchema>;
export type ILocationGridDefinition = z.infer<
  typeof LocationGridDefinitionSchema
>;
export type ILocationSeatDto = z.infer<typeof LocationSeatSchema>;
export type ILocationSectionBase = z.infer<typeof LocationSectionBaseSchema>;
export type ILocationSeatedSectionBaseDto = z.infer<
  typeof LocationSeatedSectionBaseSchema
>;
export type ILocationSeatedSectionDto = z.infer<
  typeof LocationSeatedSectionDtoSchema
>;
export type ILocationSeatedSectionWithSeatsDto = z.infer<
  typeof LocationSeatedSectionWithSeatsDtoSchema
>;
export type ILocationStandingSectionDto = z.infer<
  typeof LocationStandingSectionDtoSchema
>;
export type ILocationSectionSubdivisionDto = z.infer<
  typeof LocationSectionSubdivisionDtoSchema
>;
export type ILocationSectionSubdivisionCreateDto = z.infer<
  typeof LocationSectionSubdivisionCreateDtoSchema
>;
export type ILocationUnknownSection =
  | ILocationSeatedSectionDto
  | ILocationSeatedSectionWithSeatsDto
  | ILocationStandingSectionDto;
