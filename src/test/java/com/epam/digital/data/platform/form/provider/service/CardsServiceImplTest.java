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

package com.epam.digital.data.platform.form.provider.service;

import com.epam.digital.data.platform.form.provider.entity.FormSchema;
import com.epam.digital.data.platform.form.provider.exception.FormDataRepositoryCommunicationException;
import com.epam.digital.data.platform.form.provider.exception.FormSchemaDataException;
import com.epam.digital.data.platform.form.provider.repository.FormRepository;
import com.epam.digital.data.platform.form.provider.service.impl.CardsServiceImpl;
import net.minidev.json.JSONObject;
import net.minidev.json.JSONValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import util.TestUtils;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
class CardsServiceImplTest {

  @MockitoBean
  private FormRepository repository;

  private CardsService cardsService;

  @BeforeEach
  void init() {
    this.cardsService = new CardsServiceImpl(repository);
  }

  @WithMockUser(authorities = "officer")
  @Test
  void validGetCardByKey() {
    var form = (JSONObject) JSONValue.parse(TestUtils.getContent("valid-card.json"));
    String formName = form.getAsString("name");
    var formSchema =
        FormSchema.builder()
            .id("show-entity")
            .type("card")
            .roles(List.of("citizen", "officer"))
            .formData(form.toJSONString())
            .build();
    when(repository.findById(formName)).thenReturn(Optional.of(formSchema));

    JSONObject formByKey = cardsService.getCardByKey(formName);

    assertEquals(form, formByKey);
  }

  @WithMockUser(authorities = "officer")
  @Test
  void getNonCardByIdShouldThrowNoFormDataException() {
    var form = (JSONObject) JSONValue.parse(TestUtils.getContent("valid-card.json"));
    String formName = form.getAsString("name");
    var formSchema = FormSchema.builder().id("show-entity")
            .type("form")
            .formData(form.toJSONString()).build();
    when(repository.findById(formName)).thenReturn(Optional.of(formSchema));

    var exception = assertThrows(FormSchemaDataException.class,
            () -> cardsService.getCardByKey("show-entity"));

    assertThat(exception.getMessage())
        .isEqualTo("Card with the specified key 'show-entity' is not found.");
  }

  @Test
  void getByKeyShouldThrowNoFormDataExceptionIfNonExist() {
    var key = "test-key";
    when(repository.findById(any())).thenReturn(Optional.empty());

    var exception = assertThrows(FormSchemaDataException.class,
        () -> cardsService.getCardByKey(key));

    assertThat(exception.getMessage())
        .isEqualTo("Card with the specified key 'test-key' is not found.");
  }

  @Test
  void getCardByKeyShouldThrowFormDataRepositoryCommunicationException() {
    when(repository.findById("key")).thenThrow(new RuntimeException());

    var exception = assertThrows(FormDataRepositoryCommunicationException.class,
        () -> cardsService.getCardByKey("KEY"));

    assertThat(exception.getMessage()).isEqualTo("Error during storage invocation");
  }

  @WithMockUser(authorities = "system-user")
  @Test
  void getCardByKeyShouldThrowAccessDeniedIfNoRolesFromCardInUser() {
    var form = (JSONObject) JSONValue.parse(TestUtils.getContent("valid-card.json"));
    String formName = form.getAsString("name");
    var formSchema = FormSchema.builder().id("show-entity")
            .type("card")
            .roles(List.of("citizen", "officer"))
            .formData(form.toJSONString()).build();
    when(repository.findById(formName)).thenReturn(Optional.of(formSchema));

    var exception =
        assertThrows(AccessDeniedException.class, () -> cardsService.getCardByKey(formName));

    assertThat(exception.getMessage())
        .isEqualTo("User does not have enough privileges to access card 'show-entity'");
  }

  @WithMockUser(authorities = "officer")
  @Test
  void validGetCardsMetadataList() {
    var form = (JSONObject) JSONValue.parse(TestUtils.getContent("valid-card.json"));
    var formSchema =
            FormSchema.builder()
                    .id("show-entity")
                    .title("show-entity")
                    .type("card")
                    .roles(List.of("citizen", "officer"))
                    .showOnCardList(true)
                    .formData(form.toJSONString())
                    .build();
    when(repository.findByTypeAndShowOnCardListOrderByTitle("card", true))
        .thenReturn(Collections.singletonList(formSchema));

    var expectedCardList = cardsService.getCardsMetaList();

    assertThat(expectedCardList).hasSize(1);
    assertThat(expectedCardList.get(0).getId()).isEqualTo("show-entity");
    assertThat(expectedCardList.get(0).getName()).isEqualTo("show-entity");
  }

  @WithMockUser(authorities = "system-user")
  @Test
  void expectEmptyCardsListIfNoMatchingRoles() {
    var form = (JSONObject) JSONValue.parse(TestUtils.getContent("valid-card.json"));
    var formSchema =
            FormSchema.builder()
                    .id("show-entity")
                    .title("show-entity")
                    .type("card")
                    .roles(List.of("citizen", "officer"))
                    .showOnCardList(true)
                    .formData(form.toJSONString())
                    .build();
    when(repository.findByTypeAndShowOnCardListOrderByTitle("card", true))
            .thenReturn(Collections.singletonList(formSchema));

    var expectedCardList = cardsService.getCardsMetaList();

    assertThat(expectedCardList).isEmpty();
  }

  @WithMockUser(authorities = "officer")
  @Test
  void expectEmptyCardsListIfNoCardsInDb() {
    when(repository.findByTypeAndShowOnCardListOrderByTitle("card", true))
            .thenReturn(Collections.emptyList());

    var expectedCardList = cardsService.getCardsMetaList();

    assertThat(expectedCardList).isEmpty();
  }
}