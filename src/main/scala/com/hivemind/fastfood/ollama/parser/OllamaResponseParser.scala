package com.hivemind.fastfood.ollama.parser

import com.hivemind.fastfood.error.OllamaResponseError
import com.hivemind.fastfood.ollama.model.{OllamaErrorResponse, OllamaResponse, OllamaSuccessResponse}
import zio.*
import zio.json.*

object OllamaResponseParser {
  def jsonStringToOllamaResponse(jsonString: String): IO[OllamaResponseError, OllamaResponse] = {
    val maybeSuccess: Option[OllamaSuccessResponse] = jsonString.fromJson[OllamaSuccessResponse].toOption
    val maybeResponse                               = maybeSuccess.orElse(jsonString.fromJson[OllamaErrorResponse].toOption)

    ZIO.fromOption(maybeResponse).mapError(_ => OllamaResponseError("Could not parse Ollama response"))
  }
}
