package com.hivemind.fastfood.ollama.model

import zio.json.*

case class OllamaErrorResponse(error: String) extends OllamaResponse {
  override def isSuccess: Boolean     = false
  override def responseString: String = ""
  override def errorMessage: String   = error
}

object OllamaErrorResponse {
  implicit val decoder: JsonDecoder[OllamaErrorResponse] = DeriveJsonDecoder.gen[OllamaErrorResponse]
  implicit val encoder: JsonEncoder[OllamaErrorResponse] = DeriveJsonEncoder.gen[OllamaErrorResponse]
}
