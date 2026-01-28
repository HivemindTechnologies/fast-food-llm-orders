package com.hivemind.fastfood.order.model

import zio.json.*
import zio.json.ast.Json

case class MenuItem(
  item: Int,
  description: String,
  price: BigDecimal,
)

object MenuItem {
  implicit val decoder: JsonDecoder[MenuItem] = DeriveJsonDecoder.gen[MenuItem]
  implicit val encoder: JsonEncoder[MenuItem] = DeriveJsonEncoder.gen[MenuItem]
}
