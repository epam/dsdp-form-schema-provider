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

import com.epam.digital.data.platform.form.provider.controller.FormController;
import com.epam.digital.data.platform.form.provider.service.impl.FormSchemaProviderServiceImpl;
import com.epam.digital.data.platform.form.provider.util.Header;
import lombok.SneakyThrows;
import net.minidev.json.JSONObject;
import net.minidev.json.JSONValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import util.TestUtils;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
@ContextConfiguration(
    classes = {FormController.class, ApplicationExceptionHandler.class}
)
@AutoConfigureMockMvc(addFilters = false)
class ApplicationExceptionHandlerTest {

  static final String BASE_URL = "/api/forms";
  static final String TRACE_ID = "1";

  @Autowired
  MockMvc mockMvc;

  @MockitoBean
  FormSchemaProviderServiceImpl formSchemaProviderService;

  @BeforeEach
  void setUp() {
    MDC.put(Header.TRACE_ID.getHeaderName(), TRACE_ID);
  }

  @Test
  @SneakyThrows
  void shouldReturnRuntimeErrorOnGenericException() {
    var form = TestUtils.getContent("valid-form.json");
    doThrow(RuntimeException.class).when(formSchemaProviderService).saveForm(form);

    mockMvc.perform(post(BASE_URL)
            .content(form)
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isInternalServerError())
        .andExpectAll(
            jsonPath("$.traceId").value(is(TRACE_ID)),
            jsonPath("$.code").value(is("RUNTIME_ERROR")),
            jsonPath("$.message").value(is("Internal Server Error")),
            jsonPath("$.messageKey").value(is("500")),
            jsonPath("$.statusDetails").doesNotExist());
  }

  @Test
  @SneakyThrows
  void shouldReturnNoFormDataException() {
    when(formSchemaProviderService.getFormByKey(any())).thenThrow(new FormSchemaDataException("ERROR"));

    mockMvc.perform(get(BASE_URL + "/{key}", "test-key"))
        .andExpect(status().isNotFound())
        .andExpect(response ->
            assertInstanceOf(FormSchemaDataException.class, response.getResolvedException()))
        .andExpectAll(
            jsonPath("$.traceId").value(is(TRACE_ID)),
            jsonPath("$.code").value(is("FORM_SCHEMA_NOT_FOUND")),
            jsonPath("$.details").value(is("ERROR")));
  }

  @Test
  @SneakyThrows
  void shouldReturnAccessDeniedException() {
    when(formSchemaProviderService.getFormByKey(any())).thenThrow(AccessDeniedException.class);

    mockMvc.perform(get(BASE_URL + "/key", "test-key"))
        .andExpectAll(
            status().isForbidden(),
            jsonPath("$.traceId").value(is(TRACE_ID)),
            jsonPath("$.code").value(is("FORBIDDEN_OPERATION")),
            jsonPath("$.message").value(is("Forbidden")),
            jsonPath("$.messageKey").value(is("403")));
  }

  @Test
  @SneakyThrows
  void shouldReturnFormDataRepositoryCommunicationException() {
    when(formSchemaProviderService.getFormByKey(any())).thenThrow(
        FormDataRepositoryCommunicationException.class);

    mockMvc.perform(get(BASE_URL + "/key", "test-key"))
        .andExpectAll(
            status().isInternalServerError(),
            jsonPath("$.traceId").value(is(TRACE_ID)),
            jsonPath("$.code").value(is("RUNTIME_ERROR")));
  }

  @Test
  @SneakyThrows
  void shouldReturnFormSchemaValidationException() {
    var form = (JSONObject) JSONValue.parse(TestUtils.getContent("valid-form.json"));
    doThrow(FormSchemaValidationException.class).when(formSchemaProviderService).saveForm(any());

    mockMvc.perform(post(BASE_URL)
            .content(form.toJSONString())
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON))
        .andExpectAll(
            status().isUnprocessableContent(),
            jsonPath("$.traceId").value(is(TRACE_ID)),
            jsonPath("$.code").value(is("FORM_VALIDATION_EXCEPTION")));
  }

  @Test
  @SneakyThrows
  void shouldReturnMethodNotAllowedException() {
    var form = (JSONObject) JSONValue.parse(TestUtils.getContent("valid-form.json"));
    doThrow(FormSchemaValidationException.class).when(formSchemaProviderService).saveForm(any());

    mockMvc.perform(patch(BASE_URL)
            .content(form.toJSONString())
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON))
        .andExpectAll(
            status().isMethodNotAllowed(),
            jsonPath("$.traceId").value(is(TRACE_ID)),
            jsonPath("$.code").value(is("METHOD_NOT_ALLOWED")),
            jsonPath("$.message").value(is("Method Not Allowed")));
  }
}
