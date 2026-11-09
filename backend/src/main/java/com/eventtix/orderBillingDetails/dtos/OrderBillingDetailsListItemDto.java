package com.eventtix.orderBillingDetails.dtos;

import lombok.Data;

@Data
public class OrderBillingDetailsListItemDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String city;
    private String street;
    private String companyName;
    private Boolean isDefault;
}
