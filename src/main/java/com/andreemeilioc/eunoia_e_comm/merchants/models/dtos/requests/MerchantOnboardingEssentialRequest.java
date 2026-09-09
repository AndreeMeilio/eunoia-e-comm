package com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.requests;

import com.andreemeilioc.eunoia_e_comm.merchants.models.enums.BusinessType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class MerchantOnboardingEssentialRequest {
    @NotEmpty
    private String businessName;
    @NotEmpty
    @Pattern(regexp = "^(INDIVIDUAL|SOLE_PROPRIETOR|COMPANY)$", message = "the value of businessType is either INDIVIDUAL, SOLE_PROPRIETOR or COMPANY")
    private String businessType;
    private String businessDescription;
    private String businessSector;
    private String businessPhone;
    @Email
    private String businessEmail;
    private String businessAddress;
    @Size(max = 25)
    private String businessCountry;
    @Size(max = 50)
    private String businessCity;
    @Size(max = 50)
    private String businessProvince;
    @Size(max = 50)
    private String businessStreet;
    @Size(max = 8)
    private String businessPostalCode;
    private String businessWebsite;
}
