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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.epam.digital.data.platform.form.provider.BaseIT;
import com.epam.digital.data.platform.form.provider.dto.FormMetaDto;
import com.epam.digital.data.platform.form.provider.entity.FormSchema;
import com.epam.digital.data.platform.form.provider.repository.FormRepository;
import net.minidev.json.JSONObject;
import net.minidev.json.JSONValue;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import util.TestUtils;

public class CardControllerIT extends BaseIT {

  private static final String BASE_URL = "/api/cards";

  private static final String CARD_SCHEMA = "card";

  @Autowired
  private FormRepository formRepository;

  @Test
  @SneakyThrows
  void shouldGetSingleCard() {
    var form = (JSONObject) JSONValue.parse(TestUtils.getContent("valid-card.json").getBytes(
        StandardCharsets.UTF_8));

    saveToRepository(form, false, CARD_SCHEMA);

    performWithToken(get(BASE_URL + "/{key}", form.getAsString("name")), TOKEN)
        .andExpectAll(
            status().isOk(),
            content().contentType(MediaType.APPLICATION_JSON),
            content().json(form.toJSONString()));
  }

  @Test
  @SneakyThrows
  void shouldNotFoundCard() {
    var form = (JSONObject) JSONValue.parse(TestUtils.getContent("valid-form.json").getBytes(
        StandardCharsets.UTF_8));

    saveToRepository(form, false, "form");

    performWithToken(get(BASE_URL + "/{key}", form.getAsString("name")), TOKEN)
        .andExpectAll(
            status().isNotFound(),
            content().contentType(MediaType.APPLICATION_JSON));
  }

  @Test
  @SneakyThrows
  void shouldGetCardsMetaList() {
    var card = (JSONObject) JSONValue.parse(TestUtils.getContent("valid-card.json").getBytes(
        StandardCharsets.UTF_8));

    var form = (JSONObject) JSONValue.parse(TestUtils.getContent("valid-form.json").getBytes(
        StandardCharsets.UTF_8));

    saveToRepository(card, true, CARD_SCHEMA);
    saveToRepository(form, true, "form");

    var cardsMetaList =
        List.of(
            FormMetaDto.builder()
                .id(card.getAsString("name"))
                .name(card.getAsString("title"))
                .build());

    performWithToken(get(BASE_URL + "/meta"), TOKEN)
        .andExpectAll(
            status().isOk(),
            content().contentType(MediaType.APPLICATION_JSON),
            content().json(objectMapper.writeValueAsString(cardsMetaList)));
  }

  private void saveToRepository(JSONObject formData, Boolean showOnCardList, String schemaType) {
    repository.save(FormSchema.builder()
        .id(formData.getAsString("name"))
        .formData(formData.toJSONString())
        .type(schemaType)
        .title(formData.getAsString("title"))
        .showOnCardList(showOnCardList)
        .build());
  }

}
