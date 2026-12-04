# Simulador de Gestión de Parqueaderos (TGS)

Simulación en **Java** basada en la **Teoría General de Sistemas (TGS)** aplicando conceptos de **Programación Orientada a Objetos (POO)**, siguiendo el enfoque de simulación temporal discreta en consola (`Thread.sleep(1000L)`). El modelo representa un **Sistema Integral de Gestión de Parqueaderos** con capacidad de **80 celdas** distribuidas en 4 sectores, asignación vinculada a **placa vehicular**, sensores por celda, cámaras por sector y autorregulación de parámetros en ventanas periódicas de observación. La simulación incluye un perfil de demanda con picos, perturbaciones del entorno (caída de cámaras, conductores demorados, errores de lectura) y la posibilidad de que el conductor elija su propia celda o deje que el sistema la asigne automáticamente.

## Integrantes y contexto académico

* **Proyecto:** Sistema integral de gestión de parqueaderos basado en la Teoría General de Sistemas
* **Integrantes:** Daniela Jimenez Ruz, Gabriel Cifuentes Jordan, Estiben Yesid Martinez y Carlos Martinez Velasco
* **Programa:** Ingeniería de Sistemas — Universidad de Cartagena

## Enfoque sistémico del proyecto

Desde la perspectiva de TGS, el parqueadero se modela como un sistema abierto y adaptativo compuesto por subsistemas de detección (sensores por celda y cámaras por sector), procesamiento/asignación (reserva y control de tiempos) y monitoreo/reporte.

* **Asignación por placa:** Cada vehículo que ingresa es registrado con su placa que queda asociada a la celda `RESERVADA` y posteriormente `OCUPADA`, permitiendo trazabilidad y detección de discrepancias.
* **Asignación automática o selección del conductor:** El sistema puede asignar la celda de dos formas: **fija** (primera celda libre por orden: llena `A`, luego `B`, etc.) o **dinámica** (envía al vehículo a la zona menos ocupada para balancear la carga). Además, una fracción de los conductores (30 % por defecto) escoge su propia celda en pantalla; si su zona está llena, el sistema lo redirige automáticamente.
* **Detección por celda y sector:** Se consideran sensores por celda y cámaras por sector para verificar ocupación, apoyar la precisión del monitoreo y registrar discrepancias cuando una placa no coincide o ocurre una falla/error simulado. Con la cámara activa, la discrepancia se detecta; con la cámara caída solo opera el sensor de presencia y un error de placa **pasa sin ser detectado**.
* **Retroalimentación y autorregulación:** En cada ventana de medición, el controlador evalúa métricas de ocupación, flujos y búsqueda para ajustar dinámicamente el tiempo límite de reserva y mantener la estabilidad del sistema (homeostasis).
* **Entorno y perturbaciones:** El entorno introduce picos de demanda, caída periódica de una cámara, conductores que se demoran y pierden su reserva, conductores que terminan en una celda equivocada y errores de lectura de placa.

## Arquitectura de clases

La simulación corre en el hilo principal dentro de un ciclo que avanza un segundo simulado por iteración:

| Clase | Responsabilidad principal |
| :--- | :--- |
| `SistemaParqueadero` | Inicializa los parámetros (80 celdas en 4 zonas: `A`, `B`, `C`, `D` de 20 celdas cada una), ejecuta el ciclo principal (con `Thread.sleep(1000L)` en modo en vivo), imprime los reportes periódicos y el resumen final, y ofrece los modos de comparación. |
| `EntornoParqueo` | Avanza el tiempo cada segundo, genera llegadas aleatorias (Poisson) según el perfil de demanda, decide si el conductor elige su celda o la asigna el sistema, simula el tránsito hacia la celda, aplica las perturbaciones y confirma ocupaciones. |
| `Parqueadero` | Agrupa las celdas por sector, gestiona el estado de las cámaras por zona, controla reservas/ocupaciones/salidas, registra rechazos, selecciones manuales y discrepancias (detectadas y no detectadas), y acumula métricas de la ventana actual. |
| `Celda` | Representa cada puesto con su código, zona, estado (`LIBRE`, `RESERVADA`, `OCUPADA`), placa asignada y contadores de tiempo. |
| `EstadoCelda` | Enumeración de los posibles estados de una celda (`LIBRE`, `RESERVADA`, `OCUPADA`). |
| `SensorParqueo` | Toma una medición del estado y contadores acumulados del parqueadero en cada intervalo de observación y devuelve un objeto `MedicionParqueo`. |
| `MedicionParqueo` | Estructura de datos de solo lectura con los valores medidos y acumulados en la ventana de observación (incluye rechazados, selecciones manuales, redirecciones y discrepancias no detectadas). |
| `ControladorParqueo` | Calcula flujos de entrada/salida, porcentaje de ocupación y tiempo promedio de búsqueda, y ajusta el tiempo límite de reserva. |

## Dinámica de la simulación

**Ciclo de un vehículo:** llega → obtiene una celda (la elige o la asigna el sistema) → se desplaza con la reserva corriendo → confirma la ocupación al llegar (sensor + validación de placa) → permanece estacionado → sale y libera la celda. Si no hay celdas libres, el vehículo es **rechazado** (indicador de saturación).

**Perfil de demanda** (ciclo de 180 s, llegadas con distribución de Poisson):

| Fase | Segundos del ciclo | Llegadas |
| :--- | :--- | :--- |
| Valle | 0 – 59 | 0.5 veh/s |
| Pico | 60 – 119 | 1.8 veh/s |
| Media | 120 – 179 | 0.9 veh/s |

**Homeostasis:** cada 2 s simulados se mide el parqueadero y el controlador ajusta el límite de reserva (entre 5 y 20 s, inicia en 10 s):

* Ocupación **≥ 75 %**: se reduce 1 s para liberar cupos más rápido.
* Ocupación **< 40 %**: se aumenta 1 s para dar más margen al conductor.

**Tiempo de búsqueda:** corresponde al trayecto real del vehículo hasta su celda y depende de la congestión de la zona asignada, por lo que una asignación que reparte mejor la carga lo reduce. Si el trayecto supera el límite de reserva, la reserva vence y el vehículo se descarta.

**Perturbaciones del entorno:**

* La cámara de la zona `B` se cae entre los segundos 75 y 135 de cada ciclo.
* El 10 % de los conductores se demora (trayecto adicional de 8 a 16 s).
* El 4 % de los conductores termina en una celda distinta a la asignada.
* El 3 % de las lecturas de placa produce un error (falso positivo con cámara activa).

**Selección del conductor:** quien elige su celda prefiere la zona `A` (la más cercana a la entrada) el 60 % de las veces y una zona al azar el resto. Esto tiende a saturar la zona `A` y reduce la ventaja de la asignación dinámica.

## Indicadores reportados

Ocupación (promedio y máxima), llegadas, reservas (elegidas por el conductor y por el sistema), redirecciones por zona llena, ocupaciones confirmadas, reservas vencidas, salidas, vehículos rechazados, tiempo de búsqueda promedio, flujo de entrada/salida por hora y discrepancias de placa (detectadas y no detectadas).

## Modos de ejecución

`SistemaParqueadero` acepta un argumento opcional:

| Argumento | Descripción |
| :--- | :--- |
| *(ninguno)* | Simulación en vivo de 360 s con asignación **dinámica**. |
| `fija` | Simulación en vivo de 360 s con asignación **fija**. |
| `comparar` | Corre 10 simulaciones rápidas (sin esperas, semillas 1 a 10) por cada modo y muestra el resumen promedio de **fija vs. dinámica**. |
| `elecciones` | Corre la asignación dinámica con 0 %, 30 %, 60 % y 90 % de conductores que eligen su propia celda para medir cuánto afecta la selección manual. |

Las simulaciones usan semilla fija, por lo que son **reproducibles**; en la comparación ambos modos se prueban con las mismas semillas.


## Parámetros configurables

| Parámetro | Clase | Valor por defecto |
| :--- | :--- | :--- |
| Celdas por zona / zonas | `SistemaParqueadero` | 20 / `A`, `B`, `C`, `D` |
| Duración de la simulación | `SistemaParqueadero` | 360 s (2 ciclos de demanda) |
| Intervalo de medición | `SistemaParqueadero` | 2 s |
| Límite de reserva (inicial / mínimo / máximo) | `SistemaParqueadero` | 10 / 5 / 20 s |
| Corridas de comparación | `SistemaParqueadero` | 10 |
| Tasas de demanda y probabilidades de perturbación | `EntornoParqueo` | ver secciones anteriores |
| % de conductores que eligen su celda | `EntornoParqueo` | 30 % |

## Alcance de la simulación

Esta simulación es un modelo académico y conceptual: **no** incluye cobro de tarifas, pasarelas de pago, integración con semáforos/tráfico urbano externo ni instalación física a escala real. Tampoco modela cola de espera fuera del parqueadero ni reintentos de conductores rechazados, y solo simula fallas en las cámaras (los sensores IoT no fallan). Los tiempos de permanencia (30 a 90 s) son cortos a propósito para observar varios ciclos de demanda en pocos minutos.
