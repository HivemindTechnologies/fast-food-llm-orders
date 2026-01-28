package com.hivemind.fastfood.ollama.parser

import com.hivemind.fastfood.error.CouldNotParseOrder
import com.hivemind.fastfood.order.model.OrderItem
import com.hivemind.fastfood.order.model.Order
import com.hivemind.fastfood.util.PrintUtils.printIfDebug
import zio.*
import zio.json.*

object OrderJsonParser {
  def parseOrder(json: String, debug: Boolean = false): IO[CouldNotParseOrder, Order] =
    val result = for {
      _      <- printIfDebug(s"Parsing order: $json", debug)
      result <- ZIO.fromEither(json.fromJson[Order]).mapError(CouldNotParseOrder(_))
    } yield result
    result.catchAll((error: Throwable) => ZIO.fail(CouldNotParseOrder(error.getMessage)))
}
