package com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class NonActiveAccountWritingRequest {
    private String reason;
}
