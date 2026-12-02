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

package com.epam.digital.data.platform.form.provider.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.epam.digital.data.platform.form.provider.dto.ValidationError;
import com.epam.digital.data.platform.form.provider.exception.FormSchemaValidationException;
import com.epam.digital.data.platform.form.provider.service.impl.FormSchemaValidationServiceImpl;
import java.util.Map;

import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import lombok.SneakyThrows;
import org.assertj.core.api.Assertions;
import org.hamcrest.collection.IsMapWithSize;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ClassRelativeResourceLoader;
import org.springframework.core.io.ResourceLoader;
import tools.jackson.databind.json.JsonMapper;
import util.TestUtils;

@ExtendWith(MockitoExtension.class)
class FormSchemaValidationServiceTest {

  private static final String FORMS_JSON_SCHEMA = "classpath:schema/forms-schema.json";

  private final ResourceLoader resourceLoader = new ClassRelativeResourceLoader(getClass());
  FormSchemaValidationService formSchemaValidationService;

  @BeforeEach
  public void setUp() {
    this.formSchemaValidationService = new FormSchemaValidationServiceImpl(testJsonSchema(),
        JsonMapper.builder().build());
  }

  @ParameterizedTest
  @ValueSource(strings = {"valid-form.json", "valid-form-with-special-characters.json"})
  void shouldNotHaveErrors(String path) {
    var formData = TestUtils.getContent(path);

    var validationErrors = formSchemaValidationService.validate(formData);

    assertThat(validationErrors, is(IsMapWithSize.anEmptyMap()));
  }

  @Test
  void shouldBeValidationErrorsOnDuplicateName() {
    var formData = TestUtils.getContent("duplicate-properties-form.json");

    var validationErrors = formSchemaValidationService.validate(formData);
    System.err.println(validationErrors);
    assertThat(validationErrors, is(IsMapWithSize.aMapWithSize(4)));
  }

  @Test
  void shouldBeValidationErrorsOnMissedRequiredProperties() {
    var expectedErrors = Map.of("name", ValidationError.builder()
        .path("name")
        .massage("required property 'name' not found").build());
    var formData = TestUtils.getContent("missed-required-properties-form.json");

    var validationErrors = formSchemaValidationService.validate(formData);

    assertThat(validationErrors, is(IsMapWithSize.aMapWithSize(1)));
    assertEquals(expectedErrors, validationErrors);
  }

  @Test
  void shouldBeValidationErrorOnInvalidEnumValue() {
    var expectedErrors = Map.of("display", ValidationError.builder()
        .path("display")
        .massage("does not have a value in the enumeration [\"form\"]")
        .build());
    var formData = TestUtils.getContent("invalid-enum-value-form.json");

    var validationErrors = formSchemaValidationService.validate(formData);

    assertThat(validationErrors, is(IsMapWithSize.aMapWithSize(1)));
    assertEquals(expectedErrors, validationErrors);
  }

  @Test
  void shouldThrowFormSchemaValidationExceptionWhenBrokenStructure() {
    var formData = TestUtils.getContent("broken-structure-form.json");

    var exception = assertThrows(FormSchemaValidationException.class,
        () -> formSchemaValidationService.validate(formData));

    Assertions.assertThat(exception.getMessage())
        .isEqualTo("Error during form schema validation: schema is not valid");
  }

  @SneakyThrows
  public Schema testJsonSchema() {
    var resource = resourceLoader.getResource(FORMS_JSON_SCHEMA);
    var registry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_4);

    return registry.getSchema(resource.getInputStream());
  }
}