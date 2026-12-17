# VelESPro - Hartree-Fock Scala App

![Scala](https://img.shields.io/badge/Scala-2.13.18-red)
![Java](https://img.shields.io/badge/Java-25-blue)
![Apache Spark](https://img.shields.io/badge/Spark-4.3.0-orange)
![Maven](https://img.shields.io/badge/Maven-3.9.16-C71A22)
![Podman](https://img.shields.io/badge/Podman-Ready-892CA0)

Aplicación para el cálculo de **Hartree-Fock** implementada en **Scala** y **Apache Spark**, organizada en módulos Maven para moléculas, simetría y aplicación ejecutable.

---

## 🛠 Stack Tecnológico

*   **Lenguaje:** Scala 2.13.18 / Java 25 (Eclipse Temurin)
*   **Procesamiento Distribuido:** Apache Spark 4.3.0 (Core, SQL, MLlib)
*   **Gestor de Dependencias:** Maven 3.9.16
*   **Testing:** ScalaTest, Scoverage, Mockito
*   **Análisis de Código:** Integración con SonarCloud
*   **Contenedorización:** Podman (Fedora para desarrollo, Ubuntu Jammy JRE para producción)

---

## 🧩 Módulos

*   `molecule`: lectura y preparación de moléculas, coordenadas y basis sets.
*   `simetria`: tensores de inercia y operaciones de simetría; depende de `molecule`.
*   `application`: punto de entrada, ejecución Spark y pruebas; depende de ambos módulos.

El `pom.xml` de la raíz actúa como agregador Maven. Spark se marca como `provided`: Maven lo usa para compilar y probar, y en producción lo aporta `spark-submit`.

---

## 🏗 Arquitectura de Contenedores

El proyecto utiliza `compose.yaml` para orquestar dos entornos distintos:

### 1. Entorno de Desarrollo (`dev`)
Un contenedor basado en **Fedora** que incluye todas las herramientas necesarias sin ensuciar la máquina host:
*   Preinstalado con **Neovim**, Git, NodeJS, Java, Maven, Scala y Spark.
*   **Persistencia (Volúmenes):** Sincroniza el código fuente (`src/`), las configuraciones de Neovim (`.config/nvim`), el historial de bash y la caché de dependencias de Maven (`.data/.m2`) directamente con el host.
*   **Hot-reload:** Los cambios en tu IDE/editor local o dentro del contenedor se reflejan de inmediato gracias a los *bind mounts*.

### 2. Entorno de Producción (`prod`)
Una imagen final minimalista optimizada para despliegue:
*   Basada en `eclipse-temurin:21-jre-jammy` (Solo el Runtime de Java).
*   Incluye los binarios de Spark y el archivo `.jar` compilado de la aplicación (Fat JAR / Uber JAR).
*   Se elimina cualquier herramienta de construcción para reducir drásticamente el tamaño y los vectores de ataque.

---

## 🚀 Empezando (Getting Started)

### Prerrequisitos
*   [Podman](https://podman.io/) y `podman-compose` (o Docker y docker-compose equivalentes).

### Levantar el entorno de Desarrollo

1. Construye e inicia el contenedor de desarrollo en segundo plano:
   ```bash
   podman-compose up --build -d dev
   podman compose up -d dev # Si ya esta contruida
   ```

2. Accede a la terminal interactiva del contenedor:
   ```bash
   podman exec -it velespro_scala_dev /bin/bash
   ```
   *(Verás el prompt personalizado de `Velespro-Scala-dev`)*

3. Dentro del contenedor, compila el proyecto y descarga las dependencias (se guardarán en el volumen persistente `.data/.m2`):
   ```bash
   mvn -B clean verify
   ```

### Construir la imagen de Producción

El proceso de construcción compila el reactor Maven y empaqueta el JAR, que se ejecuta con `spark-submit`. La imagen de ejemplo usa `resources/Input/input1.vel` y escribe los Parquet en `output/`.

```bash
podman-compose build prod
podman-compose up -d prod
```

---

## 🔧 Comandos Útiles de Maven

Ejecutar desde dentro del contenedor `dev` (usando `-B` para modo Batch y evitar logs excesivos):

*   **Compilar todos los módulos:** `mvn -B compile`
*   **Ejecutar las pruebas (ScalaTest):** `mvn -B test`
*   **Empaquetar la aplicación:** `mvn -B clean package -DskipTests`
*   **Ejecutar fuera del contenedor:** `spark-submit --class VelESPro.App application/target/velespro-app.jar <config.vel> <directorio-salida>`

La creación de sesiones está centralizada en `SparkSessionUtils` dentro del módulo `application`; permite inyectar el `master` y usa `local[*]` como valor predeterminado. El nivel de logs se configura en `application/src/main/resources/log4j2.properties`: por defecto oculta logs inferiores a `WARN`, conserva los mensajes de VelESPro a nivel `INFO` y limita Spark a `ERROR`.

La aplicación escribe los resultados en `<directorio-salida>/molecules` y `<directorio-salida>/atoms`.

---

## 👨‍💻 Autor

*   **Iván González Veloso** (ic-32) - *Architect & Developer* - 
