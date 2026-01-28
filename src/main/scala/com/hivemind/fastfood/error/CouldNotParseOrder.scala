package com.hivemind.fastfood.error

case class CouldNotParseOrder(error: String) extends ApplicationError(error)
