package com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.merchants.models.enums.BusinessType;
import com.andreemeilioc.eunoia_e_comm.merchants.models.enums.MerchantOnboardingStatus;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonPropertyOrder({
        "id",
        "businessName",
        "businessType",
        "businessDescription",
        "businessSector",
        "businessPhone",
        "businessEmail",
        "businessAddress",
        "businessCountry",
        "businessCity",
        "businessProvince",
        "businessStreet",
        "businessPostalCode",
        "businessWebsite",
        "requestedAt",
        "onboardingStatus"
})
public class MerchantOnboardingEssentialResponse {
    @EqualsAndHashCode.Include
    private String id;

    private String businessName;
    private BusinessType businessType;
    private String businessDescription;
    private String businessSector;
    private String businessPhone;
    private String businessEmail;
    private String businessAddress;
    private String businessCountry;
    private String businessCity;
    private String businessProvince;
    private String businessStreet;
    private String businessPostalCode;
    private String businessWebsite;
    private LocalDateTime requestedAt;
    private LocalDateTime reviewedAt;
    private String reasonReviewed;
    private MerchantOnboardingStatus onboardingStatus;

}
