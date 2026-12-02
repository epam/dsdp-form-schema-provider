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

import com.epam.digital.data.platform.form.provider.dto.FormMetaDto;
import com.epam.digital.data.platform.form.provider.service.CardsService;
import lombok.SneakyThrows;
import net.minidev.json.JSONObject;
import net.minidev.json.JSONValue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.json.JsonMapper;
import util.TestUtils;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ControllerTest(CardsController.class)
class CardsControllerTest {

  private static final String BASE_URL = "/api/cards";

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private CardsService cardsService;

  private final JsonMapper jsonMapper = JsonMapper.builder().build();

  @Test
  @SneakyThrows
  void getSingleCard() {
    var form = (JSONObject) JSONValue.parse(TestUtils.getContent("valid-card.json").getBytes(
        StandardCharsets.UTF_8));
    when(cardsService.getCardByKey("show-entity")).thenReturn(form);

    mockMvc.perform(get(BASE_URL + "/{key}", form.getAsString("name")))
        .andExpectAll(
            status().isOk(),
            content().contentType(MediaType.APPLICATION_JSON),
            content().json(form.toJSONString()));
  }

  @Test
  @SneakyThrows
  void getCardsMetaList() {
    var cardsMetaList =
        List.of(
            FormMetaDto.builder().id("card-1-id").name("card-1-name").build(),
            FormMetaDto.builder().id("card-2-id").name("card-2-name").build());
    when(cardsService.getCardsMetaList()).thenReturn(cardsMetaList);

    mockMvc.perform(get(BASE_URL + "/meta"))
            .andExpectAll(
                    status().isOk(),
                    content().contentType(MediaType.APPLICATION_JSON),
                    content().json(jsonMapper.writeValueAsString(cardsMetaList)));
  }
}