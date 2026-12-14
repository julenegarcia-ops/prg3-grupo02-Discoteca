package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;

import domain.Canal;
import domain.Entrada;
import domain.GestorEntradas;
import domain.TipoEntrada;

public class JFrameEntradas extends JFrame {

	private static final long serialVersionUID = 1L;

	// COLORES
	private static final Color MORADO = new Color(124, 58, 237);
	private static final Color FONDO = new Color(245, 243, 250);
	private static final Color VERDE = new Color(34, 139, 34);
	private static final Color AZUL = new Color(45, 95, 165);
	private static final Color ROJO = new Color(180, 45, 45);
	private static final Color GRIS = new Color(110, 110, 110);
	private static final Color VIP_FONDO = new Color(253, 243, 200);
	private static final Color ONLINE_TEXTO = new Color(30, 110, 200);

	private GestorEntradas gestor;
	private EntradaTableModel modelo;
	private JTable tabla;
	private JLabel lblWeb;
	private List<HiloComprador> compradores = new ArrayList<>();
	private boolean avisoSoldOutDado = false;

	public JFrameEntradas() {
		gestor = new GestorEntradas();

		setTitle("Venta de entradas");
		setSize(1050, 550);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // cierra solo esta ventana, no la app
		setLocationRelativeTo(null);

		JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
		panelPrincipal.setBackground(FONDO);
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// TITULO
		JLabel lblTitulo = new JLabel("VENTA DE ENTRADAS", SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
		lblTitulo.setForeground(MORADO);
		lblTitulo.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
		panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

		// TABLA
		modelo = new EntradaTableModel(gestor.getEntradas());
		tabla = new JTable(modelo);
		tabla.getTableHeader().setReorderingAllowed(false);
		tabla.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
		tabla.setFont(new Font("Arial", Font.PLAIN, 13));
		tabla.setRowHeight(34);
		tabla.setShowVerticalLines(false);
		tabla.setGridColor(new Color(235, 233, 242));
		tabla.setIntercellSpacing(new Dimension(0, 1));
		tabla.setSelectionBackground(new Color(240, 236, 252));
		tabla.setSelectionForeground(Color.BLACK);
		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		int[] anchos = { 40, 150, 100, 70, 220, 90, 80 };
		for (int i = 0; i < anchos.length; i++) {
			tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
		}

		// RENDERER TABLA
		// las VIP con fondo amarillo y el canal ONLINE en azul
		TableCellRenderer renderer = (table, value, isSelected, hasFocus, row, column) -> {
			JLabel result = new JLabel();
			if (value != null) {
				result.setText(value.toString());
			}
			result.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
			result.setFont(new Font("Arial", Font.PLAIN, 13));
			result.setOpaque(true);

			Entrada entrada = modelo.getEntrada(row);

			if (isSelected) {
				result.setBackground(table.getSelectionBackground());
			} else if (entrada.getTipo() == TipoEntrada.VIP) {
				result.setBackground(VIP_FONDO);
			} else {
				result.setBackground(Color.WHITE);
			}

			if (column == 5 && entrada.getCanal() == Canal.ONLINE) {
				result.setForeground(ONLINE_TEXTO);
				result.setFont(new Font("Arial", Font.BOLD, 13));
			}
			if (column == 0 || column == 6) {
				result.setHorizontalAlignment(SwingConstants.CENTER);
			}
			return result;
		};
		tabla.setDefaultRenderer(Object.class, renderer);

		JScrollPane scroll = new JScrollPane(tabla);
		scroll.getViewport().setBackground(Color.WHITE);
		scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 215, 235)));
		panelPrincipal.add(scroll, BorderLayout.CENTER);

		// BOTONES
		JPanel panelBotones = new JPanel();
		panelBotones.setBackground(FONDO);
		panelBotones.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(MORADO, 2), "Taquilla y web"));
		JButton btnVender = new JButton("Registrar venta");
		JButton btnDevolver = new JButton("Devolver");
		JButton btnAforo = new JButton("Ver aforo");
		JButton btnAbrirWeb = new JButton("Abrir web");
		JButton btnCerrarWeb = new JButton("Cerrar web");
		JButton btnVolver = new JButton("Volver");
		estiloBoton(btnVender, MORADO);
		estiloBoton(btnDevolver, MORADO);
		estiloBoton(btnAforo, MORADO);
		estiloBoton(btnAbrirWeb, MORADO);
		estiloBoton(btnCerrarWeb, MORADO);
		estiloBoton(btnVolver, Color.WHITE);
		btnVolver.setForeground(Color.black);
		lblWeb = new JLabel("Web: cerrada");
		lblWeb.setFont(new Font("Arial", Font.BOLD, 13));
		lblWeb.setForeground(ROJO);
		panelBotones.add(btnVender);
		panelBotones.add(btnDevolver);
		panelBotones.add(btnAforo);
		panelBotones.add(btnAbrirWeb);
		panelBotones.add(btnCerrarWeb);
		panelBotones.add(btnVolver);
		panelBotones.add(lblWeb);
		panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

		btnVender.addActionListener(e -> {
			JDialogVenta dialogo = new JDialogVenta(this, gestor);
			dialogo.setVisible(true); // al ser modal, espera aqui hasta que se cierre
			actualizarTabla();
		});

		btnDevolver.addActionListener(e -> devolver());

		btnAforo.addActionListener(e -> {
			JDialogAforo dialogo = new JDialogAforo(this, gestor);
			dialogo.setVisible(true);
		});

		btnAbrirWeb.addActionListener(e -> abrirWeb());
		btnCerrarWeb.addActionListener(e -> cerrarWeb());
		btnVolver.addActionListener(e -> dispose());

		// si cierran la ventana con la web abierta, paro los hilos
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				cerrarWeb();
			}
		});

		add(panelPrincipal);
	}

	// ESTILO BOTONES
	private void estiloBoton(JButton boton, Color color) {
		boton.setBackground(color);
		boton.setForeground(Color.WHITE);
		boton.setFont(new Font("Arial", Font.BOLD, 12));
		boton.setFocusPainted(false);
	}

	public void actualizarTabla() {
		modelo.setEntradas(gestor.getEntradas());
	}

	private void abrirWeb() {
		if (webAbierta()) {
			JOptionPane.showMessageDialog(this, "La web ya esta abierta");
			return;
		}
		if (gestor.todoVendido()) {
			JOptionPane.showMessageDialog(this, "Ya no quedan plazas en ningun evento", "SOLD OUT",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		avisoSoldOutDado = false;
		compradores.clear();
		for (int i = 0; i < 3; i++) {
			HiloComprador hilo = new HiloComprador(gestor, this);
			compradores.add(hilo);
			hilo.start();
		}
		lblWeb.setText("Web: abierta (3 compradores)");
		lblWeb.setForeground(VERDE);
	}

	private void cerrarWeb() {
		for (HiloComprador hilo : compradores) {
			hilo.interrupt();
		}
		lblWeb.setText("Web: cerrada");
		lblWeb.setForeground(ROJO);
	}

	private boolean webAbierta() {
		for (HiloComprador hilo : compradores) {
			if (hilo.isAlive()) {
				return true;
			}
		}
		return false;
	}

	// la llaman los 3 hilos al llenarse todo, pero el aviso solo sale una vez
	public void avisarSoldOut() {
		if (avisoSoldOutDado) {
			return;
		}
		avisoSoldOutDado = true;
		cerrarWeb();
		lblWeb.setText("Web: cerrada (SOLD OUT)");
		JOptionPane.showMessageDialog(this, "SOLD OUT: todos los eventos estan llenos", "SOLD OUT",
				JOptionPane.INFORMATION_MESSAGE);
	}

	private void devolver() {
		int fila = tabla.getSelectedRow();

		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona una entrada de la tabla", "Aviso",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		Entrada entrada = modelo.getEntrada(fila);
		int respuesta = JOptionPane.showConfirmDialog(this,
				"¿Devolver la entrada nº " + entrada.getNumero() + " de " + entrada.getNombre() + "?", "Devolver",
				JOptionPane.YES_NO_OPTION);

		if (respuesta == JOptionPane.YES_OPTION) {
			gestor.devolver(entrada);
			actualizarTabla();
		}
	}
}
