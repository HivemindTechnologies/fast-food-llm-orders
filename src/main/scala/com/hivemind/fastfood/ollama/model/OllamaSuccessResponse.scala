package com.hivemind.fastfood.ollama.model

import zio.json.*

import com.hivemind.fastfood.ollama.model.OllamaResponse

case class OllamaSuccessResponse(
  model: String,
  created_at: String,
  response: String,
  done: Boolean,
  done_reason: Option[String],
  context: Option[List[Int]],
  total_duration: Option[Long],
  load_duration: Option[Long],
  prompt_eval_count: Option[Int],
  prompt_eval_duration: Option[Long],
  eval_count: Option[Int],
  eval_duration: Option[Long],
) extends OllamaResponse {
  override def isSuccess: Boolean     = true
  override def errorMessage: String   = ""
  override def responseString: String = response
}

object OllamaSuccessResponse {
  implicit val decoder: JsonDecoder[OllamaSuccessResponse] = DeriveJsonDecoder.gen[OllamaSuccessResponse]
}
