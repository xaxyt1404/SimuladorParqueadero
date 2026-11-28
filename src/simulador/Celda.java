package simulador;

public class Celda {
    private final String codigo;
    private final String zona;
    private EstadoCelda estado;
    private String placaAsignada;
    private int segundosEnEstadoActual;
    private int tiempoPermanenciaObjetivo;

    public Celda(String codigo, String zona) {
        this.codigo = codigo;
        this.zona = zona;
        this.estado = EstadoCelda.LIBRE;
        this.placaAsignada = null;
        this.segundosEnEstadoActual = 0;
        this.tiempoPermanenciaObjetivo = 0;
    }

    public boolean estaLibre() {
        return estado == EstadoCelda.LIBRE && placaAsignada == null;
    }

    public void reservar(String placa) {
        this.estado = EstadoCelda.RESERVADA;
        this.placaAsignada = placa;
        this.segundosEnEstadoActual = 0;
        this.tiempoPermanenciaObjetivo = 0;
    }

    public void ocupar(String placa, int permanenciaSegundos) {
        this.estado = EstadoCelda.OCUPADA;
        this.placaAsignada = placa;
        this.segundosEnEstadoActual = 0;
        this.tiempoPermanenciaObjetivo = Math.max(5, permanenciaSegundos);
    }

    public void liberar() {
        this.estado = EstadoCelda.LIBRE;
        this.placaAsignada = null;
        this.segundosEnEstadoActual = 0;
        this.tiempoPermanenciaObjetivo = 0;
    }

    public void avanzarSegundo() {
        if (estado != EstadoCelda.LIBRE) {
            segundosEnEstadoActual++;
        }
    }

    public boolean reservaVencida(int tiempoLimiteReservaSeg) {
        return estado == EstadoCelda.RESERVADA && segundosEnEstadoActual >= tiempoLimiteReservaSeg;
    }

    public boolean listaParaSalir() {
        return estado == EstadoCelda.OCUPADA && segundosEnEstadoActual >= tiempoPermanenciaObjetivo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getZona() {
        return zona;
    }

    public EstadoCelda getEstado() {
        return estado;
    }

    public String getPlacaAsignada() {
        return placaAsignada;
    }

    public int getSegundosEnEstadoActual() {
        return segundosEnEstadoActual;
    }
}