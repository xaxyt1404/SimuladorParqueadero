# Simulador de Gestión de Parqueaderos (TGS)

Simulación en **Java** basada en la **Teoría General de Sistemas (TGS)** y orientada a la **Programación Orientada a Objetos (POO)**, siguiendo el enfoque de simulación temporal discreta en consola (`Thread.sleep(1000L)`). El modelo representa un **Sistema Integral de Gestión de Parqueaderos** con capacidad de **80 celdas** distribuidas en 4 sectores, asignación vinculada a **placa vehicular**, sensores por celda, cámaras por sector y autorregulación de parámetros en ventanas periódicas de observación.

## Integrantes y contexto académico

* **Proyecto:** Sistema integral de gestión de parqueaderos basado en la Teoría General de Sistemas
* **Integrantes:** Daniela Jimenez Ruz, Gabriel Cifuentes Jordan, Estiben Yesid Martinez y Carlos Martinez Velasco
* **Programa:** Ingeniería de Sistemas — Universidad de Cartagena

## Enfoque sistémico del proyecto

Desde la perspectiva de TGS, el parqueadero se modela como un sistema abierto y adaptativo compuesto por subsistemas de detección (sensores por celda y cámaras por sector), procesamiento/asignación (reserva y control de tiempos) y monitoreo/reporte.

* **Asignación por placa:** Cada vehículo que ingresa recibe o registra una placa que queda asociada a la celda `RESERVADA` y posteriormente `OCUPADA`, permitiendo trazabilidad y detección de discrepancias.
* **Detección por celda y sector:** Se consideran sensores por celda y cámaras por sector para verificar ocupación, apoyar la precisión del monitoreo y registrar discrepancias cuando una placa no coincide o ocurre una falla/error simulado.
* **Retroalimentación y autorregulación:** En cada ventana de medición, el controlador evalúa métricas de ocupación, flujos y búsqueda para ajustar dinámicamente el tiempo límite de reserva y mantener la estabilidad del sistema.

## Arquitectura de clases

La simulación corre en el hilo principal dentro de un ciclo que avanza un segundo simulado por iteración:

| Clase | Responsabilidad principal |
| :--- | :--- |
| `SistemaParqueadero` | Inicializa los parámetros (80 celdas en 4 zonas: `A`, `B`, `C`, `D` de 20 celdas cada una), ejecuta el ciclo principal con `Thread.sleep(1000L)` e imprime los reportes periódicos en consola. |
| `EntornoParqueo` | Avanza el tiempo cada segundo, genera llegadas aleatorias con placa, asigna celdas, simula el tránsito hacia la celda y confirma ocupaciones. |
| `Parqueadero` | Agrupa las celdas por sector, gestiona el estado de las cámaras por zona, controla reservas/ocupaciones/salidas y acumula métricas de la ventana actual. |
| `Celda` | Representa cada puesto con su código, zona, estado (`LIBRE`, `RESERVADA`, `OCUPADA`), placa asignada y contadores de tiempo. |
| `EstadoCelda` | Enumeración de los posibles estados de una celda (`LIBRE`, `RESERVADA`, `OCUPADA`). |
| `SensorParqueo` | Toma una medición del estado y contadores acumulados del parqueadero en cada intervalo de observación y devuelve un objeto `MedicionParqueo`. |
| `MedicionParqueo` | Estructura de datos de solo lectura con los valores medidos y acumulados en la ventana de observación. |
| `ControladorParqueo` | Calcula flujos de entrada/salida, porcentaje de ocupación y tiempo promedio de búsqueda, y ajusta el tiempo límite de reserva. |

## Cómo ejecutar en IntelliJ IDEA

1. Abre el proyecto en **IntelliJ IDEA**.
2. Verifica que las clases estén dentro del paquete `simulador` en la carpeta `src`.
3. Haz clic derecho sobre `SistemaParqueadero.java` y selecciona **Run 'SistemaParqueadero.main()'**.
4. Observa los reportes periódicos en la consola y detén la ejecución con el botón **Stop** cuando desees finalizar.

## Alcance de la simulación

Esta simulación es un modelo académico y conceptual: **no** incluye cobro de tarifas, pasarelas de pago, integración con semáforos/tráfico urbano externo ni instalación física a escala real.