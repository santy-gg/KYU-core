# KYU - Núcleo y Motor de Extensibilidad (`KYU-core`)

Módulo central de dominio de **KYU**, encargado de la lógica de negocio, la definición de contratos e interfaces y el descubrimiento dinámico de *plugins* en tiempo de ejecución.

Este repositorio contiene el núcleo desacoplado del sistema: no posee dependencias hacia la interfaz gráfica (`KYU-ui`) ni conoce las implementaciones concretas de las extensiones (`KYU-extensibilidad`), cumpliendo con el **Principio de Inversión de Dependencias (DIP)** y el **Principio Abierto/Cerrado (OCP)**.

---

## Arquitectura y Decisiones de Diseño

* **Carga Dinámica de Plugins (Reflection & ClassLoader):** Implementa un motor de descubrimiento capaz de inspeccionar directorios externos en tiempo de ejecución, cargar archivos compilados (`.class`) e instanciar dinámicamente aquellas clases que implementen los contratos definidos por el núcleo.
* **Separación de Responsabilidades (SRP) e Inyección/Fábricas:** La inicialización del sistema y el ciclo de vida de las estrategias están centralizados para evitar acoplamiento fuerte y duplicación de lógica (DRY).
* **Contratos Extensibles:** Define las interfaces base que permiten incorporar nuevas funcionalidades al ecosistema sin modificar ni recompilar el código fuente de `KYU-core` ni de `KYU-ui`.
* **Pruebas Unitarias:** Incluye suite de tests automatizados para validar el comportamiento del núcleo y la correcta resolución de extensiones.

### Ecosistema del Proyecto
El sistema completo se divide en tres repositorios independientes:
1. **`KYU-core`** *(Este repositorio)*: Núcleo del dominio, contratos base y motor de descubrimiento de plugins.
2. **`KYU-ui`**: Capa de presentación y punto de entrada de la aplicación.
3. **`KYU-extensibilidad`**: Implementaciones de estrategias/extensiones externas compilables de forma independiente.

---

## Estructura General del Módulo

  ```text
  KYU-core/
  ├── src/
  │   ├── main/java/...      # Interfaces/contratos, lógica de dominio, fábrica/inicializador y cargador de plugins
  │   └── test/java/...      # Pruebas unitarias del núcleo y descubrimiento dinámico
  ├── build.gradle           # Configuración de compilación, dependencias y empaquetado del artefacto
  └── gradlew / gradlew.bat  # Gradle Wrapper para construcción reproducible
  ```
### Compilación y Pruebas
Este módulo funciona como una librería/artefacto consumido por KYU-ui y como dependencia de compilación para KYU-extensibilidad.

## Requisitos Previos
JDK: Versión 17 o superior (ajustar según la versión definida en build.gradle).
