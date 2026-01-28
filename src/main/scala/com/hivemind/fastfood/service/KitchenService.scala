package com.hivemind.fastfood.service

import com.hivemind.fastfood.order.model.Order
import zio.*
import com.hivemind.fastfood.error.*
import com.hivemind.fastfood.util.*

trait KitchenService {
  def processOrder(order: Order, debug: Boolean): IO[ApplicationError, Unit]
}

object KitchenServiceMockImpl extends KitchenService {
  override def processOrder(order: Order, debug: Boolean): IO[ApplicationError, Unit] =
    PrintUtils
      .printIfDebug(s"KITCHEN: Yes, chef! I'm preparing meal for order: $order", debug)
      .catchAll((error: Throwable) => ZIO.fail(KitchenError(error.getMessage)))
}
