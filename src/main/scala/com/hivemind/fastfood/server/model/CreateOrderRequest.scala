package com.hivemind.fastfood.server.model

import zio.json.*
import zio.json.DecoderOps

case class CreateOrderRequest(orderText: String)

object CreateOrderRequest {
  implicit val decoder: JsonDecoder[CreateOrderRequest] = DeriveJsonDecoder.gen[CreateOrderRequest]
  implicit val encoder: JsonEncoder[CreateOrderRequest] = DeriveJsonEncoder.gen[CreateOrderRequest]
}
