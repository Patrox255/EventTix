package com.eventtix.orderBillingDetails.dtos;

import lombok.Data;

@Data
public class OrderBillingDetailsDto {
    private Long id;
    private String city;
    private String postalCode;
    private String street;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String country;
    private String state;

    private String companyName;
    private String taxId;
    private Boolean isDefault;
}
