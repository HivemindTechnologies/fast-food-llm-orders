package com.hivemind.fastfood.main

import com.hivemind.fastfood.config.AppConfig
import com.hivemind.fastfood.error.RequestError
import com.hivemind.fastfood.order.model.OrderItem
import com.hivemind.fastfood.ollama.OllamaClient
import com.hivemind.fastfood.ollama.parser.OrderJsonParser
import com.hivemind.fastfood.server.*
import com.hivemind.fastfood.server.model.*
import com.hivemind.fastfood.util.PrintUtils.printIfDebug
import com.hivemind.fastfood.service.*
import zio.*
import zio.http.*
import zio.json.*
import zio.http.Client
import zio.http.Server
import zio.ExitCode
import zio.Console
import com.hivemind.fastfood.error.CouldNotParseOrder

object OrderServer extends ZIOAppDefault {
  type Env = Client & AppConfig

  private def createRoutes(ollamaClient: OllamaClient, createFastFoodPrompt: String => String, debug: Boolean): Routes[Env, Response] = Routes(
    Method.POST / "api" / "food" / "order" -> handler { (request: Request) =>
      val response = for {
        bodyString     <- request.body.asString.mapError((error: Throwable) => RequestError(error.getMessage))
        orderRequest   <- ZIO.fromEither(bodyString.fromJson[CreateOrderRequest]).mapError(RequestError(_))
        orderText       = orderRequest.orderText
        _              <- printIfDebug(s"Sending prompt:\n$orderText", debug)
        prompt          = createFastFoodPrompt(orderText)
        ollamaResponse <- ollamaClient.sendPrompt(prompt, debug)
        order          <- OrderJsonParser.parseOrder(ollamaResponse.responseString, debug)
        _              <- printIfDebug(s"Order received: $order", debug)
        _              <- KitchenServiceMockImpl.processOrder(order, debug)
        orderResponse   = CreateOrderResponse(success = true, message = "Order received and parsed successfully", parsedOrder = Some(order))
      } yield Response.json(orderResponse.toJson.toString())
      response.catchAll { (error: Throwable) =>
        val orderResponseJson =
          CreateOrderResponse(success = false, message = error.getMessage, parsedOrder = None).toJson.toString()

        error match {
          case _: RequestError =>
            ZIO.succeed(Response.json(orderResponseJson).status(Status.BadRequest))
          case _: Throwable    =>
            ZIO.succeed(Response.json(orderResponseJson).status(Status.InternalServerError))
        }
      }
    },
    Method.GET / "api" / ""                -> handler { (_: Request) =>
      Response.text("Hello, ZIO REST server!")
    },
    Method.ANY / ""                        -> handler { (_: Request) =>
      ZIO.succeed(Response.text("Not Found").status(Status.NotFound))
    },
  )

  override def run =
    (for {
      config       <- ZIO.service[AppConfig]
      ollamaClient <- ZIO.service[OllamaClient]
      serverFiber  <- Server.serve[Env](createRoutes(ollamaClient, config.createFastFoodPrompt, config.debug)).fork
      _            <- Console.printLine("Server running on http://localhost:8080.")
      _            <- Console.printLine("Press ENTER to shutdown...")
      _            <- Console.readLine
      _            <- serverFiber.interrupt
      _            <- Console.printLine("Shutting down server, please wait...")
    } yield ()).provide(Server.defaultWithPort(8080), AppConfig.live, OllamaClient.live, Client.default)
}
