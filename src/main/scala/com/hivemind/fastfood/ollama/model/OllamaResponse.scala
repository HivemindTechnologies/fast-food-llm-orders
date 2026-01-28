package com.hivemind.fastfood.ollama.model

trait OllamaResponse {
  def isSuccess: Boolean
  def responseString: String
  def errorMessage: String
}
