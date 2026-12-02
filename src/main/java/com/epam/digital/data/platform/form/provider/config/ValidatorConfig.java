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

package com.epam.digital.data.platform.form.provider.config;

import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import lombok.SneakyThrows;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;

@Configuration
public class ValidatorConfig {

  @Bean
  @SneakyThrows
  public Schema jsonSchema(
      @Value("${validator.schema.location}") String location,
      ResourceLoader resourceLoader) {
    var resource = resourceLoader.getResource(location);
    var registry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_4);
    return registry.getSchema(resource.getInputStream());
  }

  @Bean
  public JsonMapper jsonMapper() {
    return JsonMapper.builder().build();
  }

}