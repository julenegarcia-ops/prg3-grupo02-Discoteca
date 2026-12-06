package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import domain.Producto;

public class JFrameFacturas extends JFrame {
    private static final long serialVersionUID = 1L;

    private JPanel pNorte, pEncabezado, pDatos, pDatos1, pDatos2;
    private JPanel pCentro, pSeleccionCompra, pSur, pTotal, pBotones;
    private JLabel lblInformacion, lblNumeroFactura;
    private JLabel lblFecha, lblHora, lblMesa, lblCliente, lblDNI;
    private JLabel lblBase, lblBaseDato, lblIVA, lblIVADato;
    private JLabel lblTotal, lblTotalDato;

    // Nuevo ComboBox de compras
    private JLabel lblCompra;
    private JComboBox<Compra> comboCompras;
    private DefaultComboBoxModel<Compra> modeloComboCompras;

    private int contadorFactura = 1;

    private JTextField txtNumeroFactura, txtFecha, txtHora;
    private JTextField txtMesa, txtCliente, txtDNI;
    private ArrayList<Producto> lProducto;
    private ArrayList<Producto> catalogoProductos;
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private JScrollPane spConsumo;
    private JButton btnImprimir, btnNuevaFactura, btnVolver;

    // Hilos para simular compras entrando en tiempo real al ComboBox
    private JButton btnAbrirCompras, btnCerrarCompras;
    private JLabel lblEstadoHilos;
    private List<HiloNuevasCompras> hilosCompras = new ArrayList<>();
    private Jframereservados ventanaReservados;
    
    public JFrameFacturas() {
    	this(null);
    }
    
    public JFrameFacturas(Jframereservados ventanaReservados) {
        super();
        this.ventanaReservados = ventanaReservados;
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        lProducto = new ArrayList<Producto>();
        cargarCatalogo();

        // pNorte
        pNorte = new JPanel(new GridLayout(2, 1));
        pNorte.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        add(pNorte, BorderLayout.NORTH);

        pEncabezado = new JPanel();
        pEncabezado.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        pNorte.add(pEncabezado);

        lblInformacion = new JLabel("Información de la discoteca - Bilbao");
        lblInformacion.setHorizontalAlignment(JLabel.CENTER);
        pEncabezado.add(lblInformacion);

        // pDatos
        pDatos = new JPanel(new GridLayout(2, 1));
        pDatos.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        pNorte.add(pDatos);

        pDatos1 = new JPanel();
        pDatos.add(pDatos1);

        lblNumeroFactura = new JLabel("Nº Factura: ");
        pDatos1.add(lblNumeroFactura);

        txtNumeroFactura = new JTextField(10);
        txtNumeroFactura.setEditable(false);
        txtNumeroFactura.setText(generarNumeroFactura());
        pDatos1.add(txtNumeroFactura);

        SimpleDateFormat sdfFecha = new SimpleDateFormat("yyyy/MM/dd");
        SimpleDateFormat sdfHora = new SimpleDateFormat("HH:mm");
        Date ahora = new Date();

        lblFecha = new JLabel("Fecha: ");
        pDatos1.add(lblFecha);

        txtFecha = new JTextField(7);
        txtFecha.setText(sdfFecha.format(ahora));
        txtFecha.setEditable(false);
        pDatos1.add(txtFecha);

        lblHora = new JLabel("Hora: ");
        pDatos1.add(lblHora);

        txtHora = new JTextField(7);
        txtHora.setText(sdfHora.format(ahora));
        txtHora.setEditable(false);
        pDatos1.add(txtHora);

        lblMesa = new JLabel("Mesa: ");
        pDatos1.add(lblMesa);

        txtMesa = new JTextField(8);
        pDatos1.add(txtMesa);

        pDatos2 = new JPanel();
        pDatos.add(pDatos2);

        lblCliente = new JLabel("Cliente: ");
        pDatos2.add(lblCliente);

        txtCliente = new JTextField(30);
        pDatos2.add(txtCliente);

        lblDNI = new JLabel("DNI/CIF: ");
        pDatos2.add(lblDNI);

        txtDNI = new JTextField(9);
        pDatos2.add(txtDNI);

        // pCentro
        pCentro = new JPanel(new BorderLayout());
        pCentro.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        add(pCentro, BorderLayout.CENTER);

        // Panel superior del centro con el JComboBox de compras
        pSeleccionCompra = new JPanel();
        pSeleccionCompra.setBorder(BorderFactory.createTitledBorder("Seleccionar compra realizada"));

        lblCompra = new JLabel("Compra (Fecha y hora - Cliente): ");
        modeloComboCompras = new DefaultComboBoxModel<>();
        comboCompras = new JComboBox<>(modeloComboCompras);
        comboCompras.setPreferredSize(new Dimension(420, 28));

        pSeleccionCompra.add(lblCompra);
        pSeleccionCompra.add(comboCompras);
        pCentro.add(pSeleccionCompra, BorderLayout.NORTH);

        // Tabla con las 6 columnas exactas solicitadas
        String[] columnas = { "ID", "Nombre", "Categoría", "Precio Individual", "Cantidad", "Importe" };
        modeloTabla = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);
        tabla.setShowGrid(true);
        tabla.setGridColor(Color.GRAY);
        tabla.getTableHeader().setReorderingAllowed(false);

        spConsumo = new JScrollPane(tabla);
        spConsumo.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        pCentro.add(spConsumo, BorderLayout.CENTER);

        // Evento al seleccionar una compra en el JComboBox
        comboCompras.addActionListener(e -> cargarCompraSeleccionada());

        // pSur
        pSur = new JPanel(new GridLayout(3, 1, 5, 5));
        pSur.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        add(pSur, BorderLayout.SOUTH);

        pTotal = new JPanel();
        pTotal.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        pSur.add(pTotal);

        lblBase = new JLabel("Base Imponible: ");
        pTotal.add(lblBase);

        lblBaseDato = new JLabel("          ");
        lblBaseDato.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        pTotal.add(lblBaseDato);

        lblIVA = new JLabel("IVA(21%): ");
        pTotal.add(lblIVA);

        lblIVADato = new JLabel("          ");
        lblIVADato.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        pTotal.add(lblIVADato);

        lblTotal = new JLabel("Total a pagar: ");
        pTotal.add(lblTotal);

        lblTotalDato = new JLabel("          ");
        lblTotalDato.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        pTotal.add(lblTotalDato);

        // pBotones
        pBotones = new JPanel();
        pSur.add(pBotones);

        btnImprimir = new JButton("Imprimir");
        pBotones.add(btnImprimir);
        btnImprimir.addActionListener(e -> {
            try {
                tabla.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Error al imprimir");
            }
        });

        btnNuevaFactura = new JButton("Nueva factura");
        pBotones.add(btnNuevaFactura);
        btnNuevaFactura.addActionListener(e -> nuevaFactura());

        // Botones de hilos (mismo patrón que JFrameEntradas)
        btnAbrirCompras = new JButton("Abrir compras");
        btnCerrarCompras = new JButton("Cerrar compras");
        pBotones.add(btnAbrirCompras);
        pBotones.add(btnCerrarCompras);

        btnAbrirCompras.addActionListener(e -> abrirCompras());
        btnCerrarCompras.addActionListener(e -> cerrarCompras());

        btnVolver = new JButton("Volver");
        pBotones.add(btnVolver);
        btnVolver.addActionListener(e -> dispose());

        // Barra inferior de estado de hilos
        JPanel pEstado = new JPanel();
        lblEstadoHilos = new JLabel("Compras automáticas: detenidas");
        pEstado.add(lblEstadoHilos);
        pSur.add(pEstado);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                cerrarCompras();
            }
        });
        
        cargarMesas();

        // Seleccionar la primera compra al abrir la ventana si existe
        if (modeloComboCompras.getSize() > 0) {
            comboCompras.setSelectedIndex(0);
        } else {
            calcularTotales();
        }

        setVisible(true);
    }

    private void cargarCompraSeleccionada() {
        Compra seleccionada = (Compra) comboCompras.getSelectedItem();
        if (seleccionada == null) {
            return;
        }

        // Actualizamos cabecera de la factura con los datos de esa compra
        txtFecha.setText(seleccionada.getFecha());
        txtHora.setText(seleccionada.getHora());
        txtCliente.setText(seleccionada.getNombreCliente());
        txtDNI.setText(seleccionada.getDniCliente());
        txtMesa.setText(seleccionada.getMesa());

        // Limpiamos lista y tabla
        lProducto.clear();
        modeloTabla.setRowCount(0);

        // Volcamos cada producto de la compra con las 6 columnas solicitadas
        for (Producto p : seleccionada.getProductos()) {
            lProducto.add(p);

            double precioIndividual = p.getPrecio();
            int cantidad = p.getStock();
            double importe = Math.round((precioIndividual * cantidad) * 100.0) / 100.0;

            Object[] fila = {
                p.getId(),
                p.getNombre(),
                p.getCategoria(),
                precioIndividual + " €",
                cantidad,
                importe + " €"
            };
            modeloTabla.addRow(fila);
        }

        calcularTotales();
    }

    private Compra crearCompraMesa(InfoFacturacionMesa m) {
        ArrayList<Producto> productos = new ArrayList<>();

        if (m.getTotalReservasNoche() > 0) {
            productos.add(new Producto(0, "Reserva", m.getTipoMesa(), m.getTotalReservasNoche(), 1, 0));
        }
        if (m.getTotalBebidasNoche() > 0) {
            productos.add(new Producto(0, "Consumo de bebidas", m.getTipoMesa(), m.getTotalBebidasNoche(), 1, 0));
        }

        Date ahora = new Date();
        String fecha = new SimpleDateFormat("yyyy/MM/dd").format(ahora);
        String hora = new SimpleDateFormat("HH:mm").format(ahora);

        return new Compra(fecha, hora, m.getTitularActual(), "", m.getNombreMesa(), productos);
    }
    
    private Compra crearCompraNoche(List<InfoFacturacionMesa> mesas) {
        ArrayList<Producto> productos = new ArrayList<>();

        for (InfoFacturacionMesa m : mesas) {
            if (m.getTotalReservasNoche() > 0) {
                productos.add(new Producto(0, m.getNombreMesa() + " - Reserva", m.getTipoMesa(), m.getTotalReservasNoche(), 1, 0));
            }
            if (m.getTotalBebidasNoche() > 0) {
                productos.add(new Producto(0, m.getNombreMesa() + " - Consumo", m.getTipoMesa(), m.getTotalBebidasNoche(), 1, 0));
            }
        }

        Date ahora = new Date();
        String fecha = new SimpleDateFormat("yyyy/MM/dd").format(ahora);
        String hora = new SimpleDateFormat("HH:mm").format(ahora);

        return new Compra(fecha, hora, "Toda la noche", "", "Todas", productos);
    }
    
    private void cargarMesas() {
        modeloComboCompras.removeAllElements();

        if (ventanaReservados == null) {
            lblEstadoHilos.setText("No hay ninguna noche abierta. Abre primero 'Clientes VIP y palcos'.");
            return;
        }

        List<InfoFacturacionMesa> mesas = ventanaReservados.getEstadoMesas();

        modeloComboCompras.addElement(crearCompraNoche(mesas));

        for (InfoFacturacionMesa m : mesas) {
            if (m.getFacturacionTotalMesa() > 0) {
                modeloComboCompras.addElement(crearCompraMesa(m));
            }
        }
    }
    
    public void calcularTotales() {
        double base = 0.0;
        for (Producto p : lProducto) {
        	int cantidad = p.getStock();
        	base += p.getPrecio() * p.getStock();
        }
        double iva = base * 0.21;
        double total = base + iva;

        lblBaseDato.setText((Math.round(base * 100.0) / 100.0) + " €");
        lblIVADato.setText((Math.round(iva * 100.0) / 100.0) + " €");
        lblTotalDato.setText((Math.round(total * 100.0) / 100.0) + " €");
    }

    private void abrirCompras() {
        if (comprasAbiertas()) {
            JOptionPane.showMessageDialog(this, "La recepción automática de compras ya está abierta");
            return;
        }
        hilosCompras.clear();
        for (int i = 0; i < 2; i++) {
            HiloNuevasCompras hilo = new HiloNuevasCompras();
            hilosCompras.add(hilo);
            hilo.start();
        }
        lblEstadoHilos.setText("Compras automáticas: activas (2 terminales)");
    }

    private void cerrarCompras() {
        for (HiloNuevasCompras hilo : hilosCompras) {
            hilo.interrupt();
        }
        lblEstadoHilos.setText("Compras automáticas: detenidas");
    }

    private boolean comprasAbiertas() {
        for (HiloNuevasCompras hilo : hilosCompras) {
            if (hilo.isAlive()) {
                return true;
            }
        }
        return false;
    }

    public synchronized void registrarNuevaCompraDesdeHilo(Compra nuevaCompra) {
        SwingUtilities.invokeLater(() -> {
            modeloComboCompras.addElement(nuevaCompra);
        });
    }

    private class HiloNuevasCompras extends Thread {
        private Random random = new Random();
        private final String[] NOMBRES = { "Iker Zubizarreta", "Nerea Agirre", "Unai Mendizabal", "Leire Goikoetxea" };
        private final String[] DNIS = { "45678912D", "78912345E", "32165498F", "65498732G" };

        @Override
        public void run() {
            while (!isInterrupted()) {
                try {
                    Thread.sleep(3000 + random.nextInt(3000));

                    SimpleDateFormat sdfFecha = new SimpleDateFormat("yyyy/MM/dd");
                    SimpleDateFormat sdfHora = new SimpleDateFormat("HH:mm:ss");
                    Date ahora = new Date();

                    int idx = random.nextInt(NOMBRES.length);
                    ArrayList<Producto> productosCompra = new ArrayList<>();

                    // Añadimos 1 o 2 productos aleatorios del catálogo
                    Producto p1 = catalogoProductos.get(random.nextInt(catalogoProductos.size()));
                    productosCompra.add(new Producto(p1.getId(), p1.getNombre(), p1.getCategoria(), p1.getPrecio(), 1 + random.nextInt(3), 0));

                    Compra compra = new Compra(
                        sdfFecha.format(ahora),
                        sdfHora.format(ahora),
                        NOMBRES[idx],
                        DNIS[idx],
                        "Mesa " + (1 + random.nextInt(10)),
                        productosCompra
                    );

                    registrarNuevaCompraDesdeHilo(compra);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }
    }

    private void nuevaFactura() {
        int opcion = JOptionPane.showConfirmDialog(JFrameFacturas.this,
                "¿Seguro que quieres empezar una nueva factura?", "Nueva factura", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        txtNumeroFactura.setText(generarNumeroFactura());
        txtMesa.setText("");
        txtCliente.setText("");
        txtDNI.setText("");
        lProducto.clear();
        modeloTabla.setRowCount(0);
        calcularTotales();
    }

    private String generarNumeroFactura() {
        SimpleDateFormat sdfFechaFactura = new SimpleDateFormat("yyyyMMdd");
        String fechaStr = sdfFechaFactura.format(new Date());

        String numeroFormateado = String.format("%04d", contadorFactura);
        contadorFactura++;
        return "F-" + fechaStr + "-" + numeroFormateado;
    }

    private void cargarCatalogo() {
        catalogoProductos = new ArrayList<Producto>();
        catalogoProductos.add(new Producto(1, "Copa de ron", "Bebida", 10, 20, 0));
        catalogoProductos.add(new Producto(2, "Coca-Cola", "Refresco", 4, 30, 0));
        catalogoProductos.add(new Producto(3, "Cerveza", "Bebida", 5, 40, 0));
    }

    // Clase auxiliar para representar cada compra en el JComboBox
    private static class Compra {
        private String fecha;
        private String hora;
        private String nombreCliente;
        private String dniCliente;
        private String mesa;
        private List<Producto> productos;

        public Compra(String fecha, String hora, String nombreCliente, String dniCliente, String mesa, List<Producto> productos) {
            this.fecha = fecha;
            this.hora = hora;
            this.nombreCliente = nombreCliente;
            this.dniCliente = dniCliente;
            this.mesa = mesa;
            this.productos = productos;
        }

        public String getFecha() { return fecha; }
        public String getHora() { return hora; }
        public String getNombreCliente() { return nombreCliente; }
        public String getDniCliente() { return dniCliente; }
        public String getMesa() { return mesa; }
        public List<Producto> getProductos() { return productos; }

        // Esto es lo que se muestra en el JComboBox
        @Override
        public String toString() {
            return fecha + " " + hora + " - " + nombreCliente;
        }
    }

    public static void main(String[] args) {
        new JFrameFacturas();
    }
}