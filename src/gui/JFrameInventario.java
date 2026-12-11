package gui;


import java.awt.GridLayout;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.table.TableCellRenderer;

import domain.Producto;
import jdbc.GestorBD;

public class JFrameInventario extends JFrame{

	private static final long serialVersionUID = 1L;
	
	private List<Producto> productos;

	private DefaultTableModel modeloDatosProductos;

	private JTable tablaProductos;
	
	private JLabel lblSeleccion;
	
	private JButton btnActualizarStock;
	
	private GestorBD gestorBD;
	
	// para que escogen una categoria y se filtre por ello, puedes filytrar por categoria o poe estado
	private JTextField txtBuscar;
	private JComboBox<String> comboFiltroEstado;
	private JComboBox<String> comboFiltroCategoria;
	
	
	//los valores que van dentro de las tarjetas de informacion
	private JLabel lblnumproductos;
	private JLabel lblstockbajo;
	private JLabel lblstockagotado;
	private JLabel lblprecio;
	
	// Botones para controlar la simulación del Thread que simula el consumo de productos durante los eventos
	private JButton btnIniciar;
	private JButton btnParar;
	
	//Boton para realizar el pedido manualmente y el historial de en cada venta que producto se ha restado del inventario
	private JButton btnPedido;
	private JButton btnHistorial;
	
	private List<String>historial = new ArrayList();
	
	private JButton btnProducto; //para añadir un nuevo producto q no existe
	
	private JButton btnPacks; //para generar packs(el boton para el metodo recursivo)

	// Thread que simulará el consumo de los productos
	private HiloConsumo hiloConsumo;
	
	//Para volver a la ventana principal
	private JButton btnVolver;
	private JFramePrincipal ventanaAnterior;
	//cada foto con su nombre
	private Map<String, ImageIcon> fotosBebidas = new HashMap<>();
	
	// Colores tanto para decorar como para el stock. //IA
	private static final Color MORADO = new Color(124, 58, 237);
	private static final Color BARRA_FONDO = new Color(232, 230, 240);
	private static final Color VERDE = new Color(34, 160, 80);
	private static final Color AMBAR = new Color(230, 160, 20);
	private static final Color ROJO = new Color(220, 60, 60);
	private static final Color OK_FONDO = new Color(214, 240, 222);
	private static final Color OK_TEXTO = new Color(30, 120, 60);
	private static final Color BAJO_FONDO = new Color(253, 236, 180);
	private static final Color BAJO_TEXTO = new Color(150, 100, 10);
	private static final Color AGOTADO_FONDO = new Color(250, 215, 215);
	private static final Color AGOTADO_TEXTO = new Color(180, 40, 40);
	//FIN IA

	public JFrameInventario(JFramePrincipal ventanaAnterior) {
		this.ventanaAnterior = ventanaAnterior;
		
		//carga los productos desde la base de datos
		this.gestorBD = new GestorBD();
		this.gestorBD.inicializarBD();
		this.productos = this.gestorBD.cargarproductos();
		cargarFotos();
		
		// Cabecera del modelo de datos
		Vector<String> cabeceraProductos = new Vector<String>(
		        Arrays.asList("ID", "NOMBRE", "CATEGORÍA",
		                      "PRECIO", "STOCK", "STOCK MÍNIMO", "ESTADO"));

		// Creo el  modelo

		this.modeloDatosProductos = new DefaultTableModel(
				new Vector<Vector<Object>>(), cabeceraProductos) {

				private static final long serialVersionUID = 1L;

				@Override
				public boolean isCellEditable(int row, int column) {
					return false;
				}
		};

		// Creo la JTable y le paso el modelo de datos
		this.tablaProductos = new JTable(this.modeloDatosProductos);

		//Ahora aplicamos el renderizado de la tabla
		//Creo el renderer a aplicar a cada fila
		//Ese renderer cambia el color de las filas en función del stock del producto y su stock mínimo
		//Si el stock == 0, Rojo, no hay stock
		//Si el stock <stockminimo, amarillo
		//Si el stock > stock minimo, verde
		
		TableCellRenderer mirenderer = (table, value, isSelected, hasFocus, row, column) ->  {



		        JLabel result = new JLabel();

		        // Mostrar el valor de la celda
		        if (value != null) {
		            result.setText(value.toString());
		        } else {
		            result.setText("");
		        }
		        
		        if (column == 3 && value != null) {
		            result.setText(String.format("%.2f €", (double) value));
		        }
		        
		        if(column == 0 || column == 3 || column == 5) {
		        	result.setHorizontalAlignment(JLabel.RIGHT);
		        }
		        
		        if(column == 1 && value != null) {
		        	ImageIcon foto = fotosBebidas.get(value.toString());
		        	if(foto != null) {
		        		result.setIcon(foto);
		        	}
		        }
		        
		        result.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
		        result.setOpaque(true);
		       


		        // Coloreo según el stock
		        // Si la fila está seleccionada
		        if (isSelected) { 
		            result.setBackground(table.getSelectionBackground());
		            result.setForeground(table.getSelectionForeground());
		        }else {
		        	result.setBackground(Color.WHITE);
		        }
		        return result;
		    
		};

		// Aplico el renderer a todas las columnas
		
		tablaProductos.setDefaultRenderer(Object.class, mirenderer);
		
		tablaProductos.getTableHeader().setReorderingAllowed(false);
		
		tablaProductos.getColumnModel().getColumn(4).setCellRenderer(new BarraStockRenderer());
		tablaProductos.getColumnModel().getColumn(6).setCellRenderer(new EstadoRenderer());
		
		
		tablaProductos.setRowHeight(34);
		tablaProductos.setShowGrid(false);
		
		tablaProductos.setShowHorizontalLines(true);
		tablaProductos.setGridColor(new Color(235, 233, 242));
		// Fila seleccionada en lila suave (como en la segunda imagen)
		tablaProductos.setSelectionBackground(new Color(240, 236, 252));
		tablaProductos.setSelectionForeground(Color.BLACK);
		tablaProductos.setIntercellSpacing(new Dimension(0, 1));
		int[] anchos = {40, 190, 120, 70, 120, 110, 100};
		for (int i = 0; i < anchos.length; i++) {
		    tablaProductos.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
		}
		
		// Sólo permito la elección de una sola fila de la tabla
		this.tablaProductos.setSelectionMode(
		        ListSelectionModel.SINGLE_SELECTION);

		// Introduzco los productos en el modelo
		for (Producto p : productos) {

		    Vector<Object> fila = new Vector<Object>();

		    fila.add(p.getId());
		    fila.add(p.getNombre());
		    fila.add(p.getCategoria());
		    fila.add(p.getPrecio());
		    fila.add(p.getStock());
		    fila.add(p.getStockmin());
		    fila.add(null);

		    this.modeloDatosProductos.addRow(fila);
		}
		
		//GESTIÓN DE EVENTOS
		// 1- Al seleccionar un producto de la JTable, se muestra debajo su nombre y stock actual.
		// 2- Al pulsar Actualizar stock, aparezca un JOptionPane para introducir la nueva cantidad.
		// 3- Al confirmar, se actualice tanto el objeto Producto del ArrayList como la fila de la tabla.
		//4- El renderizador cambie automáticamente el color según el nuevo stock.
		
		
		// Etiqueta para mostrar el producto seleccionado
		this.lblSeleccion = new JLabel("Selecciona un producto de la tabla");

		// Botón para actualizar el stock
		this.btnActualizarStock = new JButton("Ajustar stock");

		// Inicialmente estará desactivado
		this.btnActualizarStock.setEnabled(false);
		btnActualizarStock.setBackground(MORADO);
		btnActualizarStock.setForeground(Color.WHITE);
		

		// Evento al seleccionar una fila de la tabla
		this.tablaProductos.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseClicked(MouseEvent e) {
				int fila = tablaProductos.getSelectedRow();
				
				if (fila != -1) {
					String nombre = (String) tablaProductos.getValueAt(fila, 1);
					int stock = (int) tablaProductos.getValueAt(fila, 4);
					
					lblSeleccion.setText(
							"Producto seleccionado: " + nombre
							+ " - Stock actual: " + stock);
					//btnActualizarStock.setEnabled(true);
					// Cambio el boton para que no se active cuando se está haciendo la simulación de ventas con el Thread
					btnActualizarStock.setEnabled(
							hiloConsumo == null || !hiloConsumo.isAlive());
				} else {
					lblSeleccion.setText("Selecciona un producto de la tabla");
					btnActualizarStock.setEnabled(false);
			    }
			    
			}
		});

		

		// Evento del botón Actualizar stock, te pide que indroduzcas el nuevo stock del producto seleccionado a traves de un Dialog
		this.btnActualizarStock.addActionListener(e -> {

		    int fila = tablaProductos.getSelectedRow();

		    if (fila != -1) {

		        int id = (int) tablaProductos.getValueAt(fila, 0);

		        // Busco el producto seleccionado en el ArrayList
		        Producto productoSeleccionado = null;

		        for (Producto p : productos) {
		            if (p.getId() == id) {
		                productoSeleccionado = p;
		                break;
		            }
		        }

		        if (productoSeleccionado == null) {
		            JOptionPane.showMessageDialog(this,
		                    "No se ha encontrado el producto.",
		                    "Error", JOptionPane.ERROR_MESSAGE);
		            return;
		        }

		        String respuesta = JOptionPane.showInputDialog(
		                this,
		                "Introduce el nuevo stock de "
		                        + productoSeleccionado.getNombre() + ":",
		                productoSeleccionado.getStock());

		        // Si el usuario cancela, no hacemos nada
		        if (respuesta == null) {
		            return;
		        }

		        try {
		            int nuevoStock = Integer.parseInt(respuesta.trim());

		            if (nuevoStock < 0) {
		                JOptionPane.showMessageDialog(this,
		                        "El stock no puede ser negativo.",
		                        "Error", JOptionPane.ERROR_MESSAGE);
		                return;
		            }

		            // Actualizo el objeto Producto
		            // se guarda antes de que se ajuste el stockanterior y luego compararlo como nuevo
		            int stockanterior = productoSeleccionado.getStock();
		            productoSeleccionado.setStock(nuevoStock);
		            gestorBD.actualizarstock(productoSeleccionado.getId(), nuevoStock);
		            registrar("Ajuste: " + productoSeleccionado.getNombre() + " " + stockanterior + " -> " + nuevoStock);
		            

		            // Actualizo el modelo de la JTable
		            tablaProductos.setValueAt(nuevoStock, fila, 4);
		            tablaProductos.repaint();
		            actualizarResumen();

		            // Actualizo la etiqueta inferior
		            lblSeleccion.setText(
		                    "Producto seleccionado: "
		                    + productoSeleccionado.getNombre()
		                    + " - Stock actual: " + nuevoStock);

		            JOptionPane.showMessageDialog(this,
		                    "Stock actualizado correctamente.");

		        } catch (NumberFormatException ex) {

		            JOptionPane.showMessageDialog(this,
		                    "Debes introducir un número entero válido.",
		                    "Error", JOptionPane.ERROR_MESSAGE);
		        }
		    }
		});

		
		
		//Implemento un MouseListener: Al hacer doble clic sobre una fila, aparece un JOptionPane con la información del producto.
		

		tablaProductos.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseClicked(MouseEvent e) {

				if (e.getClickCount() == 2) {

					int fila = tablaProductos.rowAtPoint(e.getPoint());

					if (fila != -1) {

						mostrarInfoProducto(fila);
					}
				}
			}
		});

		//CREO LOS BOTONES Y SUS LISTENERS para el Thread de simulación de consumo

		// Botón para iniciar la simulación
		
		//Color morado para los botones
		
		btnIniciar = new JButton("Iniciar simulación");
		btnIniciar.setEnabled(true);
		btnIniciar.setBackground(MORADO);
		btnIniciar.setForeground(Color.WHITE);

		btnIniciar.addActionListener(e -> {

		    btnIniciar.setEnabled(false);
		    btnParar.setEnabled(true);
		    btnActualizarStock.setEnabled(false);

		    // Creo y arranco el Thread
		    hiloConsumo = new HiloConsumo();
		    hiloConsumo.start();
		});

		// Botón para detener la simulación
		btnParar = new JButton("Detener simulación");
		btnParar.setEnabled(false);
		btnParar.setBackground(MORADO);
		btnParar.setForeground(Color.WHITE);

		btnParar.addActionListener(e -> {

		    if (hiloConsumo != null) {
		        hiloConsumo.interrupt();
		    }

		    btnParar.setEnabled(false);
		});

		//Creo los botones del historial y del pedido y sus listeners 
		
		btnHistorial = new JButton("Historial");
		btnHistorial.setBackground(MORADO);
		btnHistorial.setForeground(Color.WHITE);
		
		btnPedido = new JButton("Hacer pedido");
		btnPedido.setBackground(MORADO);
		btnPedido.setForeground(Color.WHITE);
		
		btnHistorial.addActionListener(e -> mostrarHistorial());
		
		btnPedido.addActionListener(e -> {
			
			//crear panel para la ventana
			JPanel panellista = new JPanel(new GridLayout(0,4,10,6));
			panellista.add(new JLabel("Producto"));
			panellista.add(new JLabel("Stock"));
			panellista.add(new JLabel("Mínimo"));
			panellista.add(new JLabel("Cantidad a pedir"));
			
			//guardar las posiciones para añadir despues lo que has pedido
			
			List<Integer>posiciones = new ArrayList<>();
			List<JSpinner> spinners = new ArrayList<>();
			
			for (int i = 0; i < productos.size(); i++) {
				Producto p = productos.get(i);
				if(p.getStock() <= p.getStockmin()) {
					JSpinner spinner = new JSpinner(new SpinnerNumberModel(0,0,500,1));
					
					panellista.add(new JLabel(p.getNombre()));
					panellista.add(new JLabel(String.valueOf(p.getStock())));
					panellista.add(new JLabel(String.valueOf(p.getStockmin())));
					panellista.add(spinner);
					
					posiciones.add(i);
					spinners.add(spinner);
					
				}
			}
			
			if(posiciones.isEmpty()) {
				JOptionPane.showMessageDialog(this, "No hay nada al minimo");
				return;
			}
			
			JScrollPane scrollpedido = new JScrollPane(panellista);
			scrollpedido.setPreferredSize(new Dimension(500,300));
			
			JPanel panelpedido = new JPanel(new BorderLayout(0,8));
			panelpedido.add(new JLabel("Elige cuántas unidades pedir de cada producto:"), BorderLayout.NORTH);
			panelpedido.add(scrollpedido, BorderLayout.CENTER);
			
			int result = JOptionPane.showConfirmDialog(this, panelpedido,"pedido a proveedor", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
			
			if(result != JOptionPane.OK_OPTION) {
				return;
			}
			
			//reponer los productos
			int totalunidades = 0;
			int productospedidos = 0;
			
			for (int j = 0; j < posiciones.size(); j++) {
				int i = posiciones.get(j);
				int cantidad = (int) spinners.get(j).getValue();

				if (cantidad > 0) {
					Producto p = productos.get(i);
					p.setStock(p.getStock() + cantidad);
					gestorBD.actualizarstock(p.getId(), p.getStock());
					registrar("Pedido: +" + cantidad + " " + p.getNombre());
					modeloDatosProductos.setValueAt(p.getStock(), i, 4); // columna STOCK

					totalunidades += cantidad;
					productospedidos++;
				}
			}
			if(totalunidades == 0) {
				JOptionPane.showMessageDialog(this, "No se ha pedido nada");
				return;
			}
			actualizarResumen();
			
			JOptionPane.showMessageDialog(this, "Pedido realizado: " + productospedidos + " productos (" + totalunidades + " unidades)");
		});
		
		//crear el boton de packs para el metodo recursivo
		btnPacks = new JButton("Packs para mesa");
		
		btnPacks.setBackground(MORADO);
		btnPacks.setForeground(Color.WHITE);
		btnPacks.addActionListener(e -> mostrarPacks());
		
		// PONEMOS LOS COMPONENTES DE LA VENTANA 
		// Creo el panel principal 
		JPanel principal = new JPanel(new BorderLayout(10, 10));

		// Creo el JScrollPane
		JScrollPane scrollinventario =
		        new JScrollPane(this.tablaProductos);

		scrollinventario.setBorder(
		        new TitledBorder("Lista de productos"));

		this.tablaProductos.setFillsViewportHeight(true);
		
		btnVolver = new JButton("Volver"); 
		btnVolver.setBackground(Color.WHITE);
		btnVolver.setForeground(Color.BLACK);
		
		btnVolver.addActionListener(e -> volverAPantallaPrincipal());
		//titulo y subtitulo para que indique que si clicas dos veces veras la informacion del producto

		JPanel panelSuperior = new JPanel(new BorderLayout());
		panelSuperior.setOpaque(false);
		
		JPanel tituloysub = new JPanel();
		//para que aparezca el titulo arriba y subtitulo abajo
		tituloysub.setLayout(new BoxLayout(tituloysub, BoxLayout.Y_AXIS));
		JLabel lbltitulo = new JLabel("Inventario");
		tituloysub.add(lbltitulo);
		lbltitulo.setFont(new Font("Arial",Font.BOLD, 18));
		JLabel lblsubtitulo = new JLabel("Doble click para ver la información del producto");
		lblsubtitulo.setFont(lblsubtitulo.getFont().deriveFont(Font.ITALIC, 10));
		lblsubtitulo.setForeground(Color.GRAY);
		tituloysub.add(lblsubtitulo);
		
		btnProducto = new JButton("Nuevo producto");
		btnProducto.setBackground(MORADO);
		btnProducto.setForeground(Color.WHITE);
		
		btnProducto.addActionListener(e -> crearNuevoProducto());
		
		JPanel panelIzquierda = new JPanel(new FlowLayout(FlowLayout.LEFT));
		panelIzquierda.add(btnVolver);
		panelIzquierda.add(tituloysub);
		
		//para añadir el boton en la otra esquina
		JPanel panelDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		panelDerecha.add(btnProducto);
		
		panelSuperior.add(panelIzquierda, BorderLayout.CENTER);
		panelSuperior.add(panelDerecha, BorderLayout.EAST);
		
		// IA
		panelSuperior.setBorder(BorderFactory.createCompoundBorder(
		        BorderFactory.createMatteBorder(0, 0, 3, 0, MORADO),
		        BorderFactory.createEmptyBorder(0, 0, 10, 0)));
		
		//Fin IA
		
		//creo los labels para las terjetas
		lblnumproductos = new JLabel();
		lblstockbajo = new JLabel();
		lblstockagotado = new JLabel();
		lblprecio = new JLabel();
		
		//creo un panel para poner una detras de otra y con separacion y luego eso ponerlo en la principal
		JPanel panelTarjetas = new JPanel(new GridLayout(1,4,12,0));
		panelTarjetas.add(crearTarjetas("Productos", lblnumproductos));
		panelTarjetas.add(crearTarjetas("Stock bajo", lblstockbajo));
		panelTarjetas.add(crearTarjetas("Agotados", lblstockagotado));
		panelTarjetas.add(crearTarjetas("Valor total", lblprecio));
		
		//para que se le añadan los datos a las tarjetas
		actualizarResumen();
		
		// creo la barra y lee lo que se escribe
		txtBuscar = new JTextField(20);
		//las opciones de cada filtro
		comboFiltroCategoria = new JComboBox<>(new String[] {"Todas", "Refrescos", "Energéticas", "Cervezas", "Licores", "Otros"});
		comboFiltroEstado = new JComboBox<>(new String[] {"Todos", "OK", "Bajo", "Agotado"});
		
		txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {   // se ha escrito algo
				filtrarProductos();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {   // se ha borrado algo
				filtrarProductos();
			}

			@Override
			public void changedUpdate(DocumentEvent e) { } // no se usa en un JTextField
		});
	
		comboFiltroCategoria.addActionListener(e -> filtrarProductos());
		comboFiltroEstado.addActionListener(e -> filtrarProductos());
		
		JPanel panelfiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
		panelfiltros.add(new JLabel("Buscar:"));
		panelfiltros.add(txtBuscar);
		panelfiltros.add(new JLabel("Categoria:"));
		panelfiltros.add(comboFiltroCategoria);
		panelfiltros.add(new JLabel("Estado:"));
		panelfiltros.add(comboFiltroEstado);
		
		//creo u  panel para poner el pnel superior con el de la tarjetas y luego añadirlo al principal
		JPanel panelarriba = new JPanel(new BorderLayout(0,12));
		panelarriba.add(panelSuperior, BorderLayout.NORTH);
		panelarriba.add(panelTarjetas, BorderLayout.CENTER);
		
		panelarriba.add(panelfiltros, BorderLayout.SOUTH);
		
		principal.add(panelarriba, BorderLayout.NORTH);


		// Tabla en el centro
		principal.add(scrollinventario, BorderLayout.CENTER);


		// Panel inferior
		JPanel panelInferior = new JPanel(new BorderLayout(10, 10));

		// Panel para los botones
		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));

		panelBotones.add(btnActualizarStock);
		panelBotones.add(btnHistorial);
		panelBotones.add(btnPedido);
		panelBotones.add(btnPacks);
		panelBotones.add(btnIniciar);
		panelBotones.add(btnParar);

		// Etiqueta informativa sobre las ventas realizadas durante la simulación con el Thread
		panelInferior.add(lblSeleccion, BorderLayout.NORTH);

		// Botones
		panelInferior.add(panelBotones, BorderLayout.CENTER);


		// Añado panel inferior
		principal.add(panelInferior, BorderLayout.SOUTH);
		
		principal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Añado el panel principal al JFrame
		this.add(principal);

		// Configuración de la ventana
		this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		this.setTitle("INVENTARIO");
		this.setSize(1000, 650);
		this.setLocationRelativeTo(null);
		
		//Generado por IA
		//Sirve para detener el Thread cuando se cierra la ventana
		this.addWindowListener(new java.awt.event.WindowAdapter() {

		    @Override
		    public void windowClosing(java.awt.event.WindowEvent e) {
		        if (hiloConsumo != null) {
		            hiloConsumo.interrupt();
		        }
		    }
		});
		//FIN con IA
	}
	
	//Metodos( el boton de volver generado por IA)
	
	//IA
	private void volverAPantallaPrincipal() {
		// Si la simulación está en marcha, la paro antes de salir
		if (hiloConsumo != null) {
			hiloConsumo.interrupt();
		}
		this.dispose();
		// La principal sigue abierta: solo la pongo delante
		if (ventanaAnterior != null) {
			ventanaAnterior.toFront();
		}
	}
	
	//FIN IA
	
	//una funcion para que cree el panel de las tarjetas de informacion ya que sino tendria que repetir
	//codigo muchas veces.
	
	private JPanel crearTarjetas(String titulo, JLabel lblnumero) {
		JPanel tarjeta = new JPanel();
		tarjeta.setLayout(new GridLayout(0, 1));
		tarjeta.setBackground(Color.WHITE);
		tarjeta.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.BLACK), BorderFactory.createEmptyBorder(10,14,10,14)));
		
		//el titulo de si son todos los productos, o agotados...
		JLabel lbltitutlo = new JLabel(titulo);
		lbltitutlo.setForeground(Color.GRAY);
		
		//el numero que va en grande
		lblnumero.setForeground(Color.black);
		lblnumero.setFont(lblnumero.getFont().deriveFont(Font.BOLD,22));
		
		lbltitutlo.setHorizontalAlignment(JLabel.RIGHT);
		lblnumero.setHorizontalAlignment(JLabel.RIGHT);
		
		tarjeta.add(lbltitutlo);
		tarjeta.add(lblnumero);
		
		return tarjeta;
		
	}
	//esta funcion sirve para ir calculando y con lo que calcule actualizar el contenido de las tarjetas
	private void actualizarResumen() {
		//definimos estos tres para ir sumando 
		int bajos = 0;
		int agotados = 0;
		double valor = 0;
		
		//si es cero se le suma 1 a agotados, si el stockes menor o igual al minimo se le suma uno al bajo
		//y para calcular el precio de td el stock vamos multiplicando el preico con el stock
		for (Producto producto : productos) {
			if(producto.getStock() == 0) {
				agotados ++;
			} else if(producto.getStock() <= producto.getStockmin()) {
				bajos ++;
			}
			valor += producto.getPrecio()*producto.getStock();
		}
		
		//y esto es para que lo calculado anteriormente aparezca en las tarjetas
		lblnumproductos.setText(String.valueOf(productos.size()));
		lblstockbajo.setText(String.valueOf(bajos));
		lblstockagotado.setText(String.valueOf(agotados));
		lblprecio.setText(String.format("%.2f €", valor));
	}
	
	
	// carga la foto de cada bebida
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
	
	// esta funcion es para crear el formulario con los requisitos para añadir un nuveo producto
	private void crearNuevoProducto() {
		
		//crear los campos y añadirlo al panel para que aparezca en el joptionppane
		JTextField txtnombre = new JTextField(15);
		JComboBox<String> comboCategoria = new JComboBox<>(new String[] {"Refrescos", "Energéticas", "Cervezas","Licores","Otros"});
		JTextField txtprecio = new JTextField();
		JTextField txtstock = new JTextField();
		JTextField txtstockmin = new JTextField();
		
		JPanel formulario = new JPanel(new GridLayout(5,2,8,8));
		formulario.add(new JLabel("Nombre: "));
		formulario.add(txtnombre);
		formulario.add(new JLabel("Categoria: "));
		formulario.add(comboCategoria);
		formulario.add(new JLabel("Precio: "));
		formulario.add(txtprecio);
		formulario.add(new JLabel("Stock: "));
		formulario.add(txtstock);
		formulario.add(new JLabel("Stock minimo: "));
		formulario.add(txtstockmin);
		
		int result = JOptionPane.showConfirmDialog(this, formulario, "Nuevo producto",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		
		if(result != JOptionPane.OK_OPTION) {
			return;
		}
		
		String nombre = txtnombre.getText();
		String categoria = (String) comboCategoria.getSelectedItem();
		
		if(nombre.isEmpty()) {
			JOptionPane.showMessageDialog(this, "El nombre no puede estar vacio", "ERROR", JOptionPane.ERROR_MESSAGE);
			return;
		}
		
		// para pasar lo que escriban a lo que tienen que ser.
		// por ejemplo, si es un precio hay que pasarlo a double
		double precio;
		int stock;
		int stockmin;
		
		try {
			precio = Double.parseDouble(txtprecio.getText());
			stock = Integer.parseInt(txtstock.getText());
			stockmin = Integer.parseInt(txtstockmin.getText());
			
		}catch(NumberFormatException ex) {
			JOptionPane.showMessageDialog(this,"El precio debe ser un número y los stocks números enteros","Error", JOptionPane.ERROR_MESSAGE);
			return;
		}
		
		// que aparezca un error en caso de que el precio sea negativo y los dos stocks tambien
		if(precio <= 0 || stock < 0 || stockmin < 0) {
			JOptionPane.showMessageDialog(this, "el precio debe ser mayor que 0 y los stocks no pueden ser negativos", "ERROR", JOptionPane.ERROR_MESSAGE);
			return;

		}
		
		Producto nuevo = new Producto(0, nombre, categoria, precio, stock, stockmin);

		if (!gestorBD.insertarproducto(nuevo)) {
			JOptionPane.showMessageDialog(this, "Ya existe un producto con ese nombre.",
					"ERROR", JOptionPane.ERROR_MESSAGE);
			return;
		}

		recargarDesdeBD();
		registrar("Nuevo producto: " + nombre);
		
		actualizarResumen();
		JOptionPane.showMessageDialog(this, "Producto añadido correctamente.");
		
		
	}
	
	public void recargarDesdeBD() {
		this.productos = gestorBD.cargarproductos();
		this.modeloDatosProductos.setRowCount(0);
		
		for (Producto p : productos) {
			Vector<Object> fila = new Vector<>();
			fila.add(p.getId());
			fila.add(p.getNombre());
			fila.add(p.getCategoria());
			fila.add(p.getPrecio());
			fila.add(p.getStock());
			fila.add(p.getStockmin());
			fila.add(null);
			this.modeloDatosProductos.addRow(fila);
		}
		actualizarResumen();
	}
	
	// para registrar todos los movimientos que se hacen en el inventario, tanto ajustar ek stock, añadir, vender...
	//metodo con IA
	private void registrar(String texto) {
	
		String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
		historial.add(hora + " - " + texto);
	}
	//fin IA
	
	// crea la ventana historial
	
	private void mostrarHistorial() {
		if (historial.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Todavía no hay movimientos.");
			return;
		}

		// Recorro la lista al revés para que lo último salga arriba
		String texto = "";
		for (int i = historial.size() - 1; i >= 0; i--) {
			texto += historial.get(i) + "\n";
		}

		JTextArea area = new JTextArea(texto);
		area.setEditable(false); // solo para leer

		JScrollPane scroll = new JScrollPane(area);
		scroll.setPreferredSize(new Dimension(450, 300));

		JOptionPane.showMessageDialog(this, scroll, "Historial de movimientos", JOptionPane.PLAIN_MESSAGE);
	}
	
	//vacia la tabla y los que cumplen lo que pone en el filtro se añaden
	private void filtrarProductos() {
		String texto = txtBuscar.getText().toLowerCase();
		String categoriaElegida = (String) comboFiltroCategoria.getSelectedItem();
		String estadoelegido = (String) comboFiltroEstado.getSelectedItem();
		
		modeloDatosProductos.setRowCount(0);
		
		for (Producto p : productos) {
			String estado = textoEstado(p.getStock(), p.getStockmin());
			
			boolean coincideNombre = p.getNombre().toLowerCase().contains(texto);
			boolean coincideCategoria = categoriaElegida.equals("Todas") || p.getCategoria().equals(categoriaElegida);
			boolean coincideEstado = estadoelegido.equals("Todos") || estado.equals(estadoelegido);
			
			if (coincideNombre && coincideCategoria && coincideEstado) {
				Vector<Object> fila = new Vector<>();
				fila.add(p.getId());
				fila.add(p.getNombre());
				fila.add(p.getCategoria());
				fila.add(p.getPrecio());
				fila.add(p.getStock());
				fila.add(p.getStockmin());
				fila.add(null);
				modeloDatosProductos.addRow(fila);
			}
		}
		if (!texto.isEmpty() || !categoriaElegida.equals("Todas") || !estadoelegido.equals("Todos")) {
			// Hay filtro: desactivo los botones que cambian el stock
			btnPedido.setEnabled(false);
			btnProducto.setEnabled(false);
			btnIniciar.setEnabled(false);
		} else {
			// No hay filtro: los vuelvo a activar
			btnPedido.setEnabled(true);
			btnProducto.setEnabled(true);

			// Iniciar solo si no hay ya una simulación en marcha
			if (hiloConsumo == null || !hiloConsumo.isAlive()) {
				btnIniciar.setEnabled(true);
			}
		}
		btnActualizarStock.setEnabled(false);
	}
	
	//pide el presupuesto , calcula los packs y muestra los packs
	private void mostrarPacks() {
		
		// que ponga el presupuesto y el maximo de bebidas
		JSpinner spinnerpresupuesto = new JSpinner(new SpinnerNumberModel(20,1,200,1));
		JSpinner spinnermax = new JSpinner(new SpinnerNumberModel(3,1,4,1));
		
		JPanel paneldatos = new JPanel(new GridLayout(2,2,8,8));
		paneldatos.add(new JLabel("Presupuesto: "));
		paneldatos.add(spinnerpresupuesto);
		paneldatos.add(new JLabel("Maximo bebidas: "));
		paneldatos.add(spinnermax);
		
		int result = JOptionPane.showConfirmDialog(this, paneldatos, "Packs generados", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if(result != JOptionPane.OK_OPTION) {
			return;
		}
		
		int presupuesto = (int) spinnerpresupuesto.getValue();
		int max = (int) spinnermax.getValue();
		
		List<Producto> disponibles = new ArrayList<>();
		for (Producto producto : productos) {
			if(producto.getStock()>0) {
				disponibles.add(producto);
			}
		}
		
		List<String>packs = new ArrayList<>();
		generarPacks(disponibles, 0, new ArrayList<>(), 0, presupuesto, max, packs);
		
		String texto = "";
		for (String pack : packs) {
			texto += pack + "\n";
		}
		
		JTextArea area = new JTextArea(texto);
		area.setEditable(false);
		
		JScrollPane scroll = new JScrollPane(area);
		scroll.setPreferredSize(new Dimension(450, 350));
		JOptionPane.showMessageDialog(this, scroll, packs.size() + " packs posibles con " + presupuesto + " € (maximo " + max + " bebidas)", JOptionPane.PLAIN_MESSAGE);
		
	}
	
	//METODO RECURSIVO: te dan un presupuesto y vas llamando al metodo para que te calcule diferentes packs con bebidas que puedes beber. 
	//teniendo en cuenta si hay stock o no
	//un producto se crea la lista y luego a la hora de meter otro producto mas se crea otra lista.
	//para que este tanto el producto solo, con la combinacion. Mientras se ajuste al presupuesto si no nada.
	//y asi se le puedan añadir otros productos.
	
	private void generarPacks(List<Producto>disponibles, int indice, List<Producto>packactual, double totalactual, double presupuesto, int maxbebidas, List<String> resultado) {
		
		if(indice == disponibles.size()){
			//primero como cuando la lista cuando llega el caso base no se guarda directamente
			//asi que habria que comprobar que esa lista no esta vacia y añadirlo al resultado
			if(!packactual.isEmpty()) {
				//el texto para que luego aparezca en pantalla la lisya
				String nombres = "";
				for (int i = 0; i < packactual.size(); i++) {
					if(i > 0) {
						nombres = nombres + " + ";
					}
					nombres = nombres + packactual.get(i).getNombre();
				}
				resultado.add(nombres + " -> " + String.format("%.2f€", totalactual));
			}
		}else {
			//al indice se le va sumando más uno para que recurra toda la lista de disponibles
			//por ello el caso base es el indice que cuando recorre toda la lista termina
			Producto p = disponibles.get(indice);
			
			//meter el producto a la lista y con eso se crea una nueva lista 
			// y llamas al metodo otra vez 
			if(totalactual + p.getPrecio() <= presupuesto && packactual.size() < maxbebidas) {
				List<Producto> nuevopack = new ArrayList<>(packactual);
				nuevopack.add(p);
				generarPacks(disponibles, indice +1, nuevopack, totalactual + p.getPrecio(), presupuesto, maxbebidas, resultado);
			}
			//y se vuelve a llamar al metodo sin que se añadan ese producto y pasa al siguiente
			generarPacks(disponibles, indice + 1, packactual, totalactual, presupuesto, maxbebidas, resultado);	
		}
	}
	
	
	
	private static String textoEstado(int stock, int stockmin) {
		if (stock == 0) return "Agotado";
		if (stock <= stockmin) return "Bajo";
		return "OK";
	}
	
	//Generado con IA
	private static void pintarBarra(Graphics g, int x, int y, int ancho, int alto,
            int stock, int stockmin) {
// Fondo de la barra
g.setColor(BARRA_FONDO);
g.fillRect(x, y, ancho, alto);

if (stock == 0) {
// Agotado: solo una marca roja al principio, como en la segunda imagen
g.setColor(ROJO);
g.fillRect(x, y, 3, alto);
return;
}

int maximo = Math.max(stockmin * 2, 1);
double proporcion = Math.min(1.0, stock / (double) maximo);
int relleno = Math.max(3, (int) Math.round(ancho * proporcion));

g.setColor(stock <= stockmin ? AMBAR : VERDE);
g.fillRect(x, y, relleno, alto);
}
	
	
//FIN DE GENERADO CON IA
	
	private static class BarraStockRenderer extends JComponent implements TableCellRenderer {

		private static final long serialVersionUID = 1L;
		private int stock;
		private int stockmin;
		private Color fondo;

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value,
				boolean isSelected, boolean hasFocus, int row, int column) {
			stock = (int) table.getValueAt(row, 4);
			stockmin = (int) table.getValueAt(row, 5);
			fondo = isSelected ? table.getSelectionBackground() : Color.WHITE; // fondo de la celda
			// Al pasar el ratón se ve el número exacto
			setToolTipText(stock + " unidades (mínimo " + stockmin + ")");
			setFont(table.getFont().deriveFont(Font.BOLD));
			return this;
		}
		
		//IA esta parte de pintar

		@Override
		protected void paintComponent(Graphics g) {
			g.setColor(fondo);
			g.fillRect(0, 0, getWidth(), getHeight());

			// Dejo hueco a la derecha para el número
			int alto = 8;
			int anchoNumero = 36;
			pintarBarra(g, 8, (getHeight() - alto) / 2, getWidth() - 16 - anchoNumero, alto, stock, stockmin);

			// Pinto el número de stock a la derecha de la barra
			g.setFont(getFont());
			g.setColor(Color.BLACK);
			FontMetrics fm = g.getFontMetrics();
			String texto = String.valueOf(stock);
			int x = getWidth() - 8 - fm.stringWidth(texto);                // pegado a la derecha
			int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();   // centrado en vertical
			g.drawString(texto, x, y);
		}
	}
	

		private static class EstadoRenderer extends JComponent implements TableCellRenderer {

			private static final long serialVersionUID = 1L;
			private String texto;
			private Color fondo;
			private Color fondoEtiqueta;
			private Color colorTexto;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,
					boolean isSelected, boolean hasFocus, int row, int column) {
				int stock = (int) table.getValueAt(row, 4);
				int stockmin = (int) table.getValueAt(row, 5);
				texto = textoEstado(stock, stockmin);
				fondo = isSelected ? table.getSelectionBackground() : Color.WHITE; // fondo de la celda
				fondoEtiqueta = colorFondoEstado(texto);
				colorTexto = colorTextoEstado(texto);
				setFont(table.getFont().deriveFont(Font.BOLD, 12f));
				return this;
			}
			
			//PAINT IA

			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g;
				g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
						RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

				g2.setColor(fondo);
				g2.fillRect(0, 0, getWidth(), getHeight());

				// Etiqueta rectangular (esquinas cuadradas)
				int anchoEtiqueta = 76;
				int altoEtiqueta = 22;
				int x = 8;
				int y = (getHeight() - altoEtiqueta) / 2;
				g2.setColor(fondoEtiqueta);
				g2.fillRect(x, y, anchoEtiqueta, altoEtiqueta);

				// Texto centrado dentro de la etiqueta
				g2.setFont(getFont());
				FontMetrics fm = g2.getFontMetrics();
				int tx = x + (anchoEtiqueta - fm.stringWidth(texto)) / 2;
				int ty = y + (altoEtiqueta - fm.getHeight()) / 2 + fm.getAscent();
				g2.setColor(colorTexto);
				g2.drawString(texto, tx, ty);
			}
		}
		private static Color colorFondoEstado(String estado) {
			switch (estado) {
				case "Agotado": return AGOTADO_FONDO;
				case "Bajo":    return BAJO_FONDO;
				default:        return OK_FONDO;
			}
		}
		
		private static Color colorTextoEstado(String estado) {
			switch (estado) {
				case "Agotado": return AGOTADO_TEXTO;
				case "Bajo":    return BAJO_TEXTO;
				default:        return OK_TEXTO;
			}
		}
		
		private void mostrarInfoProducto(int fila) {

			JPanel contenido = crearPanelInfoProducto(fila);
		

			JOptionPane.showOptionDialog(
					this,
					contenido,
					"Información del producto",
					JOptionPane.DEFAULT_OPTION,
					JOptionPane.PLAIN_MESSAGE,  
					null,
					new Object[] { "Cerrar" },  
					"Cerrar");
		}
		
		private JPanel crearPanelInfoProducto(int fila) {

			int id = (int) tablaProductos.getValueAt(fila, 0);
			String nombre = (String) tablaProductos.getValueAt(fila, 1);
			String categoria = (String) tablaProductos.getValueAt(fila, 2);
			double precio = (double) tablaProductos.getValueAt(fila, 3);
			int stock = (int) tablaProductos.getValueAt(fila, 4);
			int stockmin = (int) tablaProductos.getValueAt(fila, 5);
			String estado = textoEstado(stock, stockmin);

			Color gris = new Color(120, 120, 135);

			JPanel contenido = new JPanel(new BorderLayout(24, 0));
			contenido.setBorder(BorderFactory.createEmptyBorder(10, 6, 10, 6));

			JLabel foto = new JLabel("foto del producto", JLabel.CENTER);
			foto.setPreferredSize(new Dimension(180, 210));
			foto.setOpaque(true);
			foto.setBackground(new Color(232, 228, 250));
			foto.setForeground(new Color(110, 85, 190));
			foto.setBorder(BorderFactory.createDashedBorder( new Color(165, 145, 225), 1, 4, 3, false));
			
			String archivoFoto = null;
			switch (id) {
				case 1:  archivoFoto = "cocacola.png"; break;
				case 2:  archivoFoto = "cocazero.png"; break;
				case 3:  archivoFoto = "fanta.jpeg"; break;
				case 4:  archivoFoto = "fantal.jpeg"; break;
				case 5:  archivoFoto = "sprite.jpg"; break;
				case 6:  archivoFoto = "redbull.png"; break;
				case 7:  archivoFoto = "monster.jpg"; break;
				case 8:  archivoFoto = "redbull.jpeg"; break;   
				case 9:  archivoFoto = "heineken.png"; break;
				case 10: archivoFoto = "estrella.png"; break;
				case 11: archivoFoto = "mahou.png"; break;
				case 12: archivoFoto = "cervezasin.png"; break;
				case 13: archivoFoto = "vodka.png"; break;
				case 14: archivoFoto = "ron.png"; break;
				case 15: archivoFoto = "whisky.png"; break;
				case 16: archivoFoto = "ginebra.png"; break;
				case 17: archivoFoto = "tekila.jpg"; break;
				case 18: archivoFoto = "jager.jpg"; break;
				case 19: archivoFoto = "agua.jpeg"; break;
				case 20: archivoFoto = "zumo.png"; break;      
				case 21: archivoFoto = "tonica.png"; break;
				case 22: archivoFoto = "hielo.jpg"; break;
			}

			// Pongo la foto en lugar del texto "foto del producto"
			ImageIcon icono = new ImageIcon("Resources/Images/" + archivoFoto);
	
			Image escalada = icono.getImage().getScaledInstance(180, 210, Image.SCALE_SMOOTH);
			foto.setIcon(new ImageIcon(escalada));
			foto.setText("");
			

			JPanel panelFoto = new JPanel(new BorderLayout());
			panelFoto.add(foto, BorderLayout.NORTH);
			contenido.add(panelFoto, BorderLayout.WEST);

			
			JPanel datos = new JPanel();
			datos.setLayout(new BoxLayout(datos, BoxLayout.Y_AXIS));

			JLabel lblNombre = new JLabel(nombre);
			lblNombre.setFont(lblNombre.getFont().deriveFont(Font.BOLD, 24));

			JLabel lblCategoria = new JLabel(categoria + " · ID " + id);
			lblCategoria.setFont(lblCategoria.getFont().deriveFont(Font.PLAIN, 14));
			lblCategoria.setForeground(gris);

			JLabel lblPrecio = new JLabel(String.format("%.2f €", precio));
			lblPrecio.setFont(lblPrecio.getFont().deriveFont(Font.BOLD, 15));

			JLabel lblStock = new JLabel(stock + " unidades (mínimo " + stockmin + ")");
			lblStock.setFont(lblStock.getFont().deriveFont(Font.PLAIN, 15));
			
			// Barra de stock 
			JComponent barra = new JComponent() {
				private static final long serialVersionUID = 1L;
				@Override
				protected void paintComponent(Graphics g) {
					pintarBarra(g, 0, 0, getWidth(), getHeight(), stock, stockmin);
				}
			};
			barra.setPreferredSize(new Dimension(320, 8));
			barra.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));

			// Etiqueta de estado 
			JLabel lblEstado = new JLabel(estado.equals("OK") ? "Stock correcto"
					: estado.equals("Bajo") ? "Stock bajo" : "Agotado");
			lblEstado.setOpaque(true);
			lblEstado.setBackground(colorFondoEstado(estado));
			lblEstado.setForeground(colorTextoEstado(estado));
			lblEstado.setFont(lblEstado.getFont().deriveFont(Font.BOLD, 13));
			lblEstado.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
			
			JLabel lblTituloPrecio = new JLabel("PRECIO");
			lblTituloPrecio.setFont(lblTituloPrecio.getFont().deriveFont(Font.PLAIN, 12));
			
			lblTituloPrecio.setForeground(gris);

			JLabel lblTituloStock = new JLabel("STOCK");
			
			lblTituloStock.setFont(lblTituloStock.getFont().deriveFont(Font.PLAIN, 12));
			
			lblTituloStock.setForeground(gris);

			JLabel lblTituloEstado = new JLabel("ESTADO");
			
			lblTituloEstado.setFont(lblTituloEstado.getFont().deriveFont(Font.PLAIN, 12));
			lblTituloEstado.setForeground(gris);
			
			lblNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
			lblCategoria.setAlignmentX(Component.LEFT_ALIGNMENT);
			lblTituloPrecio.setAlignmentX(Component.LEFT_ALIGNMENT);
			lblPrecio.setAlignmentX(Component.LEFT_ALIGNMENT);
			lblTituloStock.setAlignmentX(Component.LEFT_ALIGNMENT);
			lblStock.setAlignmentX(Component.LEFT_ALIGNMENT);
			barra.setAlignmentX(Component.LEFT_ALIGNMENT);
			lblTituloEstado.setAlignmentX(Component.LEFT_ALIGNMENT);
			lblEstado.setAlignmentX(Component.LEFT_ALIGNMENT);

			datos.add(lblNombre);
			datos.add(lblCategoria);
			datos.add(Box.createVerticalStrut(14));
			datos.add(lblTituloPrecio);
			datos.add(lblPrecio);
			datos.add(Box.createVerticalStrut(12));
			datos.add(lblTituloStock);
			datos.add(lblStock);
			datos.add(Box.createVerticalStrut(6));
			datos.add(barra);
			datos.add(Box.createVerticalStrut(12));
			datos.add(lblTituloEstado);
			datos.add(Box.createVerticalStrut(4));
			datos.add(lblEstado);

			contenido.add(datos, BorderLayout.CENTER);
			return contenido;
		}

	//CREO EL THREAD PARA DIMULAR EL CONSUMO DE PRODUCTOS
	private class HiloConsumo extends Thread {

		@Override
		public void run() {

			// Simulo 50 intentos de venta
			for (int i = 0; i < 50 && !isInterrupted(); i++) {

				// Selecciono un producto aleatoriamente
				int posicion = (int) (Math.random() * productos.size());

				// Actualizo el inventario desde el Thread
				SwingUtilities.invokeLater(() -> {

					if (isInterrupted()) {
						return;
					}

					Producto p = productos.get(posicion);

					// Compruebo que quedan existencias
					if (p.getStock() > 0) {

						// Descuento una unidad
						p.setStock(p.getStock() - 1);
						gestorBD.actualizarstock(p.getId(), p.getStock());
						//registrar la venta y llama al metodo registrar
						registrar("Venta: " + p.getNombre() + " (quedan " +  p.getStock() + ")");

						// Actualizo la tabla
						modeloDatosProductos.setValueAt(
								p.getStock(), posicion, 4);
						
						// Actualizo el renderizado de toda la fila, para que cambie el color de toda la fila del producto si es necesario 
						modeloDatosProductos.fireTableRowsUpdated(posicion, posicion);
						actualizarResumen();

						// Actualizo la informacion el el label de información de la ventana JFrameInventario
						lblSeleccion.setText(
								"Venta: " + p.getNombre()
								+ " - Stock restante: " + p.getStock());
					}
				});

				// Espero entre ventas 1000
				try {
					Thread.sleep(1000);

				} catch (InterruptedException e) {
					interrupt();
					break;
				}
			}

			// Al terminar, recupero el estado de los botones
			SwingUtilities.invokeLater(() -> {

				btnIniciar.setEnabled(true);
				btnParar.setEnabled(false);
				//Activo o desactivo el botón Actualizar stock dependiendo de si hay una fila seleccionada en la JTable o no.
				btnActualizarStock.setEnabled(
						tablaProductos.getSelectedRow() != -1);
			});
		}
	} //FIN THREAS
 
	

}//FIN CLASE

