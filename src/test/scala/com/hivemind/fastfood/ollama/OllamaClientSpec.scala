package com.hivemind.fastfood.ollama

import com.hivemind.fastfood.config.AppConfig
import com.hivemind.fastfood.error.RequestError
import com.hivemind.fastfood.order.model.OrderItem
import com.hivemind.fastfood.ollama.parser.OrderJsonParser
import com.hivemind.fastfood.util.PrintUtils.printIfDebug
import zio.*
import zio.http.*
import zio.test.*
import zio.test.Assertion.equalTo

object OllamaClientSpec extends ZIOSpecDefault {

  val test1: Spec[Scope, Throwable] = test("First order test") {
    val fixture = new TestConfiguration
    for {
      ollamaClient    <- fixture.clientIO
      debug            = fixture.testConfig.debug
      _               <- TestClock.adjust(30.seconds)
      firstOrderPrompt = "I want 2 cheeseburgers and 1 coke"
      prompt           = fixture.testConfig.fastFoodPrompt(firstOrderPrompt)
      _               <- printIfDebug(s"Sending prompt: $firstOrderPrompt", debug)
      ollamaResponse  <- ollamaClient.sendPrompt(prompt)
      order           <- OrderJsonParser.parseOrder(ollamaResponse.responseString, debug)
      _               <- printIfDebug(s"Order: $order", debug)
    } yield checkOrderItems(order.items, List(OrderItem(1, 2), OrderItem(5, 1)))
  }.provide(Client.default)

  val test2: Spec[Scope, Throwable] = test("Second order test") {
    val fixture = new TestConfiguration
    for {
      ollamaClient     <- fixture.clientIO
      debug             = fixture.testConfig.debug
      _                <- TestClock.adjust(30.seconds)
      secondOrderPrompt = "I'd like two cheeseburgers, and one pizza. For drink I'd like one ice tea and 2 cokes."
      prompt            = fixture.testConfig.fastFoodPrompt(secondOrderPrompt)
      _                <- printIfDebug(s"Sending prompt: $secondOrderPrompt", debug)
      ollamaResponse   <- ollamaClient.sendPrompt(prompt)
      order            <- OrderJsonParser.parseOrder(ollamaResponse.responseString, debug)
      _                <- printIfDebug(s"Order: $order", debug)
    } yield checkOrderItems(order.items, List(OrderItem(1, 2), OrderItem(4, 1), OrderItem(6, 1), OrderItem(5, 2)))
  }.provide(Client.default)

  def spec: Spec[TestEnvironment & Scope, Any] = suite("Ollama client")(test1, test2)

  private def assertItemIsPresentWithQuantity(order: List[OrderItem], itemNumber: Int, quantity: Int): TestResult = {
    val maybeQuantity = order.find(_.item == itemNumber).map(_.quantity)
    assert(maybeQuantity)(equalTo(Option(quantity)))
  }

  private def checkOrderItems(order: List[OrderItem], expectedItems: List[OrderItem]): TestResult =
    expectedItems.map { case OrderItem(itemNumber, quantity) =>
      assertItemIsPresentWithQuantity(order, itemNumber, quantity)
    }.foldLeft(assertTrue(expectedItems.length == order.length))(_ && _)
}

class TestConfiguration {
  lazy val testConfig: AppConfig                               = AppConfig.testConfig
  lazy val testConfigZLayer: ULayer[AppConfig]                 = ZLayer.succeed(testConfig)
  lazy val ollamaClientLayer: URLayer[AppConfig, OllamaClient] = OllamaClient.live

  lazy val clientIO: ZIO[Any, Throwable, OllamaClient] =
    ZIO
      .service[OllamaClient]
      .provide(
        testConfigZLayer,
        ollamaClientLayer,
      )
}
