package com.andreemeilioc.eunoia_e_comm.core.utils;

import com.andreemeilioc.eunoia_e_comm.core.enums.RestApiStatusEnum;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ResponseUtils {
    public static <T> ResponseEntity<GenericRestApiResponse<T>> okGenericResponse(
            T data,
            String message
    ){
        final GenericRestApiResponse<T> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                message,
                data
        );

        return ResponseEntity.ok(response);
    }

    public static <T> ResponseEntity<GenericRestApiResponse<T>> createdGenericResponse(
            T data,
            String message
    ){
        final GenericRestApiResponse<T> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                message,
                data
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    public static <T> ResponseEntity<GenericPageRestApiResponse<List<T>>> pageResponse(
            Page<T> dataPage,
            String message
    ){
        String sortByResult = dataPage
                .getSort()
                .stream().map(Sort.Order::getProperty)
                .findFirst()
                .orElse(null);

        String sortOrderResult = dataPage
                .getSort()
                .stream().map(Sort.Order::getDirection)
                .findFirst()
                .map(Enum::name)
                .orElse(null);

        final GenericPageRestApiResponse<List<T>> response = new GenericPageRestApiResponse<>(
                RestApiStatusEnum.success,
                message,
                dataPage.getContent(),
                dataPage.getTotalElements(),
                dataPage.getTotalPages(),
                dataPage.getNumber(),
                dataPage.getSize(),
                sortByResult,
                sortOrderResult
        );

        return ResponseEntity.ok(response);
    }
}
