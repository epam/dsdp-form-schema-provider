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

import com.epam.digital.data.platform.form.provider.config.OpenApiConfig;
import com.epam.digital.data.platform.form.provider.dto.FormMetaDto;
import com.epam.digital.data.platform.form.provider.service.CardsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONObject;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@SecurityRequirement(name = OpenApiConfig.ACCESS_TOKEN_SECURITY_SCHEME)
@RestController
@Tag(description = "UI card schemas providing service", name = "card-schemas-providing-api")
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardsController {

  private final CardsService cardsService;

  @GetMapping("/meta")
  @Operation(
      summary = "Load short metadata of all cards",
      description =
          "### Endpoint purpose:\n This endpoint allows to download a list of cards with their " +
              "short metadata. Response is returned as a JSON list.",
      responses = {
          @ApiResponse(
              description = "Returns list of cards short metadata",
              responseCode = "200",
              content =
              @Content(
                  mediaType = MediaType.APPLICATION_JSON_VALUE,
                  schema = @Schema(implementation = String.class),
                  examples = {
                      @ExampleObject(
                          value =
                              """
                                  [
                                    {
                                      "id": "card-id-1",
                                      "name": "Card Id 1"
                                    },
                                    {
                                      "id": "card-id-2",
                                      "name": "Card Id 2"
                                    }
                                  ]
                                  """
                      )})),
          @ApiResponse(
              responseCode = "401",
              description = "User is not authorized to perform the operation",
              content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)),
          @ApiResponse(
              responseCode = "500",
              description = "Internal server error",
              content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE))
      })
  public List<FormMetaDto> getCardsMetadata() {
    var result = cardsService.getCardsMetaList();
    log.info("Retrieved {} cards metadata", result.size());
    return result;
  }

  @GetMapping("/{key}")
  @Operation(
      summary = "Download card by key",
      description =
          "### Endpoint purpose:\n This endpoint allows to download a card. The card is returned " +
              "as a JSON object. Difference from /api/forms/{key} is in additional checks on " +
              "fields, specific for cards",
      parameters = {
          @Parameter(
              name = "key",
              description = "Card key",
              in = ParameterIn.PATH,
              required = true,
              schema = @Schema(implementation = String.class))
      },
      responses = {
          @ApiResponse(
              description = "Returns uploaded card metadata",
              responseCode = "200",
              content =
              @Content(
                  mediaType = MediaType.APPLICATION_JSON_VALUE,
                  schema = @Schema(implementation = String.class),
                  examples = {
                      @ExampleObject(
                          value =
                              """
                                  {
                                    "title": "Test Card",
                                    "path": "test-card",
                                    "name": "test-card",
                                    "type": "card",
                                    "display": "form",
                                    "components": [
                                      {
                                        "type": "button",
                                        "label": "Submit",
                                        "key": "submit",
                                        "size": "md",
                                        "..."
                                      }
                                    ]
                                  }
                                  """
                      )})),
          @ApiResponse(
              responseCode = "401",
              description = "User is not authorized to get the card",
              content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)),
          @ApiResponse(
              responseCode = "403",
              description = "User does not have enough privileges to get a card",
              content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)),
          @ApiResponse(
              responseCode = "404",
              description = "Card Not Found",
              content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)),
          @ApiResponse(
              responseCode = "500",
              description = "Internal server error",
              content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE))
      })
  public ResponseEntity<JSONObject> getCard(@PathVariable("key") String key) {
    return ResponseEntity.ok()
        .contentType(MediaType.APPLICATION_JSON)
        .body(cardsService.getCardByKey(key));
  }
}
