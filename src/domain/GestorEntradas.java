package domain;

import java.util.ArrayList;
import java.util.List;

import jdbc.GestorBDEntradas;

public class GestorEntradas {

	private GestorBDEntradas bd = new GestorBDEntradas();
	private List<Evento> eventos = new ArrayList<>();
	private List<Entrada> entradas = new ArrayList<>();
	private int siguienteNumero = 1;

	// CARGAR DE LA BD
	// los eventos (fechas) y las entradas vendidas ya no se inventan: salen de la BD
	public GestorEntradas() {
		bd.inicializarBD();
		eventos = bd.cargarFechas();
		entradas = bd.cargarEntradas(eventos);

		// el siguiente numero es uno mas que el mayor que ya hay
		for (Entrada e : entradas) {
			if (e.getNumero() >= siguienteNumero) {
				siguienteNumero = e.getNumero() + 1;
			}
		}
	}

	// el aforo libre se lee de la BD porque Garazi tambien lo gasta con sus reservas
	public synchronized int plazasLibres(Evento evento) {
		return bd.aforoLibre(evento.getId());
	}

	public double calcularPrecio(Evento evento, TipoEntrada tipo) {
		return tipo.getPrecio() * evento.getAjustePrecio();
	}

	// VENDER
	// synchronized: solo entra un hilo a la vez, asi no se vende la misma plaza dos veces
	// devuelve null si no quedan plazas
	public synchronized Entrada vender(Evento evento, TipoEntrada tipo, Canal canal, String nombre, String dni) {
		if (!bd.restarAforo(evento.getId(), 1)) {
			return null;
		}
		Entrada nueva = new Entrada(siguienteNumero, evento, tipo, canal, nombre, dni, calcularPrecio(evento, tipo));
		siguienteNumero++;
		bd.insertarEntrada(nueva);
		entradas.add(nueva);
		return nueva;
	}

	public synchronized void devolver(Entrada entrada) {
		bd.borrarEntrada(entrada.getNumero());
		bd.sumarAforo(entrada.getEvento().getId(), 1);
		entradas.remove(entrada);
	}

	public List<Evento> getEventos() {
		return eventos;
	}

	// devuelve una copia: la tabla lee la copia mientras los hilos siguen vendiendo en la original
	public synchronized List<Entrada> getEntradas() {
		return new ArrayList<>(entradas);
	}

	public boolean todoVendido() {
		for (Evento ev : eventos) {
			if (plazasLibres(ev) > 0) {
				return false;
			}
		}
		return true;
	}
}
