package simulador;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Parqueadero {
    private final String nombre;
    private final List<Celda> celdas;
    private final Map<String, Boolean> camarasPorSector;

    private int llegadasAcumuladas;
    private int reservasCreadasAcumuladas;
    private int reservasVencidasAcumuladas;
    private int ocupacionesConfirmadasAcumuladas;
    private int salidasAcumuladas;
    private int discrepanciasAcumuladas;
    private long sumaSegundosBusqueda;
    private int conteoBusquedas;

    public Parqueadero(String nombre, int cantidadPorZona, String... zonas) {
        this.nombre = nombre;
        this.celdas = new ArrayList<>();
        this.camarasPorSector = new LinkedHashMap<>();

        for (String zona : zonas) {
            this.camarasPorSector.put(zona, true);
            for (int i = 1; i <= cantidadPorZona; i++) {
                String codigo = String.format("%s-%02d", zona, i);
                this.celdas.add(new Celda(codigo, zona));
            }
        }
    }

    public Celda asignarCelda(String placa, boolean asignacionDinamica) {
        if (placa == null || placa.isBlank()) {
            return null;
        }

        List<Celda> libres = new ArrayList<>();
        for (Celda c : celdas) {
            if (c.estaLibre()) {
                libres.add(c);
            }
        }
        if (libres.isEmpty()) {
            return null;
        }

        if (asignacionDinamica) {
            libres.sort(Comparator.comparingDouble((Celda c) -> getOcupacionZona(c.getZona()))
                    .thenComparing(Celda::getCodigo));
        }
        Celda elegida = libres.get(0);
        elegida.reservar(placa);
        reservasCreadasAcumuladas++;
        return elegida;
    }

    public void registrarLlegada() {
        llegadasAcumuladas++;
    }

    public boolean confirmarOcupacion(Celda celda, String placaLlegada, int permanenciaSegundos, int segundosBusqueda, boolean errorDeteccionSimulado) {
        if (celda == null || celda.getEstado() != EstadoCelda.RESERVADA) {
            return false;
        }

        boolean mismaPlaca = celda.getPlacaAsignada() != null && celda.getPlacaAsignada().equalsIgnoreCase(placaLlegada);
        boolean camaraSectorActiva = camarasPorSector.getOrDefault(celda.getZona(), true);

        // Si la cámara del sector está activa, ayuda a detectar si la placa no coincide;
        // si la cámara del sector está caída o hay error simulado, puede generarse discrepancia.
        boolean huboDiscrepancia = (!mismaPlaca && camaraSectorActiva) || errorDeteccionSimulado || (!camaraSectorActiva && !mismaPlaca);

        celda.ocupar(placaLlegada, permanenciaSegundos);
        ocupacionesConfirmadasAcumuladas++;
        if (huboDiscrepancia) {
            discrepanciasAcumuladas++;
        }
        sumaSegundosBusqueda += Math.max(1, segundosBusqueda);
        conteoBusquedas++;
        return true;
    }

    public void avanzarTiempo(int tiempoLimiteReservaSeg) {
        for (Celda c : celdas) {
            c.avanzarSegundo();
            if (c.reservaVencida(tiempoLimiteReservaSeg)) {
                c.liberar();
                reservasVencidasAcumuladas++;
            } else if (c.listaParaSalir()) {
                c.liberar();
                salidasAcumuladas++;
            }
        }
    }

    public void setCamaraSectorActiva(String zona, boolean activa) {
        if (camarasPorSector.containsKey(zona)) {
            camarasPorSector.put(zona, activa);
        }
    }

    public boolean isCamaraSectorActiva(String zona) {
        return camarasPorSector.getOrDefault(zona, false);
    }

    public int contarPorEstado(EstadoCelda estado) {
        int total = 0;
        for (Celda c : celdas) {
            if (c.getEstado() == estado) {
                total++;
            }
        }
        return total;
    }

    public double getOcupacionZona(String zona) {
        int totalZona = 0;
        int noLibres = 0;
        for (Celda c : celdas) {
            if (c.getZona().equals(zona)) {
                totalZona++;
                if (!c.estaLibre()) {
                    noLibres++;
                }
            }
        }
        return totalZona == 0 ? 0.0 : (double) noLibres / totalZona;
    }

    public double getPorcentajeOcupacionTotal() {
        if (celdas.isEmpty()) {
            return 0.0;
        }
        int ocupadasOReservadas = celdas.size() - contarPorEstado(EstadoCelda.LIBRE);
        return (ocupadasOReservadas * 100.0) / celdas.size();
    }

    public int tomarLlegadas() {
        int v = llegadasAcumuladas;
        llegadasAcumuladas = 0;
        return v;
    }

    public int tomarReservasCreadas() {
        int v = reservasCreadasAcumuladas;
        reservasCreadasAcumuladas = 0;
        return v;
    }

    public int tomarReservasVencidas() {
        int v = reservasVencidasAcumuladas;
        reservasVencidasAcumuladas = 0;
        return v;
    }

    public int tomarOcupacionesConfirmadas() {
        int v = ocupacionesConfirmadasAcumuladas;
        ocupacionesConfirmadasAcumuladas = 0;
        return v;
    }

    public int tomarSalidas() {
        int v = salidasAcumuladas;
        salidasAcumuladas = 0;
        return v;
    }

    public int tomarDiscrepancias() {
        int v = discrepanciasAcumuladas;
        discrepanciasAcumuladas = 0;
        return v;
    }

    public double tomarTiempoPromedioBusquedaSeg() {
        if (conteoBusquedas == 0) {
            return 0.0;
        }
        double prom = (double) sumaSegundosBusqueda / conteoBusquedas;
        sumaSegundosBusqueda = 0;
        conteoBusquedas = 0;
        return prom;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCapacidadTotal() {
        return celdas.size();
    }

    public List<Celda> getCeldas() {
        return celdas;
    }

    public Map<String, Boolean> getCamarasPorSector() {
        return camarasPorSector;
    }
}