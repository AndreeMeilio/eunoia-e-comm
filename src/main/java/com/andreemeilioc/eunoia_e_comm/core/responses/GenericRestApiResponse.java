package com.andreemeilioc.eunoia_e_comm.core.responses;

import com.andreemeilioc.eunoia_e_comm.core.enums.RestApiStatusEnum;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"status", "message", "data"})
public class GenericRestApiResponse<T> {
    private RestApiStatusEnum status;
    private String message;
    private T data;
}
