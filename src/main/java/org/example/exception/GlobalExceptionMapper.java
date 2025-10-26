package org.example.exception;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.*;
import jakarta.ws.rs.ext.*;
import jakarta.inject.Singleton;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.example.exception.ErrorResponse;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Provider
@Singleton
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(Throwable ex) {

        // 1) Bean Validation -> 400 with details
        if (ex instanceof ConstraintViolationException) {
            ConstraintViolationException cve = (ConstraintViolationException) ex;
            List<String> details = cve.getConstraintViolations()
                    .stream()
                    .map(this::formatViolation)
                    .collect(Collectors.toList());

            ErrorResponse body = new ErrorResponse(
                    Instant.now(),
                    Response.Status.BAD_REQUEST.getStatusCode(),
                    Response.Status.BAD_REQUEST.getReasonPhrase(),
                    "Validation failed",
                    uriInfo != null ? uriInfo.getPath() : "",
                    details
            );
            return Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(body)
                    .build();
        }

        if (ex instanceof WebApplicationException) {
            WebApplicationException wae = (WebApplicationException) ex;
            int code = wae.getResponse() != null ? wae.getResponse().getStatus() : 500;
            Response.Status status = Response.Status.fromStatusCode(code);
            ErrorResponse body = new ErrorResponse(
                    Instant.now(),
                    code,
                    status != null ? status.getReasonPhrase() : "Error",
                    wae.getMessage() != null ? wae.getMessage() : "Request failed",
                    uriInfo != null ? uriInfo.getPath() : "",
                    Collections.emptyList()
            );
            return Response.status(code)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(body)
                    .build();
        }

        ErrorResponse body = new ErrorResponse(
                Instant.now(),
                Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
                Response.Status.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                ex.getMessage() != null ? ex.getMessage() : "Unexpected error",
                uriInfo != null ? uriInfo.getPath() : "",
                Collections.emptyList()
        );
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(body)
                .build();
    }

    private String formatViolation(ConstraintViolation<?> v) {
        String path = v.getPropertyPath() != null ? v.getPropertyPath().toString() : "";
        return path + ": " + v.getMessage();
    }
}
