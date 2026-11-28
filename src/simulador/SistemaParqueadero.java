package simulador;

public class SistemaParqueadero {

    public static void main(String[] args) {
        // Parámetros iniciales del parqueadero (80 celdas en total: 4 zonas x 20 celdas)
        int celdasPorZona = 20;
        String[] zonas = {"A", "B", "C", "D"};

        int intervaloMedicionSeg = 2;
        int tiempoReservaInicialSeg = 8;
        int tiempoReservaMinimoSeg = 4;
        int tiempoReservaMaximoSeg = 15;
        boolean asignacionDinamicaInicial = true;

        Parqueadero parqueadero = new Parqueadero("Parqueadero-Central", celdasPorZona, zonas);
        SensorParqueo sensor = new SensorParqueo(parqueadero);
        ControladorParqueo controlador = new ControladorParqueo(
                tiempoReservaInicialSeg,
                tiempoReservaMinimoSeg,
                tiempoReservaMaximoSeg,
                asignacionDinamicaInicial
        );
        EntornoParqueo entorno = new EntornoParqueo(parqueadero, controlador);

        int segundosTranscurridos = 0;

        System.out.println("=== SIMULADOR DE GESTION DE PARQUEADERO (TGS) ===");
        System.out.printf("Capacidad total: %d celdas | Intervalo de medicion: %d s%n",
                parqueadero.getCapacidadTotal(), intervaloMedicionSeg);

        while (true) {
            try {
                Thread.sleep(1000L);
                segundosTranscurridos++;

                entorno.actualizarUnSegundo();

                if (segundosTranscurridos % intervaloMedicionSeg == 0) {
                    MedicionParqueo medicion = sensor.tomarMedicion(intervaloMedicionSeg);
                    controlador.analizarYControlar(medicion);
                    imprimirReporte(segundosTranscurridos, parqueadero, medicion, controlador);
                }
            } catch (InterruptedException e) {
                System.out.println("\n[SISTEMA] Simulacion finalizada.");
                break;
            }
        }
    }

    private static void imprimirReporte(
            int segundoActual,
            Parqueadero parqueadero,
            MedicionParqueo medicion,
            ControladorParqueo controlador) {

        System.out.println("\n------------------------------------------------------------");
        System.out.printf("Tiempo simulado: %d s | Modo asignacion: %s | Limite reserva: %d s%n",
                segundoActual,
                controlador.isAsignacionDinamicaActiva() ? "DINAMICA" : "FIJA",
                controlador.getTiempoLimiteReservaActualSeg());

        System.out.printf("Celdas: %d libres | %d reservadas | %d ocupadas (Total: %d) | Ocupacion: %.1f%%%n",
                medicion.getCeldasLibres(),
                medicion.getCeldasReservadas(),
                medicion.getCeldasOcupadas(),
                medicion.getCapacidadTotal(),
                controlador.getPorcentajeOcupacion());

        System.out.printf("Ventana: llegadas=%d | reservas=%d | confirmadas=%d | vencidas=%d | salidas=%d | discrepancias=%d%n",
                medicion.getLlegadasEnVentana(),
                medicion.getReservasCreadasEnVentana(),
                medicion.getOcupacionesConfirmadasEnVentana(),
                medicion.getReservasVencidasEnVentana(),
                medicion.getSalidasEnVentana(),
                medicion.getDiscrepanciasEnVentana());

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
}