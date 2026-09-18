package com.andreemeilioc.eunoia_e_comm.core.configs.exceptions;

import com.andreemeilioc.eunoia_e_comm.core.enums.RestApiStatusEnum;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.ObjectNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class AppExceptionHandlerConfig {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<GenericRestApiResponse<List<String>>> methodArgumentNotValidExceptionHandler(MethodArgumentNotValidException exception){
        return new ResponseEntity<>(new GenericRestApiResponse<>(
                RestApiStatusEnum.fail,
                "The api request has failed",
                exception.getAllErrors().stream().map(objectError -> {
                    FieldError error = (FieldError) objectError;

                    return error.getField() + " " + error.getDefaultMessage();
                }).toList()
        ), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<GenericRestApiResponse<String>> entityNotFoundExceptionHandler(EntityNotFoundException exception){
        return new ResponseEntity<>(new GenericRestApiResponse<>(
                RestApiStatusEnum.fail,
                "The api request has failed",
                exception.getMessage()
        ), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<GenericRestApiResponse<String>> resourceNotFoundExceptionHandler(ResourceNotFoundException exception){
        return new ResponseEntity<>(new GenericRestApiResponse<>(
                RestApiStatusEnum.fail,
                "The api request has failed",
                exception.getMessage()
        ), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ResourceUniqueException.class)
    public ResponseEntity<GenericRestApiResponse<String>> resourceUniqueException(ResourceUniqueException exception){
        return new ResponseEntity<>(new GenericRestApiResponse<>(
                RestApiStatusEnum.fail,
                "The api request has failed",
                exception.getMessage()
        ), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(JwtTokenException.class)
    public ResponseEntity<GenericRestApiResponse<String>> jwtTokenException(JwtTokenException exception){
        return new ResponseEntity<>(new GenericRestApiResponse<>(
                RestApiStatusEnum.fail,
                "The api request has failed",
                exception.getMessage()
        ), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AuthenticationMistakeException.class)
    public ResponseEntity<GenericRestApiResponse<String>> authenticationMistakeException(AuthenticationMistakeException exception){
        return new ResponseEntity<>(new GenericRestApiResponse<>(
                RestApiStatusEnum.fail,
                "The authentication has failed",
                exception.getMessage()
        ), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(BussinessRequirementInvalidException.class)
    public ResponseEntity<GenericRestApiResponse<String>> bussinessRequirementInvalidExceptionHandler(BussinessRequirementInvalidException exception){
        return new ResponseEntity<>(new GenericRestApiResponse<>(
                RestApiStatusEnum.fail,
                "The bussiness requirement to do this service is invalid",
                exception.getMessage()
        ), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<GenericRestApiResponse<String>> runtimeExceptionHandler(RuntimeException exception){
        System.out.println(exception);
        return new ResponseEntity<>(new GenericRestApiResponse<>(
                RestApiStatusEnum.error,
                "The api request has failed",
                exception.getMessage()
        ), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
