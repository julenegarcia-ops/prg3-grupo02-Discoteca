package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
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
import javax.swing.table.TableCellRenderer;

import domain.Producto;
import jdbc.GestorBD;

public class JFrameFacturas extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final Color MORADO = new Color(124, 58, 237);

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

    private static int contadorFactura = 1;

    private JTextField txtNumeroFactura, txtFecha, txtHora;
    private JTextField txtMesa, txtCliente, txtDNI;
    private ArrayList<Producto> lProducto;
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private JScrollPane spConsumo;
    private JButton btnImprimir, btnNuevaFactura, btnVolver, btnGuardarFactura, btnHistorial;
    
    // Hilos para simular compras entrando en tiempo real al ComboBox
    private JButton btnAbrirCompras, btnCerrarCompras;
    private JLabel lblEstadoHilos;
    private List<HiloNuevasCompras> hilosCompras = new ArrayList<>();
    private Jframereservados ventanaReservados;
    private Map<String, Producto> productosInventario = new HashMap<>();
    private Map<String, ImageIcon> fotosBebidas = new HashMap<>();
    private static List<FacturaEmitida> historialFacturas = new ArrayList<>();
    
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
        cargarInventario();
        cargarFotos();

        // pNorte
        pNorte = new JPanel(new GridLayout(2, 1));
        add(pNorte, BorderLayout.NORTH);

        pEncabezado = new JPanel(new BorderLayout());
        pEncabezado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, MORADO),
                BorderFactory.createEmptyBorder(5, 10, 10, 10)));
        pNorte.add(pEncabezado);

        btnVolver = new JButton("Volver");
        btnVolver.setBackground(Color.WHITE);
        btnVolver.setForeground(Color.BLACK);
        btnVolver.addActionListener(e -> dispose());
        
        JPanel tituloysub = new JPanel();
        tituloysub.setLayout(new BoxLayout(tituloysub, BoxLayout.Y_AXIS));
        JLabel lblTitulo = new JLabel("Facturas");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblInformacion = new JLabel("Información de la discoteca - Bilbao");
        lblInformacion.setFont(lblInformacion.getFont().deriveFont(Font.ITALIC, 10));
        lblInformacion.setForeground(Color.GRAY);
        tituloysub.add(lblTitulo);
        tituloysub.add(lblInformacion);

        JPanel panelIzquierda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelIzquierda.add(btnVolver);
        panelIzquierda.add(tituloysub);
        pEncabezado.add(panelIzquierda, BorderLayout.CENTER);

        // pDatos
        pDatos = new JPanel(new GridLayout(2, 1));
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
        add(pCentro, BorderLayout.CENTER);

        // Panel superior del centro con el JComboBox de compras
        pSeleccionCompra = new JPanel();
        pSeleccionCompra.setBorder(BorderFactory.createTitledBorder("Seleccionar factura"));
        
        lblCompra = new JLabel("Factura: ");
        modeloComboCompras = new DefaultComboBoxModel<>();
        comboCompras = new JComboBox<>(modeloComboCompras);
        comboCompras.setPreferredSize(new Dimension(420, 28));

        pSeleccionCompra.add(lblCompra);
        pSeleccionCompra.add(comboCompras);
        pCentro.add(pSeleccionCompra, BorderLayout.NORTH);

        // Tabla con las 6 columnas exactas solicitadas
        String[] columnas = { "ID", "Producto", "Categoría", "Precio", "Cantidad", "Importe" };
        modeloTabla = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setRowHeight(34);
        tabla.setShowGrid(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(new Color(235, 233, 242));
        tabla.setSelectionBackground(new Color(240, 236, 252));
        tabla.setSelectionForeground(Color.BLACK);

        TableCellRenderer renderer = (table, value, isSelected, hasFocus, row, column) -> {
            JLabel result = new JLabel();
            if (value != null) {
                result.setText(value.toString());
            }
            result.setFont(table.getFont().deriveFont(Font.BOLD));
            result.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (column == 0 || column == 3 || column == 4 || column == 5) {
                result.setHorizontalAlignment(JLabel.RIGHT);
            }
            if (column == 1 && value != null) {
                ImageIcon foto = fotosBebidas.get(value.toString());
                if (foto != null) {
                    result.setIcon(foto);
                    result.setIconTextGap(8);
                }
            }
            result.setOpaque(true);
            if (isSelected) {
                result.setBackground(table.getSelectionBackground());
            } else {
                result.setBackground(Color.WHITE);
            }
            return result;
        };
        tabla.setDefaultRenderer(Object.class, renderer);

        spConsumo = new JScrollPane(tabla);
        spConsumo.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        pCentro.add(spConsumo, BorderLayout.CENTER);

        // Evento al seleccionar una compra en el JComboBox
        comboCompras.addActionListener(e -> cargarCompraSeleccionada());

        // pSur
        pSur = new JPanel(new GridLayout(3, 1, 5, 5));
        add(pSur, BorderLayout.SOUTH);

        pTotal = new JPanel();
        pTotal.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, MORADO),
                BorderFactory.createEmptyBorder(8, 0, 8, 0)));
        pSur.add(pTotal);

        lblBase = new JLabel("Base Imponible: ");
        pTotal.add(lblBase);

        lblBaseDato = new JLabel("          ");
        pTotal.add(lblBaseDato);

        lblIVA = new JLabel("IVA(21%): ");
        pTotal.add(lblIVA);

        lblIVADato = new JLabel("          ");
        pTotal.add(lblIVADato);

        lblTotal = new JLabel("Total a pagar: ");
        pTotal.add(lblTotal);

        lblTotalDato = new JLabel("          ");
        pTotal.add(lblTotalDato);
        
        Font fuenteTotales = new Font("Arial", Font.PLAIN, 15);
        lblBase.setFont(fuenteTotales);
        lblIVA.setFont(fuenteTotales);
        lblBaseDato.setFont(fuenteTotales.deriveFont(Font.BOLD));
        lblIVADato.setFont(fuenteTotales.deriveFont(Font.BOLD));

        Font fuenteTotal = new Font("Arial", Font.BOLD, 22);
        lblTotal.setFont(fuenteTotal);
        lblTotalDato.setFont(fuenteTotal);
        
        lblTotal.setForeground(MORADO);
        lblTotalDato.setForeground(MORADO);

        // pBotones
        pBotones = new JPanel();
        pSur.add(pBotones);

        btnImprimir = new JButton("Imprimir");
        estiloBoton(btnImprimir);
        pBotones.add(btnImprimir);
        btnImprimir.addActionListener(e -> {
            try {
                tabla.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Error al imprimir");
            }
        });

        btnNuevaFactura = new JButton("Nueva factura");
        estiloBoton(btnNuevaFactura);
        pBotones.add(btnNuevaFactura);
        btnNuevaFactura.addActionListener(e -> nuevaFactura());
        btnGuardarFactura = new JButton("Guardar factura");
        estiloBoton(btnGuardarFactura);
        pBotones.add(btnGuardarFactura);
        btnGuardarFactura.addActionListener(e -> guardarFacturaActual());
        
        btnHistorial = new JButton("Historial");
        estiloBoton(btnHistorial);
        pBotones.add(btnHistorial);
        btnHistorial.addActionListener(e -> mostrarHistorial());
        
        // Botones de hilos (mismo patrón que JFrameEntradas)
        btnAbrirCompras = new JButton("Iniciar seguimiento");
        btnCerrarCompras = new JButton("Detener seguimiento");
        estiloBoton(btnAbrirCompras);                
        estiloBoton(btnCerrarCompras);
        pBotones.add(btnAbrirCompras);
        pBotones.add(btnCerrarCompras);

        btnAbrirCompras.addActionListener(e -> abrirCompras());
        btnCerrarCompras.addActionListener(e -> cerrarCompras());

        // Barra inferior de estado de hilos
        JPanel pEstado = new JPanel();
        lblEstadoHilos = new JLabel("Seguimiento: detenido");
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
    
    private void estiloBoton(JButton boton) {
        boton.setBackground(MORADO);
        boton.setForeground(Color.WHITE);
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
            Object id = "";
            if(p.getId() != 0) {
            	id = p.getId();
            }

            Object[] fila = {
                    id,
                    p.getNombre(),
                    p.getCategoria(),
                    String.format("%.2f €", precioIndividual),
                    cantidad,
                    String.format("%.2f €", importe)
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
        for(Producto p: m.getPedidos()) {
        	int id = 0;
        	String categoria = p.getCategoria();
        	Producto delInventario = productosInventario.get(p.getNombre());
        	if(delInventario != null) {
        		id = delInventario.getId();
        		categoria = delInventario.getCategoria();
        	}
        	productos.add(new Producto(id, p.getNombre(), categoria, p.getPrecio(), p.getStock(), 0));
        }

        Date ahora = new Date();
        String fecha = new SimpleDateFormat("yyyy/MM/dd").format(ahora);
        String hora = new SimpleDateFormat("HH:mm").format(ahora);

        return new Compra(fecha, hora, m.getTitularActual(), "", m.getNombreMesa(), productos);
    }
    
    private Compra crearCompraNoche(List<InfoFacturacionMesa> mesas) {
        ArrayList<Producto> productos = new ArrayList<>();

        for(InfoFacturacionMesa m: mesas) {
        	if(m.getFacturacionTotalMesa() > 0) {
        		productos.add(new Producto(0, m.getNombreMesa(), m.getTipoMesa(), m.getFacturacionTotalMesa(), 1, 0));
        	}
        }

        Date ahora = new Date();
        String fecha = new SimpleDateFormat("yyyy/MM/dd").format(ahora);
        String hora = new SimpleDateFormat("HH:mm").format(ahora);

        return new Compra(fecha, hora, "Toda la noche", "", "Todas", productos);
    }
    
    private void cargarInventario() {
    	GestorBD gestorBD = new GestorBD();
    	for(Producto p: gestorBD.cargarproductos()) {
    		productosInventario.put(p.getNombre(), p);
    	}
    }
    
    private void cargarFotos() {
        int t = 28;
        fotosBebidas.put("Coca-Cola", recursosbebidas.obtenerIcono(recursosbebidas.COCA_COLA, t, t));
        fotosBebidas.put("Coca-Cola Zero", recursosbebidas.obtenerIcono(recursosbebidas.COCA_ZERO, t, t));
        fotosBebidas.put("Fanta Naranja", recursosbebidas.obtenerIcono(recursosbebidas.FANTA_NARANJA, t, t));
        fotosBebidas.put("Fanta Limón", recursosbebidas.obtenerIcono(recursosbebidas.FANTA_LIMON, t, t));
        fotosBebidas.put("Sprite", recursosbebidas.obtenerIcono(recursosbebidas.SPRITE, t, t));
        fotosBebidas.put("Red Bull", recursosbebidas.obtenerIcono(recursosbebidas.RED_BULL, t, t));
        fotosBebidas.put("Monster", recursosbebidas.obtenerIcono(recursosbebidas.MONSTER, t, t));
        fotosBebidas.put("Red Bull Sugarfree", recursosbebidas.obtenerIcono(recursosbebidas.RED_BULL_SF, t, t));
        fotosBebidas.put("Heineken", recursosbebidas.obtenerIcono(recursosbebidas.HEINEKEN, t, t));
        fotosBebidas.put("Estrella Galicia", recursosbebidas.obtenerIcono(recursosbebidas.ESTRELLA, t, t));
        fotosBebidas.put("Mahou", recursosbebidas.obtenerIcono(recursosbebidas.MAHOU, t, t));
        fotosBebidas.put("Cerveza sin alcohol", recursosbebidas.obtenerIcono(recursosbebidas.CERVEZA_SIN, t, t));
        fotosBebidas.put("Vodka Absolut", recursosbebidas.obtenerIcono(recursosbebidas.VODKA, t, t));
        fotosBebidas.put("Ron Barceló", recursosbebidas.obtenerIcono(recursosbebidas.RON, t, t));
        fotosBebidas.put("Whisky Ballantines", recursosbebidas.obtenerIcono(recursosbebidas.WHISKY, t, t));
        fotosBebidas.put("Ginebra Beefeater", recursosbebidas.obtenerIcono(recursosbebidas.GINEBRA, t, t));
        fotosBebidas.put("Tequila José Cuervo", recursosbebidas.obtenerIcono(recursosbebidas.TEQUILA, t, t));
        fotosBebidas.put("Jägermeister", recursosbebidas.obtenerIcono(recursosbebidas.JAGER, t, t));
        fotosBebidas.put("Agua mineral", recursosbebidas.obtenerIcono(recursosbebidas.AGUA, t, t));
        fotosBebidas.put("Zumo de piña", recursosbebidas.obtenerIcono(recursosbebidas.ZUMO_PINA, t, t));
        fotosBebidas.put("Tónica", recursosbebidas.obtenerIcono(recursosbebidas.TONICA, t, t));
        fotosBebidas.put("Hielo", recursosbebidas.obtenerIcono(recursosbebidas.HIELO, t, t));
    }
    
    private void cargarMesas() {
    	String mesaSeleccionada = null;
        Compra actual = (Compra) comboCompras.getSelectedItem();
        if (actual != null) {
            mesaSeleccionada = actual.getMesa();
        }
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
        if (mesaSeleccionada != null) {
            for (int i = 0; i < modeloComboCompras.getSize(); i++) {
                if (modeloComboCompras.getElementAt(i).getMesa().equals(mesaSeleccionada)) {
                    comboCompras.setSelectedIndex(i);
                    break;
                }
            }
        }
    }
    
    public void calcularTotales() {
        double total = 0.0;
        for (Producto p : lProducto) {
            total += p.getPrecio() * p.getStock();
        }
        double base = total / 1.21;
        double iva = total - base;

        lblBaseDato.setText(String.format("%.2f €", base));
        lblIVADato.setText(String.format("%.2f €", iva));
        lblTotalDato.setText(String.format("%.2f €", total));
    }

    private void abrirCompras() {
    	if (ventanaReservados == null) {
            JOptionPane.showMessageDialog(this, "No hay ninguna noche abierta. Abre primero 'Clientes VIP y palcos'.");
            return;
        }
        if (comprasAbiertas()) {
        	JOptionPane.showMessageDialog(this, "El seguimiento de la noche ya está en marcha");
        	return;
        }
        hilosCompras.clear();
        for (int i = 0; i < 1; i++) {
            HiloNuevasCompras hilo = new HiloNuevasCompras();
            hilosCompras.add(hilo);
            hilo.start();
        }
        lblEstadoHilos.setText("Siguiendo la noche en directo...");
    }

    private void cerrarCompras() {
        for (HiloNuevasCompras hilo : hilosCompras) {
            hilo.interrupt();
        }
        lblEstadoHilos.setText("Seguimiento: detenido");
    }

    private boolean comprasAbiertas() {
        for (HiloNuevasCompras hilo : hilosCompras) {
            if (hilo.isAlive()) {
                return true;
            }
        }
        return false;
    }

    private class HiloNuevasCompras extends Thread {
        @Override
        public void run() {
            while (!isInterrupted()) {
                try {
                    Thread.sleep(3000);
                    SwingUtilities.invokeLater(() -> cargarMesas());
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
    
    private void guardarFacturaActual() {
    	if (lProducto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay nada que guardar: la factura está vacía.");
            return;
        }
        if (txtMesa.getText().equals("Todas")) {
            JOptionPane.showMessageDialog(this,
                    "'Toda la noche' es solo un resumen. Guarda la factura de cada mesa.");
            return;
        }
        double total = 0.0;
        for (Producto p : lProducto) {
            total += p.getPrecio() * p.getStock();
        }

        FacturaEmitida factura = new FacturaEmitida(
                txtNumeroFactura.getText(),
                txtFecha.getText(),
                txtHora.getText(),
                txtMesa.getText(),
                txtCliente.getText(),
                total,
                new ArrayList<>(lProducto));

        historialFacturas.add(factura);

        JOptionPane.showMessageDialog(this,
                "Factura " + factura.getNumero() + " guardada (" + String.format("%.2f €", total) + ")");

        txtNumeroFactura.setText(generarNumeroFactura());
    }
    
    private void mostrarHistorial() {
        if (historialFacturas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todavía no se ha guardado ninguna factura esta noche.");
            return;
        }

        String[] columnas = { "Nº factura", "Hora", "Mesa", "Cliente", "Total" };
        DefaultTableModel modeloHistorial = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (FacturaEmitida f : historialFacturas) {
            Object[] fila = {
                    f.getNumero(),
                    f.getHora(),
                    f.getMesa(),
                    f.getCliente(),
                    String.format("%.2f €", f.getTotal())
            };
            modeloHistorial.addRow(fila);
        }

        JTable tablaHistorial = new JTable(modeloHistorial);
        tablaHistorial.getTableHeader().setReorderingAllowed(false);
        tablaHistorial.setRowHeight(28);
        JScrollPane scroll = new JScrollPane(tablaHistorial);
        scroll.setPreferredSize(new Dimension(600, 250));

        JPanel pResumen = new JPanel(new GridLayout(0, 1));
        JLabel lblNumFacturas = new JLabel("Facturas guardadas: " + historialFacturas.size());
        lblNumFacturas.setFont(new Font("Arial", Font.BOLD, 14));
        pResumen.add(lblNumFacturas);
        
        double ganancia = sumarFacturas(historialFacturas, 0);
        double base = ganancia / 1.21;
        double iva = ganancia - base;

        JLabel lblGanancia = new JLabel("Ganancia total de la noche: " + String.format("%.2f €", ganancia));
        lblGanancia.setFont(new Font("Arial", Font.BOLD, 18));
        lblGanancia.setForeground(MORADO);
        pResumen.add(lblGanancia);

        JLabel lblDesglose = new JLabel(String.format("(sin IVA %.2f € · IVA %.2f €)", base, iva));
        lblDesglose.setForeground(Color.GRAY);
        pResumen.add(lblDesglose);
        
        FacturaEmitida mayor = facturaMasAlta(historialFacturas, 0);
        JLabel lblMayor = new JLabel("Factura más alta: " + mayor.getNumero() + " - " + mayor.getMesa()
                + " - " + String.format("%.2f €", mayor.getTotal()));
        pResumen.add(lblMayor);

        JPanel pHistorial = new JPanel(new BorderLayout(0, 10));
        pHistorial.add(scroll, BorderLayout.CENTER);
        pHistorial.add(pResumen, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(this, pHistorial, "Historial de la noche", JOptionPane.PLAIN_MESSAGE);
    }
    
 // Suma recursiva de los totales de las facturas guardadas
    private double sumarFacturas(List<FacturaEmitida> facturas, int indice) {
        if (indice == facturas.size()) {
            return 0; // caso base: ya no quedan facturas
        }
        return facturas.get(indice).getTotal() + sumarFacturas(facturas, indice + 1);
    }
    
 // Busca recursivamente la factura con el total más alto
    private FacturaEmitida facturaMasAlta(List<FacturaEmitida> facturas, int indice) {
        if (indice == facturas.size() - 1) {
            return facturas.get(indice); // caso base: solo queda una factura
        }
        FacturaEmitida actual = facturas.get(indice);
        FacturaEmitida mayorDelResto = facturaMasAlta(facturas, indice + 1);
        if (actual.getTotal() >= mayorDelResto.getTotal()) {
            return actual;
        }
        return mayorDelResto;
    }
    
    private String generarNumeroFactura() {
        SimpleDateFormat sdfFechaFactura = new SimpleDateFormat("yyyyMMdd");
        String fechaStr = sdfFechaFactura.format(new Date());

        String numeroFormateado = String.format("%04d", contadorFactura);
        contadorFactura++;
        return "F-" + fechaStr + "-" + numeroFormateado;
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

        public double getTotal() {
            double total = 0.0;
            for (Producto p : productos) {
                total += p.getPrecio() * p.getStock();
            }
            return total;
        }

        // Esto es lo que se muestra en el JComboBox
        @Override
        public String toString() {
            String total = String.format("%.2f €", getTotal());
            if (mesa.equals("Todas")) {
                return "Toda la noche - " + total;
            }
            return mesa + " - " + nombreCliente + " - " + total;
        }
    }
    
 // Factura ya guardada en el historial
    private static class FacturaEmitida {
        private String numero;
        private String fecha;
        private String hora;
        private String mesa;
        private String cliente;
        private double total;
        private List<Producto> lineas;

        public FacturaEmitida(String numero, String fecha, String hora, String mesa,
                              String cliente, double total, List<Producto> lineas) {
            this.numero = numero;
            this.fecha = fecha;
            this.hora = hora;
            this.mesa = mesa;
            this.cliente = cliente;
            this.total = total;
            this.lineas = lineas;
        }

        public String getNumero() { return numero; }
        public String getFecha() { return fecha; }
        public String getHora() { return hora; }
        public String getMesa() { return mesa; }
        public String getCliente() { return cliente; }
        public double getTotal() { return total; }
        public List<Producto> getLineas() { return lineas; }
    }

    public static void main(String[] args) {
        new JFrameFacturas();
    }
}