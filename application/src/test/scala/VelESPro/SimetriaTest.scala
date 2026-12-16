package VelESPro

import Parameters.Par
import org.apache.spark.sql.functions.{abs, col, expr}
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should._
import testUtils.ContextProvider

class SimetriaTest extends AnyFlatSpec with Matchers with ContextProvider {

  lazy val spark = spark2
  import spark.implicits._

  lazy val readmol = spark.read
    .option("header", Par.firstRowHeader)
    .option("delimiter", Par.delimite)
    .csv("src/test/resources/Input/simetry_coord.csv")
  // Se eliminan los espacios vacios y se convierte el array en un double.
  lazy val testmol = readmol.toDF(readmol.columns.map(_.trim): _*).withColumn(
    "Dist_at",
    expr("transform(split(regexp_replace(Dist_at, '\\\\[|\\\\]', ''), ','), x -> cast(trim(x) as double))")
  )

  lazy val testmolec = Seq(
    ("H2O")
  ).toDF("Name")

  "Simetria" should "obtain the inertia matrix" in {
    //val Eps = 1e-5

  }

}
