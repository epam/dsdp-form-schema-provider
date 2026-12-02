/*
 * Copyright 2022 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.epam.digital.data.platform.form.provider.exception;

import com.epam.digital.data.platform.form.provider.dto.DetailedErrorResponse;
import com.epam.digital.data.platform.starter.errorhandling.BaseRestExceptionHandler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static com.epam.digital.data.platform.form.provider.util.Header.TRACE_ID;
import static com.epam.digital.data.platform.starter.errorhandling.exception.ResponseCode.RUNTIME_ERROR;

@Slf4j
@RestControllerAdvice
public class ApplicationExceptionHandler extends BaseRestExceptionHandler {

  private static final String FORM_VALIDATION_EXCEPTION = "FORM_VALIDATION_EXCEPTION";
  private static final String FORM_SCHEMA_NOT_FOUND = "FORM_SCHEMA_NOT_FOUND";

  @ExceptionHandler(FormSchemaDataException.class)
  public ResponseEntity<DetailedErrorResponse> handleNoFormDataException(
      FormSchemaDataException exception) {
    log.warn("No form data", exception);
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(newDetailedResponse(FORM_SCHEMA_NOT_FOUND, exception));
  }

  @ExceptionHandler(FormDataRepositoryCommunicationException.class)
  public ResponseEntity<DetailedErrorResponse> handleFormDataRepositoryCommunicationException(
      FormDataRepositoryCommunicationException exception) {
    log.error("Error during communication with repository", exception);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(newDetailedResponse(RUNTIME_ERROR, exception));
  }

  @ExceptionHandler(FormSchemaValidationException.class)
  public ResponseEntity<DetailedErrorResponse> handleFormSchemaValidationException(
      FormSchemaValidationException exception) {
    log.warn("Form validation exception", exception);

    var detailedErrorResponse = newDetailedResponse(FORM_VALIDATION_EXCEPTION,
        exception);
    detailedErrorResponse.setErrors(exception.getValidationErrors());

    return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
        .body(detailedErrorResponse);
  }


  private DetailedErrorResponse newDetailedResponse(String code, Exception exception) {
    var response = new DetailedErrorResponse();
    response.setTraceId(MDC.get(TRACE_ID.getHeaderName()));
    response.setCode(code);
    response.setDetails(exception.getMessage());

    return response;
  }

}
