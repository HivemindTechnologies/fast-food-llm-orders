package com.hivemind.fastfood.server.model

import com.hivemind.fastfood.order.model.Order
import zio.json.*
import zio.json.DecoderOps

final case class CreateOrderResponse(success: Boolean, message: String, parsedOrder: Option[Order])

object CreateOrderResponse {
  implicit val decoder: JsonDecoder[CreateOrderResponse] = DeriveJsonDecoder.gen[CreateOrderResponse]
  implicit val encoder: JsonEncoder[CreateOrderResponse] = DeriveJsonEncoder.gen[CreateOrderResponse]
}
