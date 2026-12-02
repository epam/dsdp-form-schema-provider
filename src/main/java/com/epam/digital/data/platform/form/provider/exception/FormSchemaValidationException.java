/*
 * Copyright 2022 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package com.epam.digital.data.platform.form.provider.exception;

import com.epam.digital.data.platform.form.provider.dto.ValidationError;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class FormSchemaValidationException extends RuntimeException {

  private final transient Map<String, ValidationError> validationErrors;

  public FormSchemaValidationException(String message, Throwable cause) {
    super(message, cause);
    this.validationErrors = Collections.emptyMap();
  }

  public FormSchemaValidationException(String message,
      Map<String, ValidationError> validationErrors) {
    super(message);
    this.validationErrors = Map.copyOf(Objects.requireNonNullElse(validationErrors, Collections.emptyMap()));
  }
}
