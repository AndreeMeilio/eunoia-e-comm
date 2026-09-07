package com.andreemeilioc.eunoia_e_comm.core.requests;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class PageParamRequest {
    private Integer page;
    private Integer size;
    private String sortBy;
    private String sortOrder;
    private String search;
}
