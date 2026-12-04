package io.boomerang.config;

import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import io.boomerang.attributes.CloudEventAttributeArgumentResolver;
import io.boomerang.attributes.TokenAttributeArgumentResolver;

@Configuration
public class AttributeConfig implements WebMvcConfigurer {

  @Override
  public void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
    argumentResolvers.add(new TokenAttributeArgumentResolver());
    argumentResolvers.add(new CloudEventAttributeArgumentResolver());
  }

  /**
   * The controllers and the CloudEvents code use the Jackson 2 JsonNode
   * (com.fasterxml.jackson.databind.JsonNode), but Spring Boot 4 registers the Jackson 3
   * converter by default, which cannot build that type (HTTP 500, InvalidDefinitionException).
   * Put a Jackson 2 converter first so @RequestBody JsonNode is read correctly.
   * TODO: migrate the webhook code to Jackson 3 and remove this.
   */
  @Override
  public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
    converters.add(0, new MappingJackson2HttpMessageConverter());
  }
}
