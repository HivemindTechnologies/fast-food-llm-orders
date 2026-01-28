package com.hivemind.fastfood.ollama

import com.hivemind.fastfood.config.AppConfig
import com.hivemind.fastfood.error.*
import com.hivemind.fastfood.util.PrintUtils.printIfDebug
import com.hivemind.fastfood.ollama.model.{OllamaResponse, OllamaSuccessResponse}
import com.hivemind.fastfood.ollama.parser.OllamaResponseParser
import zio.*
import zio.http.*

class OllamaClient(ollamaModelName: String) {

  /** Sends a JSON prompt to the Ollama API running on port 11434 and returns the response as a string.
    * @return
    *   A ZIO effect that yields the response string.
    */
  def sendPrompt(prompt: String, debug: Boolean = false): ZIO[Client, ApplicationError, OllamaSuccessResponse] =
    ZIO.scoped {
      for {
        client         <- ZIO.service[Client]
        response       <- makeRequest(client, prompt, debug)
        jsonString     <- transformBodyToString(response)
        _              <- printIfDebug(s"JSON response: $jsonString", debug).orDie
        ollamaResponse <- OllamaResponseParser.jsonStringToOllamaResponse(jsonString)
        stringResponse <- if ollamaResponse.isSuccess
                          then ZIO.succeed(ollamaResponse.asInstanceOf[OllamaSuccessResponse])
                          else ZIO.fail(OllamaResponseError(ollamaResponse.errorMessage))
      } yield stringResponse
    }

  private def getOllamaURL: IO[InvalidURLError, URL] =
    ZIO
      .fromEither(URL.decode("http://localhost:11434/api/generate"))
      .mapError((error: Throwable) => InvalidURLError(error.getMessage))

  private def makeRequest(client: Client, prompt: String, debug: Boolean = false): ZIO[Scope, ApplicationError, Response] = {
    val payload =
      s"""{
        "prompt": "$prompt",
        "model": "$ollamaModelName",
        "stream": false,
        "options": {
          "temperature": 0
        },
        "format": {
          "type": "object",
          "properties": {
            "items": {
              "type": "array",
              "items": {
                "type": "object",
                "properties": {
                  "item": { "type": "integer" },
                  "quantity": { "type": "integer" },
                  "itemDescription": { "type": "string" }
                },
                "required": ["item", "quantity"]
              }
            }
          },
          "required": ["items"]
        }
      }"""

    val mediaTypeJson = MediaType.forContentType("application/json").get
    for {
      url     <- getOllamaURL
      _       <- printIfDebug(s"Payload: $payload", debug).orDie
      request  = Request(
                   url = url,
                   method = Method.POST,
                   headers = Headers(Header.ContentType(mediaTypeJson), Header.Accept(mediaTypeJson)),
                   body = Body.fromString(payload),
                 )
      outcome <- client
                   .request(request)
                   .mapError((error: Throwable) => OllamaRequestError(error.getMessage))
    } yield outcome
  }

  private def transformBodyToString(response: Response): IO[OllamaResponseError, String] =
    response.body.asString
      .mapError((error: Throwable) => OllamaResponseError(error.getMessage))
}

object OllamaClient {
  def live: URLayer[AppConfig, OllamaClient] = ZLayer {
    for {
      testConfig <- ZIO.service[AppConfig]
    } yield new OllamaClient(testConfig.llmModel)
  }
}
