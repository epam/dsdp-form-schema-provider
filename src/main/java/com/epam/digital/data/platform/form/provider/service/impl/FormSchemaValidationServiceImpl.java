/*
 * Copyright 2022 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.epam.digital.data.platform.form.provider.service.impl;

import com.epam.digital.data.platform.form.provider.dto.DuplicateDto;
import com.epam.digital.data.platform.form.provider.dto.ValidationError;
import com.epam.digital.data.platform.form.provider.exception.FormSchemaValidationException;
import com.epam.digital.data.platform.form.provider.service.FormSchemaValidationService;
import java.util.HashMap;
import java.util.Map;

import com.networknt.schema.Schema;
import com.networknt.schema.Error;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Service
public class FormSchemaValidationServiceImpl implements FormSchemaValidationService {

  private static final int PROPERTY_PATH_INDEX = 0;

  private final Schema schema;
  private final JsonMapper jsonMapper;

  public FormSchemaValidationServiceImpl(Schema schema, JsonMapper jsonMapper) {
    this.schema = schema;
    this.jsonMapper = jsonMapper;
  }

  @Override
  public Map<String, ValidationError> validate(String formSchemaData) {
    try {
      var jsonNode = jsonMapper.readTree(formSchemaData);
      var validationErrorMap = validateSchemaStructure(jsonNode);

      validationErrorMap.putAll(validateDuplications(formSchemaData));

      return validationErrorMap;
    } catch (JacksonException e) {
      throw new FormSchemaValidationException(
          "Error during form schema validation: schema is not valid", e);
    }
  }

  /**
   * Validates the form schema structure and returns errors mapped by the invalid field name.
   * The field name is taken from the property for {@code required} errors, otherwise
   * from the instance location (with the leading {@code "/"} stripped).
   */
  private Map<String, ValidationError> validateSchemaStructure(JsonNode jsonNode) {
    var validationMessages = schema.validate(jsonNode);
    Map<String, ValidationError> validationErrorMap = new HashMap<>();

    for (Error validationMessage : validationMessages) {
      String propertyWithError = null;

      if ("required".equals(validationMessage.getKeyword())) {
        propertyWithError = validationMessage.getProperty();
      }

      if (StringUtils.isBlank(propertyWithError)) {
        var instanceLocation = validationMessage.getInstanceLocation();
        if (instanceLocation != null) {
          String fullPath = instanceLocation.toString();
          propertyWithError = fullPath.startsWith("/") ? fullPath.substring(1) : fullPath;
        }
      }

      if (StringUtils.isNotBlank(propertyWithError)) {
        validationErrorMap.put(propertyWithError,
            ValidationError.builder()
                .path(propertyWithError)
                .massage(validationMessage.getMessage())
                .build());
      }
    }

    return validationErrorMap;
  }

  private Map<String, ValidationError> validateDuplications(String formSchemaData)
      throws JacksonException {
    var duplicateDto = jsonMapper.readValue(formSchemaData, DuplicateDto.class);
    return duplicateDto.getMessages();
  }
}
