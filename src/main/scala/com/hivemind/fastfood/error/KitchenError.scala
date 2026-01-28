package com.hivemind.fastfood.error

final case class KitchenError(message: String) extends ApplicationError(message)
