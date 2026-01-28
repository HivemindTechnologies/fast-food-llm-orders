package com.hivemind.fastfood.main

import com.hivemind.fastfood.config.AppConfig
import com.hivemind.fastfood.error.RequestError
import com.hivemind.fastfood.ollama.OllamaClient
import com.hivemind.fastfood.ollama.parser.OrderJsonParser
import com.hivemind.fastfood.util.PrintUtils.printIfDebug
import zio.http.*
import zio.*
import zio.json.EncoderOps

object ExamplePrompt extends ZIOAppDefault {
  private val sampleOrderPrompt = "I'd like two cheeseburgers, and one pizza. For drink I'd like one ice tea and 2 cokes."

  private val runApp: ZIO[Client & AppConfig & OllamaClient, Exception, Unit] =
    for {
      config         <- ZIO.service[AppConfig]
      ollamaClient   <- ZIO.service[OllamaClient]
      debug           = config.debug
      prompt          = config.createFastFoodPrompt(sampleOrderPrompt)
      _              <- printIfDebug(s"Sending prompt: $sampleOrderPrompt", debug)
      ollamaResponse <- ollamaClient
                          .sendPrompt(prompt)
      order          <- OrderJsonParser.parseOrder(ollamaResponse.responseString, debug)
      _              <- printIfDebug(s"Order received: ${order.items}", debug)
    } yield ()

  override def run: ZIO[ZIOAppArgs & Scope, Any, Any] = runApp.provide(AppConfig.testLayer, OllamaClient.live, Client.default)
}
