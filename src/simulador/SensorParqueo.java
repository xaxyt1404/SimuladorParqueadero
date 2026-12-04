package simulador;

public class SensorParqueo {
    private final Parqueadero parqueadero;

    public SensorParqueo(Parqueadero parqueadero) {
        this.parqueadero = parqueadero;
    }

    public MedicionParqueo tomarMedicion(double segundosObservacion) {
        int capacidadTotal = parqueadero.getCapacidadTotal();
        int libres = parqueadero.contarPorEstado(EstadoCelda.LIBRE);
        int reservadas = parqueadero.contarPorEstado(EstadoCelda.RESERVADA);
        int ocupadas = parqueadero.contarPorEstado(EstadoCelda.OCUPADA);

        int llegadas = parqueadero.tomarLlegadas();
        int reservasCreadas = parqueadero.tomarReservasCreadas();
        int reservasVencidas = parqueadero.tomarReservasVencidas();
        int ocupacionesConfirmadas = parqueadero.tomarOcupacionesConfirmadas();
        int salidas = parqueadero.tomarSalidas();
        int discrepancias = parqueadero.tomarDiscrepancias();
        int discrepanciasNoDetectadas = parqueadero.tomarDiscrepanciasNoDetectadas();
        int rechazados = parqueadero.tomarRechazados();
        int eleccionesManuales = parqueadero.tomarEleccionesManuales();
        int redirigidos = parqueadero.tomarRedirigidos();

        double porcentajeOcupacion = parqueadero.getPorcentajeOcupacionTotal();
        double tiempoPromedioBusqueda = parqueadero.tomarTiempoPromedioBusquedaSeg();

        return new MedicionParqueo(
                capacidadTotal,
                libres,
                reservadas,
                ocupadas,
                llegadas,
                reservasCreadas,
                reservasVencidas,
                ocupacionesConfirmadas,
                salidas,
                discrepancias,
                discrepanciasNoDetectadas,
                rechazados,
                eleccionesManuales,
                redirigidos,
                porcentajeOcupacion,
                tiempoPromedioBusqueda,
                segundosObservacion
        );
    }
}
