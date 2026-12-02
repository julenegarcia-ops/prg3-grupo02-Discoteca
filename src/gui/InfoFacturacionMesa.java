package gui;

public class InfoFacturacionMesa {
	private String nombreMesa;
    private String tipoMesa;
    private String estadoActual;
    private String titularActual;
    private double totalReservasNoche;
    private double totalBebidasNoche;

    public InfoFacturacionMesa(String nombreMesa, String tipoMesa, String estadoActual,
                               String titularActual, double totalReservasNoche, double totalBebidasNoche) {
        this.nombreMesa = nombreMesa;
        this.tipoMesa = tipoMesa;
        this.estadoActual = estadoActual;
        this.titularActual = titularActual;
        this.totalReservasNoche = totalReservasNoche;
        this.totalBebidasNoche = totalBebidasNoche;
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
}

