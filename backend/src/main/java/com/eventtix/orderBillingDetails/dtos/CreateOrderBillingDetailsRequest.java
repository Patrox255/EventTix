package com.eventtix.orderBillingDetails.dtos;

import com.eventtix.orderBillingDetails.BillingAddress;
import com.eventtix.orderBillingDetails.CompanyDetailsAware;
import com.eventtix.orderBillingDetails.ValidCompanyDetails;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@ValidCompanyDetails(
        companyNameField = "companyName",
        taxIdField = "taxId"
)
@BillingAddress
public class CreateOrderBillingDetailsRequest implements CompanyDetailsAware {
    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;
    @NotBlank(message = "Postal code is required")
    @Size(max = 20, message = "Postal code must not exceed 20 characters")
    private String postalCode;
    @NotBlank(message = "Street is required")
    @Size(max = 200, message = "Street must not exceed 200 characters")
    private String street;
    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    private String firstName;
    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    private String lastName;
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(max = 254, message = "Email must not exceed 254 characters")
    private String email;
    @NotBlank(message = "Phone number is required")
    private String phoneNumber;
    @NotBlank(message = "Country is required")
    @Pattern(regexp = "^[A-Z]{2}$", message = "Country must be a valid ISO 3166-1 alpha-2 country code")
    private String country;

    // State is optional, required conditionally based on the country.
    @Size(max = 100, message = "State must not exceed 100 characters")
    private String state;

    @Size(max = 200, message = "Company name must not exceed 200 characters")
    private String companyName;
    @Size(max = 50, message = "Tax ID must not exceed 50 characters")
    private String taxId;
    private Boolean isDefault;
}
