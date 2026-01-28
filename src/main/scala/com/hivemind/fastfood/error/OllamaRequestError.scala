package com.hivemind.fastfood.error

final case class OllamaRequestError(error: String) extends ApplicationError(error)
