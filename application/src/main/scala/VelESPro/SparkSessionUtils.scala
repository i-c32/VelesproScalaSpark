package VelESPro

import org.apache.spark.SparkConf
import org.apache.spark.sql.SparkSession

object SparkSessionUtils {

  def createSession(appName: String, master: Option[String] = None): SparkSession = {
    val configuredMaster =
      master.orElse(new SparkConf().getOption("spark.master")).orElse(Some("local[*]"))
    val builder = SparkSession.builder().appName(appName)
    configuredMaster.foreach(builder.master)
    builder.getOrCreate()
  }
}
