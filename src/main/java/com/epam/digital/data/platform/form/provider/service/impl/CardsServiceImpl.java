/*
 * Copyright 2024 EPAM Systems.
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

package com.epam.digital.data.platform.form.provider.service.impl;

import com.epam.digital.data.platform.form.provider.dto.FormMetaDto;
import com.epam.digital.data.platform.form.provider.exception.FormDataRepositoryCommunicationException;
import com.epam.digital.data.platform.form.provider.exception.FormSchemaDataException;
import com.epam.digital.data.platform.form.provider.repository.FormRepository;
import com.epam.digital.data.platform.form.provider.service.CardsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONObject;
import net.minidev.json.JSONValue;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Service
public class CardsServiceImpl implements CardsService {

  private static final String CARD_TYPE = "card";

  private final FormRepository repository;

  @Override
  public JSONObject getCardByKey(String key) {
    var lowercaseKey = key.toLowerCase();
    var formSchema =
        execute(() -> repository.findById(lowercaseKey))
            .filter(schema -> CARD_TYPE.equals(schema.getType()))
            .orElseThrow(
                () ->
                    new FormSchemaDataException(
                        String.format(
                            "Card with the specified key '%s' is not found.", key)));
    var authentication = SecurityContextHolder.getContext().getAuthentication();
    if (!hasAccessToCard(authentication, formSchema.getRoles())) {
      throw new AccessDeniedException(String.format("User does not have enough privileges to access card '%s'", key));
    }
    var formSchemaData =
        new String(
            formSchema.getFormData().getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8);

    return JSONValue.parse(formSchemaData, JSONObject.class);
  }

  @Override
  public List<FormMetaDto> getCardsMetaList() {
    var authentication = SecurityContextHolder.getContext().getAuthentication();
    return execute(() -> repository.findByTypeAndShowOnCardListOrderByTitle(CARD_TYPE, true)).stream()
        .filter(f -> hasAccessToCard(authentication, f.getRoles()))
        .map(f -> new FormMetaDto(f.getId(), f.getTitle(), f.getDescription(), f.getIcon()))
        .collect(Collectors.toList());
  }

  private boolean hasAccessToCard(Authentication userAuthentication, List<String> allowedCardRoles) {
    if (Objects.isNull(allowedCardRoles) || allowedCardRoles.isEmpty()) {
      return true;
    }
    var userRoles = userAuthentication.getAuthorities().stream()
        .map(GrantedAuthority::getAuthority).toList();
    return userRoles.stream().anyMatch(allowedCardRoles::contains);
  }

  protected <T> T execute(Supplier<T> supplier) {
    try {
      return supplier.get();
    } catch (Exception e) {
      throw new FormDataRepositoryCommunicationException("Error during storage invocation", e);
    }
  }
}