package simulador;

public class SistemaParqueadero {

    // Parámetros del parqueadero (80 celdas en total: 4 zonas x 20 celdas)
    private static final int CELDAS_POR_ZONA = 20;
    private static final String[] ZONAS = {"A", "B", "C", "D"};

    private static final int INTERVALO_MEDICION_SEG = 2;
    private static final int TIEMPO_RESERVA_INICIAL_SEG = 10;
    private static final int TIEMPO_RESERVA_MINIMO_SEG = 5;
    private static final int TIEMPO_RESERVA_MAXIMO_SEG = 20;

    private static final int DURACION_SEG = 360;     // 2 ciclos de demanda de 180 s
    private static final long SEMILLA_VIVO = 42L;
    private static final int CORRIDAS_COMPARACION = 10;

    /**
     * Uso:
     *   (sin argumentos)  -> simulación en vivo con asignación DINAMICA
     *   fija              -> simulación en vivo con asignación FIJA
     *   comparar          -> corre varias simulaciones rápidas (sin esperas) FIJA vs DINAMICA
     */
    public static void main(String[] args) {
        String modo = args.length > 0 ? args[0].toLowerCase() : "";

        if (modo.equals("comparar")) {
            compararModos();
            return;
        }

        boolean dinamica = !modo.equals("fija");
        System.out.println("=== SIMULADOR DE GESTION DE PARQUEADERO (TGS) ===");
        System.out.printf("Duracion: %d s | Intervalo de medicion: %d s | Asignacion: %s%n",
                DURACION_SEG, INTERVALO_MEDICION_SEG, dinamica ? "DINAMICA" : "FIJA");

        Resumen resumen = new Resumen();
        ejecutar(dinamica, SEMILLA_VIVO, true, resumen);
        System.out.println("\n[SISTEMA] Simulacion finalizada.");
        resumen.imprimir(dinamica ? "DINAMICA" : "FIJA");
    }

    private static void compararModos() {
        System.out.printf("=== COMPARACION FIJA vs DINAMICA (%d corridas de %d s, semillas 1..%d) ===%n",
                CORRIDAS_COMPARACION, DURACION_SEG, CORRIDAS_COMPARACION);

        Resumen fija = new Resumen();
        Resumen dinamica = new Resumen();
        for (long semilla = 1; semilla <= CORRIDAS_COMPARACION; semilla++) {
            ejecutar(false, semilla, false, fija);
            ejecutar(true, semilla, false, dinamica);
        }
        fija.imprimir("FIJA");
        dinamica.imprimir("DINAMICA");
    }

    /** Corre una simulación completa y acumula las métricas en el resumen recibido. */
    private static void ejecutar(boolean dinamica, long semilla, boolean enVivo, Resumen resumen) {
        Parqueadero parqueadero = new Parqueadero("Parqueadero-Central", CELDAS_POR_ZONA, ZONAS);
        SensorParqueo sensor = new SensorParqueo(parqueadero);
        ControladorParqueo controlador = new ControladorParqueo(
                TIEMPO_RESERVA_INICIAL_SEG,
                TIEMPO_RESERVA_MINIMO_SEG,
                TIEMPO_RESERVA_MAXIMO_SEG,
                dinamica
        );
        EntornoParqueo entorno = new EntornoParqueo(parqueadero, controlador, semilla);

        resumen.corridas++;

        if (enVivo) {
            System.out.printf("Capacidad total: %d celdas%n", parqueadero.getCapacidadTotal());
        }

        for (int segundo = 1; segundo <= DURACION_SEG; segundo++) {
            if (enVivo) {
                try {
                    Thread.sleep(1000L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            entorno.actualizarUnSegundo();

            if (segundo % INTERVALO_MEDICION_SEG == 0) {
                MedicionParqueo medicion = sensor.tomarMedicion(INTERVALO_MEDICION_SEG);
                controlador.analizarYControlar(medicion);
                resumen.acumular(medicion);
                if (enVivo) {
                    imprimirReporte(segundo, parqueadero, entorno, medicion, controlador);
                }
            }
        }
    }

    private static void imprimirReporte(
            int segundoActual,
            Parqueadero parqueadero,
            EntornoParqueo entorno,
            MedicionParqueo medicion,
            ControladorParqueo controlador) {

        System.out.println("\n------------------------------------------------------------");
        System.out.printf("Tiempo simulado: %d s | Modo asignacion: %s | Limite reserva: %d s | Demanda: %.1f veh/s%n",
                segundoActual,
                controlador.isAsignacionDinamicaActiva() ? "DINAMICA" : "FIJA",
                controlador.getTiempoLimiteReservaActualSeg(),
                entorno.getTasaLlegadasActual());

        System.out.printf("Celdas: %d libres | %d reservadas | %d ocupadas (Total: %d) | Ocupacion: %.1f%%%n",
                medicion.getCeldasLibres(),
                medicion.getCeldasReservadas(),
                medicion.getCeldasOcupadas(),
                medicion.getCapacidadTotal(),
                controlador.getPorcentajeOcupacion());

        System.out.printf("Ventana: llegadas=%d | reservas=%d | confirmadas=%d | vencidas=%d | salidas=%d | rechazados=%d%n",
                medicion.getLlegadasEnVentana(),
                medicion.getReservasCreadasEnVentana(),
                medicion.getOcupacionesConfirmadasEnVentana(),
                medicion.getReservasVencidasEnVentana(),
                medicion.getSalidasEnVentana(),
                medicion.getRechazadosEnVentana());

        System.out.printf("Discrepancias: detectadas=%d | NO detectadas=%d%n",
                medicion.getDiscrepanciasEnVentana(),
                medicion.getDiscrepanciasNoDetectadasEnVentana());

        System.out.printf("Flujo entrada: %.1f veh/h | Flujo salida: %.1f veh/h | Busqueda prom: %.1f s%n",
                controlador.getFlujoEntradaPorHora(),
                controlador.getFlujoSalidaPorHora(),
                controlador.getTiempoPromedioBusquedaSeg());

        System.out.print("Zonas y camaras: ");
        for (String zona : parqueadero.getCamarasPorSector().keySet()) {
            double ocuZona = parqueadero.getOcupacionZona(zona) * 100.0;
            boolean camActiva = parqueadero.isCamaraSectorActiva(zona);
            System.out.printf("[%s: %.0f%% | Cam:%s] ", zona, ocuZona, camActiva ? "ON" : "OFF");
        }
        System.out.println();

        System.out.print("Celdas activas (placa): ");
        int mostradas = 0;
        for (Celda c : parqueadero.getCeldas()) {
            if (!c.estaLibre()) {
                System.out.printf("%s(%s:%s) ", c.getCodigo(), c.getEstado(), c.getPlacaAsignada());
                mostradas++;
                if (mostradas >= 8) {
                    System.out.print("...");
                    break;
                }
            }
        }
        if (mostradas == 0) {
            System.out.print("ninguna");
        }
        System.out.println();
    }

    /** Acumula las mediciones de una o varias corridas para mostrar un resumen final. */
    private static class Resumen {
        int corridas;
        int ventanas;
        double sumaOcupacion;
        double ocupacionMaxima;
        long llegadas;
        long confirmadas;
        long vencidas;
        long salidas;
        long rechazados;
        long discrepancias;
        long noDetectadas;
        double sumaBusquedaPonderada;

        void acumular(MedicionParqueo m) {
            ventanas++;
            sumaOcupacion += m.getPorcentajeOcupacion();
            ocupacionMaxima = Math.max(ocupacionMaxima, m.getPorcentajeOcupacion());
            llegadas += m.getLlegadasEnVentana();
            confirmadas += m.getOcupacionesConfirmadasEnVentana();
            vencidas += m.getReservasVencidasEnVentana();
            salidas += m.getSalidasEnVentana();
            rechazados += m.getRechazadosEnVentana();
            discrepancias += m.getDiscrepanciasEnVentana();
            noDetectadas += m.getDiscrepanciasNoDetectadasEnVentana();
            sumaBusquedaPonderada += m.getTiempoPromedioBusquedaSeg() * m.getOcupacionesConfirmadasEnVentana();
        }

        void imprimir(String etiqueta) {
            int n = Math.max(1, corridas);
            double ocupacionPromedio = ventanas == 0 ? 0.0 : sumaOcupacion / ventanas;
            double busquedaPromedio = confirmadas == 0 ? 0.0 : sumaBusquedaPonderada / confirmadas;

            System.out.printf("%n--- RESUMEN [%s] (promedio por corrida) ---%n", etiqueta);
            System.out.printf("Ocupacion promedio: %.1f%% | Ocupacion maxima: %.1f%%%n", ocupacionPromedio, ocupacionMaxima);
            System.out.printf("Llegadas: %.1f | Confirmadas: %.1f | Salidas: %.1f%n",
                    (double) llegadas / n, (double) confirmadas / n, (double) salidas / n);
            System.out.printf("Rechazados (lleno): %.1f | Reservas vencidas: %.1f%n",
                    (double) rechazados / n, (double) vencidas / n);
            System.out.printf("Tiempo de busqueda promedio: %.2f s%n", busquedaPromedio);
            System.out.printf("Discrepancias detectadas: %.1f | NO detectadas (camara caida): %.1f%n",
                    (double) discrepancias / n, (double) noDetectadas / n);
        }
    }
}
