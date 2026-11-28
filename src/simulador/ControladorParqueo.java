package simulador;

public class ControladorParqueo {
    private final int tiempoReservaMinimoSeg;
    private final int tiempoReservaMaximoSeg;
    private int tiempoLimiteReservaActualSeg;
    private boolean asignacionDinamicaActiva;

    private double flujoEntradaPorHora;
    private double flujoSalidaPorHora;
    private double porcentajeOcupacion;
    private double tiempoPromedioBusquedaSeg;

    public ControladorParqueo(int tiempoReservaInicialSeg, int tiempoReservaMinimoSeg, int tiempoReservaMaximoSeg, boolean asignacionDinamicaInicial) {
        this.tiempoReservaMinimoSeg = tiempoReservaMinimoSeg;
        this.tiempoReservaMaximoSeg = tiempoReservaMaximoSeg;
        this.tiempoLimiteReservaActualSeg = Math.max(tiempoReservaMinimoSeg, Math.min(tiempoReservaMaximoSeg, tiempoReservaInicialSeg));
        this.asignacionDinamicaActiva = asignacionDinamicaInicial;
    }

    public void analizarYControlar(MedicionParqueo medicion) {
        double horasObservacion = medicion.getSegundosObservacion() / 3600.0;
        if (horasObservacion > 0) {
            this.flujoEntradaPorHora = medicion.getLlegadasEnVentana() / horasObservacion;
            this.flujoSalidaPorHora = medicion.getSalidasEnVentana() / horasObservacion;
        } else {
            this.flujoEntradaPorHora = 0.0;
            this.flujoSalidaPorHora = 0.0;
        }

        this.porcentajeOcupacion = medicion.getPorcentajeOcupacion();
        this.tiempoPromedioBusquedaSeg = medicion.getTiempoPromedioBusquedaSeg();

        // Homeostasis / autorregulación del tiempo límite de reserva según ocupación:
        // Si la ocupación es alta (>= 75%), se reduce el tiempo de reserva para liberar cupos más rápido.
        // Si la ocupación es baja (< 40%), se amplía un poco para dar margen al conductor.
        if (porcentajeOcupacion >= 75.0) {
            tiempoLimiteReservaActualSeg = Math.max(tiempoReservaMinimoSeg, tiempoLimiteReservaActualSeg - 1);
        } else if (porcentajeOcupacion < 40.0) {
            tiempoLimiteReservaActualSeg = Math.min(tiempoReservaMaximoSeg, tiempoLimiteReservaActualSeg + 1);
        }
    }

    public int getTiempoLimiteReservaActualSeg() {
        return tiempoLimiteReservaActualSeg;
    }

    public boolean isAsignacionDinamicaActiva() {
        return asignacionDinamicaActiva;
    }

    public void setAsignacionDinamicaActiva(boolean asignacionDinamicaActiva) {
        this.asignacionDinamicaActiva = asignacionDinamicaActiva;
    }

    public double getFlujoEntradaPorHora() {
        return flujoEntradaPorHora;
    }

    public double getFlujoSalidaPorHora() {
        return flujoSalidaPorHora;
    }

    public double getPorcentajeOcupacion() {
        return porcentajeOcupacion;
    }

    public double getTiempoPromedioBusquedaSeg() {
        return tiempoPromedioBusquedaSeg;
    }
}