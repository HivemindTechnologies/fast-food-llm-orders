package com.hivemind.fastfood.error

case class RequestError(message: String) extends ApplicationError(message)
