package com.hivemind.fastfood.util

import zio.*
import zio.Console
import java.io.IOException

object PrintUtils {

  def printIfDebug(message: String, debug: Boolean): IO[IOException, Unit] =
    if debug
    then Console.printLine(s"\n\n$message\n\n")
    else ZIO.unit
}
