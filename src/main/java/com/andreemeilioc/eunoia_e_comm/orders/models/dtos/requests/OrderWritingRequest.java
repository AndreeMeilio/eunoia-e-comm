package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.requests;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Address;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductQuantityWritingRequest;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderWritingRequest {
    @NotEmpty
    @Size(min = 1)
    private List<ProductQuantityWritingRequest> products = new ArrayList<>();
    @NotEmpty
    private String addressId;
    @NotEmpty
    private String shipmentId;
    @NotEmpty
    private String paymentId;

}
