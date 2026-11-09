package com.eventtix.orderBillingDetails.entities;

public record OrderBillingDetailsSnapshot(
    String city,
    String postalCode,
    String street,
    String firstName,
    String lastName,
    String email,
    String phoneNumber,
    String country,
    String state,
    String companyName,
    String taxId,
    Integer userId
) { }
