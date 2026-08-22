package com.andreemeilioc.eunoia_e_comm.core.responses;

import com.andreemeilioc.eunoia_e_comm.core.enums.RestApiStatusEnum;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@JsonPropertyOrder({
        "status",
        "message",
        "data",
        "page",
        "size",
        "sortBy",
        "sortOrder",
        "totalElements",
        "totalPages",
})
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class GenericPageRestApiResponse<T> extends GenericRestApiResponse<T>{
    private Long totalElements;
    private Integer totalPages;
    private Integer page;
    private Integer size;
    private String sortBy;
    private String sortOrder;

    public GenericPageRestApiResponse(
            RestApiStatusEnum status,
            String message,
            T data,
            Long totalElements,
            Integer totalPages,
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    ) {
        super(status, message, data);
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.page = page;
        this.size = size;
        this.sortBy = sortBy;
        this.sortOrder = sortOrder;
    }
}
