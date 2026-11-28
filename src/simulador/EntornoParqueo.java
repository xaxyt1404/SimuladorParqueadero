package simulador;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class EntornoParqueo {
    private static class VehiculoEnTransito {
        final String placa;
        final Celda celdaAsignada;
        final int segundosRestantesHastaLlegar;
        final int permanenciaObjetivoSeg;
        final int segundosBusquedaEstimados;

        VehiculoEnTransito(String placa, Celda celdaAsignada, int segundosRestantesHastaLlegar, int permanenciaObjetivoSeg, int segundosBusquedaEstimados) {
            this.placa = placa;
            this.celdaAsignada = celdaAsignada;
            this.segundosRestantesHastaLlegar = segundosRestantesHastaLlegar;
            this.permanenciaObjetivoSeg = permanenciaObjetivoSeg;
            this.segundosBusquedaEstimados = segundosBusquedaEstimados;
        }
    }

    private final Parqueadero parqueadero;
    private final ControladorParqueo controlador;
    private final Random random;
    private final List<VehiculoEnTransito> enTransito;
    private int contadorPlacas;

    public EntornoParqueo(Parqueadero parqueadero, ControladorParqueo controlador) {
        this.parqueadero = parqueadero;
        this.controlador = controlador;
        this.random = new Random();
        this.enTransito = new ArrayList<>();
        this.contadorPlacas = 100;
    }

    private String generarPlaca() {
        contadorPlacas++;
        char l1 = (char) ('A' + random.nextInt(26));
        char l2 = (char) ('A' + random.nextInt(26));
        char l3 = (char) ('A' + random.nextInt(26));
        return String.format("%c%c%c-%03d", l1, l2, l3, contadorPlacas);
    }

    public void actualizarUnSegundo() {
        // 1. Avanza el reloj de las celdas (vence reservas expiradas y saca vehículos que terminaron su estancia)
        parqueadero.avanzarTiempo(controlador.getTiempoLimiteReservaActualSeg());

        // Limpia vehículos en tránsito cuya reserva haya vencido antes de llegar
        Iterator<VehiculoEnTransito> it = enTransito.iterator();
        while (it.hasNext()) {
            VehiculoEnTransito v = it.next();
            if (v.celdaAsignada.getEstado() != EstadoCelda.RESERVADA) {
                it.remove();
            }
        }

        // 2. Genera llegadas aleatorias por segundo (0 a 2 vehículos)
        int llegadas = random.nextInt(3);
        for (int i = 0; i < llegadas; i++) {
            parqueadero.registrarLlegada();
            String placa = generarPlaca();
            Celda asignada = parqueadero.asignarCelda(placa, controlador.isAsignacionDinamicaActiva());
            if (asignada != null) {
                int tiempoDesplazamiento = 1 + random.nextInt(3); // 1 a 3 segundos
                int permanencia = 10 + random.nextInt(21);      // 10 a 30 segundos simulados
                int segundosBusqueda = 2 + random.nextInt(8);     // 2 a 9 segundos
                enTransito.add(new VehiculoEnTransito(placa, asignada, tiempoDesplazamiento, permanencia, segundosBusqueda));
            }
        }

        // 3. Actualiza vehículos en tránsito y confirma ocupación al llegar a la celda
        it = enTransito.iterator();
        while (it.hasNext()) {
            VehiculoEnTransito v = it.next();
            if (v.celdaAsignada.getEstado() != EstadoCelda.RESERVADA) {
                it.remove();
                continue;
            }
            if (v.segundosRestantesHastaLlegar <= 1) {
                // Pequeña probabilidad de error de lectura/discrepancia (ej. 5%)
                boolean errorDeteccion = random.nextInt(100) < 5;
                parqueadero.confirmarOcupacion(
                        v.celdaAsignada,
                        v.placa,
                        v.permanenciaObjetivoSeg,
                        v.segundosBusquedaEstimados,
                        errorDeteccion
                );
                it.remove();
            } else {
                // Crea un nuevo objeto con 1 segundo menos de trayecto
                enTransito.set(enTransito.indexOf(v), new VehiculoEnTransito(
                        v.placa,
                        v.celdaAsignada,
                        v.segundosRestantesHastaLlegar - 1,
                        v.permanenciaObjetivoSeg,
                        v.segundosBusquedaEstimados
                ));
            }
        }
    }
}