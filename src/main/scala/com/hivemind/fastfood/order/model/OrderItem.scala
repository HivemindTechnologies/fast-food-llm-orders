package com.hivemind.fastfood.order.model

import zio.json.*
import zio.json.ast.Json

case class OrderItem(
  item: Int,
  quantity: Int,
)
object OrderItem {
  implicit val decoder: JsonDecoder[OrderItem] = DeriveJsonDecoder.gen[OrderItem]
  implicit val encoder: JsonEncoder[OrderItem] = DeriveJsonEncoder.gen[OrderItem]
}
