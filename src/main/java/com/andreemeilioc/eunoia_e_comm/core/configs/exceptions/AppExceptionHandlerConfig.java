package com.andreemeilioc.eunoia_e_comm.core.configs.exceptions;

import com.andreemeilioc.eunoia_e_comm.core.enums.RestApiStatusEnum;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AppExceptionHandlerConfig {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<GenericRestApiResponse<String>> resourceNotFoundExceptionHandler(ResourceNotFoundException exception){
        return new ResponseEntity<>(new GenericRestApiResponse<>(
                RestApiStatusEnum.fail,
                "The api request has failed",
                exception.getMessage()
        ), HttpStatus.NOT_FOUND);
    }
}
