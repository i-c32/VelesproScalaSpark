package VelESPro

import Parameters.Par
import org.apache.spark.sql.{DataFrame, SparkSession}

import java.io.FileNotFoundException
import java.nio.file.{Files, Paths}
import scala.io.Source
import scala.util.Using

class Error(spark: SparkSession) {

  def diffNMolec(nAtMole: Int, cIni: Int): Unit = {
    if (nAtMole != cIni) {
      val msg = if (nAtMole > cIni)
        "Number of atoms in config file is > number of atoms in coord file"
      else
        "Number of atoms in config file is < number of atoms in coord file"

      throw new IllegalArgumentException(msg)
    }
  }

  def checkFile(filename: String): String = {
    Using(scala.io.Source.fromFile(filename)) { source =>
      source.mkString
    }.recover {
      case _: FileNotFoundException =>
        throw new FileNotFoundException(
          s"ERROR_1001: The config file '$filename' does not exist or was not found in the folder."
        )
    }.get
  }

  def readcConfFile(filename:String): Either[String,DataFrame] = {
    val requestedPath = Paths.get(filename)
    val fullPath = (if (requestedPath.isAbsolute) requestedPath else Paths.get(Par.rutaBasis, filename)).toString
    if (Files.exists(Paths.get(fullPath))) {
      Right(spark.read.option("multiLine", true).json(fullPath))
    } else {
      val resource = Option(getClass.getClassLoader.getResourceAsStream(s"Basis_set/$filename"))
      resource match {
        case Some(stream) =>
          val json = Using.resource(Source.fromInputStream(stream, "UTF-8"))(_.mkString)
          import spark.implicits._
          Right(spark.read.option("multiLine", true).json(Seq(json).toDS()))
        case None =>
          Left(s"ERROR_1002: The basis file '$fullPath' does not exist or is not found in this folder.")
      }
    }
  }

}
