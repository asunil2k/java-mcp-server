package com.mcp.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.*;
import java.io.InputStream;
import java.util.Set;

public class JsonSchemaValidatorUtil {
  private static final ObjectMapper MAPPER = new ObjectMapper();

  public static void validate(String schemaResourcePath, Object input) {
    try (InputStream is = JsonSchemaValidatorUtil.class.getResourceAsStream(schemaResourcePath)) {

      if (is == null)
        throw new RuntimeException("Schema not found: " + schemaResourcePath);
      JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
      com.fasterxml.jackson.databind.JsonNode schemaNode = MAPPER.readTree(is);
      JsonSchema schema = factory.getSchema(schemaNode);
      com.fasterxml.jackson.databind.JsonNode inputNode = MAPPER.valueToTree(input);
      Set<ValidationMessage> errs = schema.validate(inputNode);
      if (!errs.isEmpty()) {
        throw new RuntimeException("Validation failed: " + errs.iterator().next().getMessage());
      }
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }
}
