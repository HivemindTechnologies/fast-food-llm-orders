package com.hivemind.fastfood.error

final case class OllamaResponseError(error: String) extends ApplicationError(error)
