package com.hivemind.fastfood.order.model

import zio.json.*
import zio.json.ast.Json

final case class Order(
  items: List[OrderItem],
)

object Order {
  implicit val decoder: JsonDecoder[Order] = DeriveJsonDecoder.gen[Order]
  implicit val encoder: JsonEncoder[Order] = DeriveJsonEncoder.gen[Order]
}
