lazy val root = project
  .in(file("."))
  .settings(
    name         := "fast-food-llm-orders",
    organization := "com.hivemind",
    description  := "ZIO and Ollama LLM application POC",
    version      := "1.0.0",
    scalaVersion := "3.8.1",
  )

val ZIOVersion       = "2.1.16"
val ScalaTestVersion = "3.2.19"
val ZIOHttpVersion   = "3.1.0"

addCommandAlias("fmt", "all scalafmtSbt scalafmt test:scalafmt")

testFrameworks += new TestFramework("zio.test.sbt.ZTestFramework")

libraryDependencies ++= Seq(
  "dev.zio"            %% "zio"          % ZIOVersion,
  "dev.zio"            %% "zio-streams"  % ZIOVersion,
  "dev.zio"            %% "zio-http"     % ZIOHttpVersion,
  "io.github.cdimascio" % "dotenv-java"  % "3.2.0",
  "dev.zio"            %% "zio-test"     % ZIOVersion       % "test",
  "dev.zio"            %% "zio-test-sbt" % ZIOVersion       % "test",
  "org.scalactic"      %% "scalactic"    % ScalaTestVersion,
  "org.scalatest"      %% "scalatest"    % ScalaTestVersion % "test",
)

resolvers += "Artima Maven Repository" at "https://repo.artima.com/releases"

scalacOptions ++= Seq(
  "-deprecation",   // emit warning and location for usages of deprecated APIs
  "-explain",       // explain errors in more detail
  "-explain-types", // explain type errors in more detail
  "-feature",       // emit warning and location for usages of features that should be imported explicitly
  "-indent",        // allow significant indentation.
  "-new-syntax",    // require `then` and `do` in control expressions.
  "-print-lines",   // show source code line numbers.
  "-unchecked",     // enable additional warnings where generated code depends on assumptions
//  "-Ykind-projector", // allow `*` as wildcard to be compatible with kind projector
  "-Xmigration",    // warn about constructs whose behavior may have changed since version
)
