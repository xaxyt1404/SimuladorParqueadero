package simulador;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class EntornoParqueo {

    // ---- Perfil de demanda (ciclo de 180 s) ----
    private static final int CICLO_SEG = 180;
    private static final double TASA_VALLE = 0.5;   // veh/s, segundos 0-59
    private static final double TASA_PICO = 1.8;    // veh/s, segundos 60-119 (pico de demanda)
    private static final double TASA_MEDIA = 0.9;   // veh/s, segundos 120-179

    // ---- Perturbaciones ----
    private static final int CAMARA_CAE_EN_SEG = 75;       // dentro del ciclo
    private static final int CAMARA_VUELVE_EN_SEG = 135;   // dentro del ciclo
    private static final double PROB_CONDUCTOR_DEMORADO = 0.10;
    private static final double PROB_CELDA_EQUIVOCADA = 0.04;
    private static final double PROB_ERROR_LECTURA = 0.03;

    private static class VehiculoEnTransito {
        final String placaReserva;
        final String placaLlegada;
        final Celda celdaAsignada;
        final int segundosTrayecto;
        final int permanenciaObjetivoSeg;
        int segundosRestantes;

        VehiculoEnTransito(String placaReserva, String placaLlegada, Celda celdaAsignada,
                           int segundosTrayecto, int permanenciaObjetivoSeg) {
            this.placaReserva = placaReserva;
            this.placaLlegada = placaLlegada;
            this.celdaAsignada = celdaAsignada;
            this.segundosTrayecto = segundosTrayecto;
            this.segundosRestantes = segundosTrayecto;
            this.permanenciaObjetivoSeg = permanenciaObjetivoSeg;
        }
    }

    private final Parqueadero parqueadero;
    private final ControladorParqueo controlador;
    private final Random random;
    private final List<VehiculoEnTransito> enTransito;
    private final String zonaConCamaraInestable;
    private int contadorPlacas;
    private int segundoActual;

    public EntornoParqueo(Parqueadero parqueadero, ControladorParqueo controlador) {
        this(parqueadero, controlador, System.nanoTime());
    }

    public EntornoParqueo(Parqueadero parqueadero, ControladorParqueo controlador, long semilla) {
        this.parqueadero = parqueadero;
        this.controlador = controlador;
        this.random = new Random(semilla);
        this.enTransito = new ArrayList<>();
        this.contadorPlacas = 100;
        this.segundoActual = 0;

        // La perturbación de cámara se aplica a la segunda zona (o a la primera si solo hay una)
        String elegida = null;
        int i = 0;
        for (String zona : parqueadero.getCamarasPorSector().keySet()) {
            if (elegida == null || i == 1) {
                elegida = zona;
            }
            i++;
        }
        this.zonaConCamaraInestable = elegida;
    }

    private String generarPlaca() {
        contadorPlacas++;
        char l1 = (char) ('A' + random.nextInt(26));
        char l2 = (char) ('A' + random.nextInt(26));
        char l3 = (char) ('A' + random.nextInt(26));
        return String.format("%c%c%c-%03d", l1, l2, l3, contadorPlacas);
    }

    /** Tasa esperada de llegadas (veh/s) según la fase del ciclo de demanda. */
    public double getTasaLlegadasActual() {
        int s = segundoActual % CICLO_SEG;
        if (s < 60) {
            return TASA_VALLE;
        } else if (s < 120) {
            return TASA_PICO;
        }
        return TASA_MEDIA;
    }

    public int getSegundoActual() {
        return segundoActual;
    }

    /** Muestreo de Poisson (algoritmo de Knuth): número de llegadas en 1 segundo. */
    private int muestrearPoisson(double lambda) {
        double limite = Math.exp(-lambda);
        int k = 0;
        double p = 1.0;
        do {
            k++;
            p *= random.nextDouble();
        } while (p > limite);
        return k - 1;
    }

    private void aplicarPerturbaciones() {
        int s = segundoActual % CICLO_SEG;
        boolean camaraCaida = s >= CAMARA_CAE_EN_SEG && s < CAMARA_VUELVE_EN_SEG;
        parqueadero.setCamaraSectorActiva(zonaConCamaraInestable, !camaraCaida);
    }

    /** La reserva sigue siendo de este vehículo (la celda pudo vencer y ser reasignada a otro). */
    private boolean reservaVigente(VehiculoEnTransito v) {
        return v.celdaAsignada.getEstado() == EstadoCelda.RESERVADA
                && v.placaReserva.equalsIgnoreCase(v.celdaAsignada.getPlacaAsignada());
    }

    public void actualizarUnSegundo() {
        segundoActual++;

        // 0. Perturbaciones externas (falla/recuperación de cámara)
        aplicarPerturbaciones();

        // 1. Avanza el reloj de las celdas (vence reservas y libera vehículos que terminaron su estancia)
        parqueadero.avanzarTiempo(controlador.getTiempoLimiteReservaActualSeg());

        // 2. Mueve los vehículos en tránsito; los que pierden su reserva se descartan,
        //    y los que completan su trayecto confirman ocupación.
        Iterator<VehiculoEnTransito> it = enTransito.iterator();
        while (it.hasNext()) {
            VehiculoEnTransito v = it.next();
            if (!reservaVigente(v)) {
                it.remove(); // reserva vencida antes de llegar
                continue;
            }
            v.segundosRestantes--;
            if (v.segundosRestantes <= 0) {
                boolean errorLectura = random.nextDouble() < PROB_ERROR_LECTURA;
                parqueadero.confirmarOcupacion(
                        v.celdaAsignada,
                        v.placaLlegada,
                        v.permanenciaObjetivoSeg,
                        v.segundosTrayecto,
                        errorLectura
                );
                it.remove();
            }
        }

        // 3. Nuevas llegadas (Poisson según el perfil de demanda)
        int llegadas = muestrearPoisson(getTasaLlegadasActual());
        for (int i = 0; i < llegadas; i++) {
            parqueadero.registrarLlegada();
            String placa = generarPlaca();
            Celda asignada = parqueadero.asignarCelda(placa, controlador.isAsignacionDinamicaActiva());

            if (asignada == null) {
                parqueadero.registrarRechazo(); // parqueadero lleno
                continue;
            }

            // El tiempo de búsqueda/trayecto depende de la congestión de la zona asignada,
            // y algunos conductores se demoran (pueden perder la reserva).
            double ocupacionZona = parqueadero.getOcupacionZona(asignada.getZona());
            int trayecto = 2 + random.nextInt(3) + (int) Math.round(ocupacionZona * 5);
            if (random.nextDouble() < PROB_CONDUCTOR_DEMORADO) {
                trayecto += 8 + random.nextInt(9);
            }

            int permanencia = 30 + random.nextInt(61); // 30 a 90 s simulados

            // Pequeña probabilidad de que el conductor termine en una celda distinta a la asignada
            String placaLlegada = random.nextDouble() < PROB_CELDA_EQUIVOCADA ? generarPlaca() : placa;

            enTransito.add(new VehiculoEnTransito(placa, placaLlegada, asignada, trayecto, permanencia));
        }
    }
}
