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

  def test1: Spec[OllamaClient & AppConfig & Client, Exception] = test("First order test") {
    for {
      ollamaClient    <- ZIO.service[OllamaClient]
      testConfig      <- ZIO.service[AppConfig]
      debug            = testConfig.debug
      _               <- TestClock.adjust(30.seconds)
      firstOrderPrompt = "I want 2 cheeseburgers and 1 coke"
      prompt           = testConfig.createFastFoodPrompt(firstOrderPrompt)
      _               <- printIfDebug(s"Sending prompt: $firstOrderPrompt", debug)
      ollamaResponse  <- ollamaClient.sendPrompt(prompt)
      order           <- OrderJsonParser.parseOrder(ollamaResponse.responseString, debug)
      _               <- printIfDebug(s"Order: $order", debug)
    } yield checkOrderItems(order.items, List(OrderItem(1, 2), OrderItem(5, 1)))
  }

  def test2: Spec[OllamaClient & AppConfig & Client, Exception] = test("Second order test") {
    for {
      ollamaClient     <- ZIO.service[OllamaClient]
      testConfig       <- ZIO.service[AppConfig]
      debug             = testConfig.debug
      _                <- TestClock.adjust(30.seconds)
      secondOrderPrompt = "I'd like two cheeseburgers, and one pizza. For drink I'd like one ice tea and 2 cokes."
      prompt            = testConfig.createFastFoodPrompt(secondOrderPrompt)
      _                <- printIfDebug(s"Sending prompt: $secondOrderPrompt", debug)
      ollamaResponse   <- ollamaClient.sendPrompt(prompt)
      order            <- OrderJsonParser.parseOrder(ollamaResponse.responseString, debug)
      _                <- printIfDebug(s"Order: $order", debug)
    } yield checkOrderItems(order.items, List(OrderItem(1, 2), OrderItem(4, 1), OrderItem(6, 1), OrderItem(5, 2)))
  }

  private def provideDeps(test: Spec[OllamaClient & AppConfig & Client, Exception]): Spec[TestEnvironment, Any] =
    test.provide(AppConfig.testLayer, OllamaClient.live, Client.default)

  private val tests: List[Spec[TestEnvironment, Any]] = List(test1, test2).map(provideDeps)

  def spec: Spec[TestEnvironment, Any] = suite("Ollama client")(tests*)

  private def assertItemIsPresentWithQuantity(order: List[OrderItem], itemNumber: Int, quantity: Int): TestResult = {
    val maybeQuantity = order.find(_.item == itemNumber).map(_.quantity)
    assert(maybeQuantity)(equalTo(Option(quantity)))
  }

  private def checkOrderItems(order: List[OrderItem], expectedItems: List[OrderItem]): TestResult =
    expectedItems.map { case OrderItem(itemNumber, quantity) =>
      assertItemIsPresentWithQuantity(order, itemNumber, quantity)
    }.foldLeft(assertTrue(expectedItems.length == order.length))(_ && _)
}
