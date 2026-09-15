package com.andreemeilioc.eunoia_e_comm.payments.models.entities;

import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import com.andreemeilioc.eunoia_e_comm.payments.models.enums.PaymentFeeTypeEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "payments")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class Payment extends MetadataBaseEntity {
    @Column(
            nullable = false,
            length = 50
    )
    private String paymentMethod;
    @Column(
            nullable = false,
            precision = 17,
            scale = 2
    )
    private BigDecimal paymentFee;
    @Column(
            nullable = false
    )
    @Enumerated(EnumType.STRING)
    private PaymentFeeTypeEnum paymentFeeType;
}
