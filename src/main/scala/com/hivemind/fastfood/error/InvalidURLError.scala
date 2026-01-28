package com.hivemind.fastfood.error

case class InvalidURLError(message: String) extends ApplicationError(message)
