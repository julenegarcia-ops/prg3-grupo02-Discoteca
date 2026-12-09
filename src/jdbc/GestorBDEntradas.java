package jdbc;
//ESTE GESTOR SE ENCARGA DE EVENTOS, FECHAS Y ENTRADAS (LO COMPARTIMOS GARAZI Y YO)

import java.sql.Connection;

import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import domain.Canal;
import domain.Entrada;
import domain.ReservaEvento;
import domain.Evento;
import domain.TipoEntrada;

public class GestorBDEntradas {

	private static final String SQLITE_FILE = "resources/db/discoteca.db";
	private static final String CONNECTION_STRING = "jdbc:sqlite:" + SQLITE_FILE;

	public GestorBDEntradas() {
		try {
			Class.forName("org.sqlite.JDBC");
		} catch (ClassNotFoundException e) {
			System.err.format("* Error al cargar el driver de la BBDD: %s\n", e.getMessage());
		}
	}

	// CREAR TABLAS
	public void inicializarBD() {
		String sqlEvento = "CREATE TABLE IF NOT EXISTS EVENTO ("
				+ "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "NOMBRE TEXT NOT NULL UNIQUE, "
				+ "AJUSTE_PRECIO REAL NOT NULL)";

		// ESTADO: LIBRE, AGOTADA o MONTADA
		String sqlFecha = "CREATE TABLE IF NOT EXISTS FECHA ("
				+ "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "EVENTO_ID INTEGER NOT NULL, "
				+ "FECHA TEXT NOT NULL, "
				+ "AFORO INTEGER NOT NULL, "
				+ "AFORO_LIBRE INTEGER NOT NULL, "
				+ "ESTADO TEXT NOT NULL, "
				+ "FOREIGN KEY(EVENTO_ID) REFERENCES EVENTO(ID))";

		String sqlEntrada = "CREATE TABLE IF NOT EXISTS ENTRADA ("
				+ "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "FECHA_ID INTEGER NOT NULL, "
				+ "TIPO TEXT NOT NULL, "
				+ "CANAL TEXT NOT NULL, "
				+ "NOMBRE TEXT NOT NULL, "
				+ "DNI TEXT NOT NULL, "
				+ "PRECIO REAL NOT NULL, "
				+ "FOREIGN KEY(FECHA_ID) REFERENCES FECHA(ID))";
		
		 String sqlReserva = "CREATE TABLE IF NOT EXISTS RESERVA ("
                 + "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                 + "FECHA_ID INTEGER NOT NULL, "
                 + "CLIENTE TEXT NOT NULL, "
                 + "DNI TEXT NOT NULL, "
                 + "PERSONAS INTEGER NOT NULL, "
                 + "FOREIGN KEY(FECHA_ID) REFERENCES FECHA(ID))";
		 
		String sqlCount = "SELECT COUNT(*) FROM EVENTO";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
			 Statement stmt = con.createStatement()) {

			stmt.execute(sqlEvento);
			stmt.execute(sqlFecha);
			stmt.execute(sqlEntrada);
			stmt.execute(sqlReserva);

			try (ResultSet rs = stmt.executeQuery(sqlCount)) {
				if (rs.next() && rs.getInt(1) == 0) {
					insertarDatosIniciales(con);
				}
			}
		} catch (SQLException e) {
			System.err.format("* Error inicializando la BBDD: %s\n", e.getMessage());
		}
	}

	// DATOS INICIALES
	// los eventos y las fechas son los de la ventana de Garazi
	private void insertarDatosIniciales(Connection con) throws SQLException {
		String sqlInsertEvento = "INSERT INTO EVENTO (ID, NOMBRE, AJUSTE_PRECIO) VALUES (?, ?, ?)";
		String sqlInsertFecha = "INSERT INTO FECHA (EVENTO_ID, FECHA, AFORO, AFORO_LIBRE, ESTADO) VALUES (?, ?, ?, ?, ?)";

		//IAG (herramienta: Claude): ajuste de precio de cada evento y aforo de prueba
		int aforo = 20;
		Object[][] eventos = {
			{1, "Fiesta ibicenca", 1.0, new String[] {"03-07-2027", "10-07-2027", "17-07-2027", "24-07-2027", "31-07-2027"}},
			{2, "Fiesta tecno", 1.0, new String[] {"05-12-2026", "12-12-2026", "19-12-2026", "09-01-2027", "16-01-2027"}},
			{3, "Fiesta de máscaras", 1.2, new String[] {"13-02-2027", "20-02-2027", "27-02-2027", "06-03-2027", "13-03-2027"}},
			{4, "Fiesta de roles", 0.8, new String[] {"28-11-2026", "23-01-2027", "30-01-2027", "06-02-2027", "20-03-2027"}},
			{5, "Graduación", 1.2, new String[] {"29-05-2027", "05-06-2027", "12-06-2027", "19-06-2027", "26-06-2027"}},
			{6, "Privado", 1.0, new String[] {"21-11-2026", "27-11-2026", "11-12-2026", "18-12-2026", "15-01-2027"}}
		};

		try (PreparedStatement pstEvento = con.prepareStatement(sqlInsertEvento);
			 PreparedStatement pstFecha = con.prepareStatement(sqlInsertFecha)) {
			for (Object[] ev : eventos) {
				pstEvento.setInt(1, (Integer) ev[0]);
				pstEvento.setString(2, (String) ev[1]);
				pstEvento.setDouble(3, (Double) ev[2]);
				pstEvento.executeUpdate();

				for (String fecha : (String[]) ev[3]) {
					pstFecha.setInt(1, (Integer) ev[0]);
					pstFecha.setString(2, fecha);
					pstFecha.setInt(3, aforo);
					pstFecha.setInt(4, aforo);
					pstFecha.setString(5, "LIBRE");
					pstFecha.executeUpdate();
				}
			}
		}
	}

	// CARGAR FECHAS
	// cada fila de FECHA es un Evento de los de mi ventana (id de la fecha, nombre, fecha, aforo)
	// las MONTADAS ya han pasado y no salen
	public List<Evento> cargarFechas() {
		List<Evento> fechas = new ArrayList<>();
		String sql = "SELECT F.ID, E.NOMBRE, F.FECHA, F.AFORO, E.AJUSTE_PRECIO "
				+ "FROM FECHA F JOIN EVENTO E ON F.EVENTO_ID = E.ID "
				+ "WHERE F.ESTADO <> 'MONTADA'";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
			 Statement stmt = con.createStatement();
			 ResultSet rs = stmt.executeQuery(sql)) {

			while (rs.next()) {
				fechas.add(new Evento(rs.getInt("ID"), rs.getString("NOMBRE"), rs.getString("FECHA"),
						rs.getInt("AFORO"), rs.getDouble("AJUSTE_PRECIO")));
			}
		} catch (SQLException e) {
			System.err.format("* Error cargando las fechas: %s\n", e.getMessage());
		}
		return fechas;
	}

	// PLAZAS LIBRES
	public int aforoLibre(int fechaId) {
		String sql = "SELECT AFORO_LIBRE FROM FECHA WHERE ID = ?";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
			 PreparedStatement pst = con.prepareStatement(sql)) {

			pst.setInt(1, fechaId);
			try (ResultSet rs = pst.executeQuery()) {
				if (rs.next()) {
					return rs.getInt("AFORO_LIBRE");
				}
			}
		} catch (SQLException e) {
			System.err.format("* Error leyendo el aforo: %s\n", e.getMessage());
		}
		return 0;
	}

	// RESTAR AFORO (entradas y reservas)
	// si no quedan plazas no resta nada; si llega a 0 la fecha pasa a AGOTADA
	public boolean restarAforo(int fechaId, int personas) {
		String sqlSelect = "SELECT AFORO_LIBRE FROM FECHA WHERE ID = ?";
		String sqlUpdate = "UPDATE FECHA SET AFORO_LIBRE = ?, ESTADO = ? WHERE ID = ?";

		boolean actualizado = false;
		int libre = 0;

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
			 PreparedStatement select = con.prepareStatement(sqlSelect);
			 PreparedStatement update = con.prepareStatement(sqlUpdate)) {

			select.setInt(1, fechaId);
			try (ResultSet rs = select.executeQuery()) {
				if (rs.next()) {
					libre = rs.getInt("AFORO_LIBRE");
				} else {
					System.err.printf("[DB] No existe la fecha %d.%n", fechaId);
					return false;
				}
			}

			if (libre < personas) {
				System.err.printf("[DB] No quedan plazas en la fecha %d (libres: %d, pedidas: %d).%n",
						fechaId, libre, personas);
				return false;
			}

			int nuevoLibre = libre - personas;
			String estado = "LIBRE";
			if (nuevoLibre == 0) {
				estado = "AGOTADA";
			}

			update.setInt(1, nuevoLibre);
			update.setString(2, estado);
			update.setInt(3, fechaId);

			if (update.executeUpdate() == 1) {
				System.out.printf("[DB] Fecha %d: quedan %d plazas (%s).%n", fechaId, nuevoLibre, estado);
				actualizado = true;
			}
		} catch (SQLException e) {
			System.err.printf("[DB] Error al restar aforo de la fecha %d: %s.%n", fechaId, e.getMessage());
		}

		return actualizado;
	}

	// SUMAR AFORO (devolver una entrada o anular una reserva)
	// si estaba AGOTADA vuelve a LIBRE
	public boolean sumarAforo(int fechaId, int personas) {
		String sqlUpdate = "UPDATE FECHA SET AFORO_LIBRE = AFORO_LIBRE + ?, ESTADO = 'LIBRE' WHERE ID = ? AND ESTADO <> 'MONTADA'";
		boolean actualizado = false;

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
			 PreparedStatement pst = con.prepareStatement(sqlUpdate)) {

			pst.setInt(1, personas);
			pst.setInt(2, fechaId);

			if (pst.executeUpdate() == 1) {
				System.out.printf("[DB] Fecha %d: devueltas %d plazas.%n", fechaId, personas);
				actualizado = true;
			}
		} catch (SQLException e) {
			System.err.printf("[DB] Error al sumar aforo de la fecha %d: %s.%n", fechaId, e.getMessage());
		}

		return actualizado;
	}

	// INSERTAR ENTRADA
	public boolean insertarEntrada(Entrada entrada) {
		String sql = "INSERT INTO ENTRADA (ID, FECHA_ID, TIPO, CANAL, NOMBRE, DNI, PRECIO) VALUES (?, ?, ?, ?, ?, ?, ?)";
		boolean insertado = false;

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
			 PreparedStatement pst = con.prepareStatement(sql)) {

			pst.setInt(1, entrada.getNumero());
			pst.setInt(2, entrada.getEvento().getId());
			pst.setString(3, entrada.getTipo().toString());
			pst.setString(4, entrada.getCanal().toString());
			pst.setString(5, entrada.getNombre());
			pst.setString(6, entrada.getDni());
			pst.setDouble(7, entrada.getPrecio());

			if (pst.executeUpdate() == 1) {
				System.out.printf("[DB] Entrada %d guardada.%n", entrada.getNumero());
				insertado = true;
			}
		} catch (SQLException e) {
			System.err.printf("[DB] Error guardando la entrada %d: %s.%n", entrada.getNumero(), e.getMessage());
		}

		return insertado;
	}

	// BORRAR ENTRADA
	public void borrarEntrada(int numero) {
		String sql = "DELETE FROM ENTRADA WHERE ID = ?";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
			 PreparedStatement pst = con.prepareStatement(sql)) {

			pst.setInt(1, numero);
			pst.executeUpdate();
		} catch (SQLException e) {
			System.err.format("* Error borrando la entrada: %s\n", e.getMessage());
		}
	}

	// CARGAR ENTRADAS
	// necesita las fechas ya cargadas para enlazar cada entrada con su Evento
	public List<Entrada> cargarEntradas(List<Evento> fechas) {
		List<Entrada> entradas = new ArrayList<>();
		String sql = "SELECT ID, FECHA_ID, TIPO, CANAL, NOMBRE, DNI, PRECIO FROM ENTRADA";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
			 Statement stmt = con.createStatement();
			 ResultSet rs = stmt.executeQuery(sql)) {

			while (rs.next()) {
				for (Evento ev : fechas) {
					if (ev.getId() == rs.getInt("FECHA_ID")) {
						entradas.add(new Entrada(rs.getInt("ID"), ev, TipoEntrada.valueOf(rs.getString("TIPO")),
								Canal.valueOf(rs.getString("CANAL")), rs.getString("NOMBRE"), rs.getString("DNI"),
								rs.getDouble("PRECIO")));
					}
				}
			}
		} catch (SQLException e) {
			System.err.format("* Error cargando las entradas: %s\n", e.getMessage());
		}
		return entradas;
	}
	  // INSERTAR RESERVA (ventana de eventos)
    public boolean insertarReserva(ReservaEvento reserva) {
            String sql = "INSERT INTO RESERVA (FECHA_ID, CLIENTE, DNI, PERSONAS) VALUES (?, ?, ?, ?)";
            boolean insertado = false;

            try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
                     PreparedStatement pst = con.prepareStatement(sql)) {

                    pst.setInt(1, reserva.getEvento().getId());
                    pst.setString(2, reserva.getCliente());
                    pst.setString(3, reserva.getDni());
                    pst.setInt(4, reserva.getPersonas());

                    if (pst.executeUpdate() == 1) {
                            System.out.printf("[DB] Reserva de %s guardada en la fecha %d.%n", reserva.getCliente(),
                                            reserva.getEvento().getId());
                            insertado = true;
                    }
            } catch (SQLException e) {
                    System.err.printf("[DB] Error guardando la reserva: %s.%n", e.getMessage());
            }

            return insertado;
    }

    // BORRAR RESERVA
    // en la ventana de eventos cada fecha tiene como mucho una reserva, así que se borra por la fecha
    public void borrarReserva(int fechaId) {
            String sql = "DELETE FROM RESERVA WHERE FECHA_ID = ?";

            try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
                     PreparedStatement pst = con.prepareStatement(sql)) {

                    pst.setInt(1, fechaId);
                    pst.executeUpdate();
            } catch (SQLException e) {
                    System.err.format("* Error borrando la reserva: %s\n", e.getMessage());
            }
    }

    // CARGAR RESERVAS
    // igual que cargarEntradas: necesita las fechas ya cargadas (las de fechas MONTADAS no salen)
    public List<ReservaEvento> cargarReservas(List<Evento> fechas) {
            List<ReservaEvento> reservas = new ArrayList<>();
            String sql = "SELECT FECHA_ID, CLIENTE, DNI, PERSONAS FROM RESERVA";

            try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
                     Statement stmt = con.createStatement();
                     ResultSet rs = stmt.executeQuery(sql)) {

                    while (rs.next()) {
                            for (Evento ev : fechas) {
                                    if (ev.getId() == rs.getInt("FECHA_ID")) {
                                            reservas.add(new ReservaEvento(ev, rs.getString("CLIENTE"), rs.getString("DNI"),
                                                            rs.getInt("PERSONAS")));
                                    }
                            }
                    }
            } catch (SQLException e) {
                    System.err.format("* Error cargando las reservas: %s\n", e.getMessage());
            }
            return reservas;
    }

    // MARCAR MONTADA
    // cuando el hilo de montaje termina la fecha no se borra, solo deja de salir
    public void marcarMontada(int fechaId) {
            String sql = "UPDATE FECHA SET ESTADO = 'MONTADA' WHERE ID = ?";

            try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
                     PreparedStatement pst = con.prepareStatement(sql)) {

                    pst.setInt(1, fechaId);
                    pst.executeUpdate();
            } catch (SQLException e) {
                    System.err.format("* Error marcando la fecha como montada: %s\n", e.getMessage());
            }
    }

}
