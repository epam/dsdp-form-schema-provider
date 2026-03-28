/*
 * Copyright 2024 EPAM Systems.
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

package com.epam.digital.data.platform.form.provider.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.assertj.core.api.Assertions.assertThat;

import com.epam.digital.data.platform.form.provider.BaseIT;
import com.epam.digital.data.platform.form.provider.entity.FormSchema;
import lombok.SneakyThrows;
import net.minidev.json.JSONObject;
import net.minidev.json.JSONValue;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import util.TestUtils;

public class FormControllerIT extends BaseIT {

  static final String BASE_URL = "/api/forms";

  @Test
  @SneakyThrows
  public void shouldSaveForm() {
    var formData = (JSONObject) JSONValue.parse(TestUtils.getContent("valid-form.json"));

    var requestBuilder = post(BASE_URL)
        .content(formData.toJSONString())
        .contentType(MediaType.APPLICATION_JSON);

    performWithToken(requestBuilder, TOKEN)
        .andExpect(status().isCreated());
    assertThat(repository.count()).isGreaterThan(0);
  }

  @Test
  @SneakyThrows
  public void shouldGetForm() {
    var formData = (JSONObject) JSONValue.parse(TestUtils.getContent("valid-form.json"));

    saveToRepository(formData);

    var requestBuilder = get(BASE_URL + "/{key}", formData.getAsString("name"));

    performWithToken(requestBuilder, TOKEN).andExpectAll(
        status().isOk(),
        content().contentType(MediaType.APPLICATION_JSON),
        content().json(objectMapper.writeValueAsString(formData)));
  }

  @Test
  @SneakyThrows
  public void shouldUpdateForm() {
    var formData = (JSONObject) JSONValue.parse(TestUtils.getContent("valid-form.json"));
    var newTittle = "form-new-tittle";

    saveToRepository(formData);

    formData.put("title", newTittle);

    performWithToken(put(BASE_URL + "/{key}", formData.getAsString("name"))
        .content(formData.toJSONString())
        .contentType(MediaType.APPLICATION_JSON), TOKEN);

    var updatedFormData = repository.findById(formData.getAsString("name")).get().getFormData();
    var receivedObject = objectMapper.readValue(updatedFormData, JSONObject.class);

    assertThat(receivedObject.getAsString("title")).isEqualTo(newTittle);
  }

  @Test
  @SneakyThrows
  public void shouldDeleteForm() {
    var formData = (JSONObject) JSONValue.parse(TestUtils.getContent("valid-form.json"));

    saveToRepository(formData);

    performWithToken(delete(BASE_URL + "/{key}", formData.getAsString("name")), TOKEN);

    var result = repository.findById(formData.getAsString("name"));
    assertThat(result.isEmpty()).isTrue();
  }

  private void saveToRepository(JSONObject formData) {
    repository.save(FormSchema.builder()
        .id(formData.getAsString("name"))
        .formData(formData.toJSONString())
        .build());
  }

}
