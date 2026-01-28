package com.hivemind.fastfood.config

import com.hivemind.fastfood.order.model.OrderItem
import com.hivemind.fastfood.order.model.Order
import com.hivemind.fastfood.order.model.MenuItem
import io.github.cdimascio.dotenv.Dotenv
import zio.{ULayer, ZLayer}

import scala.util.Try

case class AppConfig(llmModel: String, debug: Boolean) {
  def createFastFoodPrompt(prompt: String): String = {
    val fastFoodAgentPrompt = AppConfig.fastFoodAgentPrompt()
    s"$fastFoodAgentPrompt$prompt"
  }
}

object AppConfig {
  private val productionModel: String = "qwen2.5:14b"
  private val testModel: String       = "deepseek-v2:16b"

  private val dotEnvOption = Try(Dotenv.load()).toOption

  private def llmModelFromEnv: String = {
    val maybeModel = dotEnvOption.map(dotenv => dotenv.get("LLM_MODEL"))
    maybeModel.map(_.trim).filter(_.nonEmpty).getOrElse(productionModel)
  }

  private def debugFromEnv: Boolean = {
    val maybeDebugString = dotEnvOption.map(dotenv => dotenv.get("DEBUG"))

    def stringToBoolean(str: String): Boolean =
      Try(str.toBoolean).toOption.getOrElse(false)

    maybeDebugString
      .map(_.trim)
      .filter(_.nonEmpty)
      .map(stringToBoolean)
      .getOrElse(false)
  }

  private val menuMap: Map[Int, MenuItem] = Map(
    1 -> MenuItem(1, "Cheeseburger", 5.0),
    2 -> MenuItem(2, "Hamburger", 8.5),
    3 -> MenuItem(3, "Hotdog", 3.0),
    4 -> MenuItem(4, "Pizza", 10.0),
    5 -> MenuItem(5, "Coke", 1.5),
    6 -> MenuItem(6, "Ice tea", 2.0),
    7 -> MenuItem(7, "Water", 1.0),
  )

  private def descriptionsOfMenuItems: String =
    menuMap.keys.toList.sorted.map(i => s"      | - Menu Item #$i: ${menuMap(i).description}.").mkString("\n")

  private def fastFoodAgentPrompt(): String = {
    val prompt =
      """You are an agent that translates between natural language into orders
      | containing items from the menu and their quantity.
      | The menu contains the following items:
""" + descriptionsOfMenuItems + """
      |For each request in natural language, you need to specify an order,
      | that consists of a list of items in json format.
      |Each item in the list should have the following fields:
      |  - "item": number, the menu item number, the code of the menu item in the menu.
      |  - "quantity": number, the number of items of this type.
      | Please omit any other explanations and text, and only reply with the order JSON string.
      | This is the prompt for you to extract the order:
      |"""

    prompt.stripMargin.replaceAll("\n", "\\\\n").replaceAll("\"", "\\\\\"")
  }

  private val productionConfig: AppConfig =
    AppConfig(llmModel = llmModelFromEnv, debug = debugFromEnv)
  val live: ULayer[AppConfig]             = ZLayer.succeed(productionConfig)

  private val testConfig: AppConfig = AppConfig(llmModel = testModel, debug = true)
  val testLayer: ULayer[AppConfig]  = ZLayer.succeed(testConfig)
}
