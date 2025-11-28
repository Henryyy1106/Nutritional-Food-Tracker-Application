ThisBuild / version := "0.1.0-SNAPSHOT"
ThisBuild / scalaVersion := "3.3.4"

lazy val root = (project in file("."))
  .settings(
    name := "NutritionalFoodTracker",

    // JavaFX native platform support
    libraryDependencies ++= {
      val osName = System.getProperty("os.name") match {
        case n if n.startsWith("Linux")   => "linux"
        case n if n.startsWith("Mac")     => "mac"
        case n if n.startsWith("Windows") => "win"
        case _                            => throw new Exception("Unknown platform!")
      }
      Seq("base", "controls", "fxml", "graphics", "media", "swing", "web")
        .map(m => "org.openjfx" % s"javafx-$m" % "21.0.4" classifier osName)
    },

    // ScalaFX binding
    libraryDependencies += "org.scalafx" %% "scalafx" % "21.0.0-R32",
    libraryDependencies += "com.typesafe.play" %% "play-json" % "2.10.4"
  )

// Optional: SBT Assembly Plugin (uncomment if packaging JAR later)
// import sbtassembly.AssemblyPlugin.autoImport._
// assembly / assemblyMergeStrategy := {
//   case PathList("META-INF", xs @ _*) => MergeStrategy.discard
//   case PathList("reference.conf")    => MergeStrategy.concat
//   case PathList(ps @ _*) if ps.last.endsWith(".class") => MergeStrategy.first
//   case _ => MergeStrategy.first
// }
