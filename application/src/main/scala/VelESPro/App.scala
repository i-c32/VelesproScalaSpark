package VelESPro

import Parameters.Par
import org.apache.logging.log4j.{LogManager, Logger}
import org.apache.spark.sql.{DataFrame, SparkSession}
import org.apache.spark.sql.functions.current_timestamp

/**
 * @author ${Ivan}
 */
object App {

  val logger: Logger = LogManager.getLogger(this.getClass)

  /**
   * Inicializa la sesión de Spark.
   */
  def buildSparkSession(): SparkSession = {
    SparkSessionUtils.createSession("VelESPro")
  }

  /**
   * Ejecuta el procesamiento de datos de la molécula y simetría.
   *
   * @param inputPath      Ruta del archivo de entrada con los datos operacionales.
   * @param outputPath     Ruta base de salida para almacenar los resultados Parquet.
   * @param createMolecule Factoría para construir la instancia de Molecule.
   * @param createSimetria Factoría para construir la instancia de Simetria.
   * @param spark          Sesión de Spark inyectada implícitamente.
   */
  def run(
           inOpF: String,
           outputF: String,
           createMolecule: (String, SparkSession) => Molecule = (path, session) => new Molecule(path, session),
           createSimetria: (DataFrame, DataFrame) => Simetria = new Simetria(_, _)
         )(implicit spark: SparkSession): Unit = {

    // Se lee la molecula y se guardan los datos en dos dataframes
    logger.info(s"Iniciando procesamiento para la ruta de entrada: $inOpF")
    val rMol = createMolecule(inOpF, spark)

    // Se obtiene la simetria de la molecula
    logger.info("Se obtiene la simetria de la molecula")
    val sim = createSimetria(rMol.cAtF, rMol.molF)

    val molF1 = sim.molF.withColumn(Par.cTime, current_timestamp())

    //Se imprime los resultados como parquet
    molF1.coalesce(1).write.mode("overwrite").parquet(s"$outputF/molecules")
    rMol.cAtF.write.mode("overwrite").parquet(s"$outputF/atoms")
  }

  def main(args: Array[String]): Unit = {
    if (args.length != 2) {
      logger.error("Usage: VelESPro.App <input-config> <output-directory>")
      System.exit(1)
      return
    }

    val inputPath = args(0)
    val outputPath = args(1)

    val sparkSession = buildSparkSession()
    try {
      run(inputPath, outputPath)(sparkSession)
    } catch {
      case ex: Exception =>
        logger.error("Application failed", ex)
        throw ex
    } finally {
      sparkSession.stop()
    }

  }

}
