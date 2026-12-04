package simulador;

public class MedicionParqueo {
    private final int capacidadTotal;
    private final int celdasLibres;
    private final int celdasReservadas;
    private final int celdasOcupadas;
    private final int llegadasEnVentana;
    private final int reservasCreadasEnVentana;
    private final int reservasVencidasEnVentana;
    private final int ocupacionesConfirmadasEnVentana;
    private final int salidasEnVentana;
    private final int discrepanciasEnVentana;
    private final int discrepanciasNoDetectadasEnVentana;
    private final int rechazadosEnVentana;
    private final int eleccionesManualesEnVentana;
    private final int redirigidosEnVentana;
    private final double porcentajeOcupacion;
    private final double tiempoPromedioBusquedaSeg;
    private final double segundosObservacion;

    public MedicionParqueo(
            int capacidadTotal,
            int celdasLibres,
            int celdasReservadas,
            int celdasOcupadas,
            int llegadasEnVentana,
            int reservasCreadasEnVentana,
            int reservasVencidasEnVentana,
            int ocupacionesConfirmadasEnVentana,
            int salidasEnVentana,
            int discrepanciasEnVentana,
            int discrepanciasNoDetectadasEnVentana,
            int rechazadosEnVentana,
            int eleccionesManualesEnVentana,
            int redirigidosEnVentana,
            double porcentajeOcupacion,
            double tiempoPromedioBusquedaSeg,
            double segundosObservacion) {
        this.capacidadTotal = capacidadTotal;
        this.celdasLibres = celdasLibres;
        this.celdasReservadas = celdasReservadas;
        this.celdasOcupadas = celdasOcupadas;
        this.llegadasEnVentana = llegadasEnVentana;
        this.reservasCreadasEnVentana = reservasCreadasEnVentana;
        this.reservasVencidasEnVentana = reservasVencidasEnVentana;
        this.ocupacionesConfirmadasEnVentana = ocupacionesConfirmadasEnVentana;
        this.salidasEnVentana = salidasEnVentana;
        this.discrepanciasEnVentana = discrepanciasEnVentana;
        this.discrepanciasNoDetectadasEnVentana = discrepanciasNoDetectadasEnVentana;
        this.rechazadosEnVentana = rechazadosEnVentana;
        this.eleccionesManualesEnVentana = eleccionesManualesEnVentana;
        this.redirigidosEnVentana = redirigidosEnVentana;
        this.porcentajeOcupacion = porcentajeOcupacion;
        this.tiempoPromedioBusquedaSeg = tiempoPromedioBusquedaSeg;
        this.segundosObservacion = segundosObservacion;
    }

    public int getCapacidadTotal() { return capacidadTotal; }
    public int getCeldasLibres() { return celdasLibres; }
    public int getCeldasReservadas() { return celdasReservadas; }
    public int getCeldasOcupadas() { return celdasOcupadas; }
    public int getLlegadasEnVentana() { return llegadasEnVentana; }
    public int getReservasCreadasEnVentana() { return reservasCreadasEnVentana; }
    public int getReservasVencidasEnVentana() { return reservasVencidasEnVentana; }
    public int getOcupacionesConfirmadasEnVentana() { return ocupacionesConfirmadasEnVentana; }
    public int getSalidasEnVentana() { return salidasEnVentana; }
    public int getDiscrepanciasEnVentana() { return discrepanciasEnVentana; }
    public int getDiscrepanciasNoDetectadasEnVentana() { return discrepanciasNoDetectadasEnVentana; }
    public int getRechazadosEnVentana() { return rechazadosEnVentana; }
    public int getEleccionesManualesEnVentana() { return eleccionesManualesEnVentana; }
    public int getRedirigidosEnVentana() { return redirigidosEnVentana; }
    public double getPorcentajeOcupacion() { return porcentajeOcupacion; }
    public double getTiempoPromedioBusquedaSeg() { return tiempoPromedioBusquedaSeg; }
    public double getSegundosObservacion() { return segundosObservacion; }
}
