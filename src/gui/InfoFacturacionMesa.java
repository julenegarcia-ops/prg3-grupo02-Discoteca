package gui;

import java.util.ArrayList;
import java.util.List;

import domain.Producto;

public class InfoFacturacionMesa {
    private String nombreMesa;
    private String tipoMesa;
    private String estadoActual;
    private String titularActual;
    private double totalReservasNoche;
    private double totalBebidasNoche;
    private List<Producto> pedidos;

    public InfoFacturacionMesa(String nombreMesa, String tipoMesa, String estadoActual,
                               String titularActual, double totalReservasNoche, double totalBebidasNoche) {
        this(nombreMesa, tipoMesa, estadoActual, titularActual, totalReservasNoche, totalBebidasNoche, new ArrayList<>());
    }

    public InfoFacturacionMesa(String nombreMesa, String tipoMesa, String estadoActual,
                               String titularActual, double totalReservasNoche, double totalBebidasNoche,
                               List<Producto> pedidos) {
        this.nombreMesa = nombreMesa;
        this.tipoMesa = tipoMesa;
        this.estadoActual = estadoActual;
        this.titularActual = titularActual;
        this.totalReservasNoche = totalReservasNoche;
        this.totalBebidasNoche = totalBebidasNoche;
        this.pedidos = pedidos;
    }

    public double getFacturacionTotalMesa() {
        return totalReservasNoche + totalBebidasNoche;
    }

    public String getNombreMesa() { return nombreMesa; }
    public String getTipoMesa() { return tipoMesa; }
    public String getEstadoActual() { return estadoActual; }
    public String getTitularActual() { return titularActual; }
    public double getTotalReservasNoche() { return totalReservasNoche; }
    public double getTotalBebidasNoche() { return totalBebidasNoche; }
    public List<Producto> getPedidos() { return pedidos; }
}