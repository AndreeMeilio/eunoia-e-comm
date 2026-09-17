package com.andreemeilioc.eunoia_e_comm.merchants.models.entities;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseWithVersionEntity;
import com.andreemeilioc.eunoia_e_comm.merchants.models.enums.BusinessType;
import com.andreemeilioc.eunoia_e_comm.merchants.models.enums.MerchantOnboardingStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "merchant_onboardings")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class MerchantOnboarding extends MetadataBaseWithVersionEntity {
    @Column(nullable = false)
    private String businessName;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private BusinessType businessType;
    private String businessDescription;
    private String businessSector;
    @Column(length = 15)
    private String businessPhone;
    private String businessEmail;
    private String businessAddress;
    @Column(length = 25)
    private String businessCountry;
    @Column(length = 50)
    private String businessCity;
    @Column(length = 50)
    private String businessProvince;
    @Column(length = 50)
    private String businessStreet;
    @Column(length = 8)
    private String businessPostalCode;
    private String businessWebsite;
    @Enumerated(EnumType.STRING)
    private MerchantOnboardingStatus onboardingStatus;
    private String reasonReviewed;
    @CreationTimestamp
    private LocalDateTime requestedAt;
    private LocalDateTime reviewedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_by")
    private Account reviewBy;
}
