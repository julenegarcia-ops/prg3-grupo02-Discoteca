package gui;

import java.awt.BorderLayout;

import java.awt.CardLayout;
import java.awt.Image;
import javax.swing.ImageIcon;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JProgressBar;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import domain.Evento;
import domain.ReservaEvento;
import jdbc.GestorBDEntradas;


public class JFrameEventos extends JFrame {

        private static final long serialVersionUID = 1L;

        private static final Color MORADO = new Color(124, 58, 237); // el mismo de los demas
        private static final Color COLOR_LIBRE = new Color(34, 160, 80);    // verde de inventario
        private static final Color COLOR_RESERVADO = new Color(220, 60, 60); // rojo de inventario
        private static final Color COLOR_AGOTADO = new Color(110, 110, 110); // gris: no quedan plazas

        private static final String[] TIPOS_EVENTO = { "Fiesta ibicenca", "Fiesta tecno", "Fiesta de máscaras",
                        "Fiesta de roles", "Graduación", "Privado" };


    private List<Evento> fechas = new ArrayList<>();  // todas las fechas de la BD (cada una es un Evento)
    private Evento[] fechasActuales = new Evento[5];  // las fechas del evento seleccionado

    private HashMap<Integer, ReservaEvento> reservasPorFecha = new HashMap<>();

    private GestorBDEntradas bd; // base de datos compartida
        private String eventoSeleccionado = null;
        private JLabel lblTitulo;
        private JLabel lblEventoActual;
        private JLabel[] lblFechas = new JLabel[5];
        private JPanel panelCartas;
    private CardLayout cardsFechas;

 // para volver a la ventana principal
    private JButton btnVolver;
    private JFramePrincipal ventanaAnterior;
    private ReservaEvento reservaParaMontar = null;
    private HiloMontaje hiloMontaje;
    private JProgressBar barraMontaje;
    private JLabel lblEstadoMontaje;
    private JButton btnMontar;
    private JButton btnParar;




        //JFRAME
     public JFrameEventos(JFramePrincipal ventanaAnterior) {
         this.ventanaAnterior = ventanaAnterior;

                setTitle("Gestión de eventos");
                setSize(900, 650);
                setLocationRelativeTo(null);
                setDefaultCloseOperation(DISPOSE_ON_CLOSE);
                bd = new GestorBDEntradas();
        bd.inicializarBD();
                cargarDatos();

                JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
                panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

                lblTitulo = new JLabel("Eventos");
                lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
                JLabel lblSubtitulo = new JLabel("Elige un evento y haz click en una fecha para reservarla  ");
                lblSubtitulo.setFont(lblSubtitulo.getFont().deriveFont(Font.ITALIC, 10));
                lblSubtitulo.setForeground(Color.GRAY);

                JPanel tituloysub = new JPanel();
                tituloysub.setLayout(new BoxLayout(tituloysub, BoxLayout.Y_AXIS));
                tituloysub.add(lblTitulo);
                tituloysub.add(lblSubtitulo);

                btnVolver = new JButton("Volver");
                btnVolver.setBackground(Color.WHITE);
                btnVolver.setForeground(Color.BLACK);
                btnVolver.addActionListener(e -> volverAPantallaPrincipal());

                JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
                panelSuperior.add(btnVolver);
                panelSuperior.add(tituloysub);
                panelSuperior.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 3, 0, MORADO),
                        BorderFactory.createEmptyBorder(0, 0, 10, 0)));
                panelPrincipal.add(panelSuperior, BorderLayout.NORTH);

                panelPrincipal.add(crearPanelEventos(), BorderLayout.WEST);


                panelPrincipal.add(crearPanelFechas(), BorderLayout.CENTER);
                panelPrincipal.add(crearPanelMontaje(), BorderLayout.SOUTH);

                // si ya había reservas guardadas en la BD, la primera queda pendiente de montar
                prepararSiguienteMontaje();

                //esto es por si cierran la ventana con el montaje del evento (mi hilo) en marcha, asi se para
                 addWindowListener(new WindowAdapter() {
             @Override
             public void windowClosing(WindowEvent e) {
                     if (hiloMontaje != null) {
                             hiloMontaje.interrupt();
                     }
             }

             // al volver a esta ventana (por ejemplo después de vender entradas en la de Iñigo) repinto las plazas
             @Override
             public void windowActivated(WindowEvent e) {
                     if (eventoSeleccionado != null) {
                             mostrarFechas();
                     }
             }
     });




                add(panelPrincipal);
        }


     private void cargarDatos() {
         // las fechas salen de la BD (las MONTADAS no vienen)
         fechas = bd.cargarFechas();

         // las reservas guardadas en la BD
         reservasPorFecha.clear();
         for (ReservaEvento r : bd.cargarReservas(fechas)) {
             reservasPorFecha.put(r.getEvento().getId(), r);
         }
     }


//BOTONES DE EVENTOS
        private JPanel crearPanelEventos() {
                JPanel panelEventos = new JPanel(new GridLayout(TIPOS_EVENTO.length, 1, 5, 5));
                panelEventos.setBorder(BorderFactory.createTitledBorder("Tipos de evento"));
                panelEventos.setPreferredSize(new Dimension(200, 0));

                for (String tipo : TIPOS_EVENTO) {
                        JButton btnEvento = new JButton(tipo);
                        estiloBoton(btnEvento);
                        btnEvento.addActionListener(e -> {
                                eventoSeleccionado = tipo;
                                mostrarFechas();
                        });
                        panelEventos.add(btnEvento);
                }
                return panelEventos;
        }

        //FECHAS
        private JPanel crearPanelFechas() {
                JPanel panelCentro = new JPanel(new BorderLayout(5, 5));

                lblEventoActual = new JLabel("Ningún evento seleccionado", SwingConstants.CENTER);
                lblEventoActual.setFont(new Font("Arial", Font.BOLD, 18));
                panelCentro.add(lblEventoActual, BorderLayout.NORTH);

                JPanel panelFechas = new JPanel(new GridLayout(5, 1, 5, 5));
                panelFechas.setBorder(BorderFactory.createTitledBorder("Fechas disponibles"));

                for (int i = 0; i < lblFechas.length; i++) {
                        JLabel lblFecha = new JLabel("", SwingConstants.CENTER);
                        lblFecha.setOpaque(true);
                        lblFecha.setFont(new Font("Arial", Font.BOLD, 20));
                        lblFecha.setForeground(Color.WHITE);
                        lblFecha.setVisible(false);

                        final int posicion = i;

                        lblFecha.addMouseListener(new MouseAdapter() {


                                @Override
                                public void mouseEntered(MouseEvent e) {
                    if (eventoSeleccionado == null || fechasActuales[posicion] == null) {
                            return;
                    }
                    if (estaReservada(posicion)) {
                            lblFecha.setText("Anular reserva");
                            lblFecha.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    } else if (estaAgotada(posicion)) {
                            lblFecha.setText("AGOTADA - no se puede reservar");
                    } else {
                            lblFecha.setText("Reservar");
                            lblFecha.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    }
            }


                                @Override
                                public void mouseExited(MouseEvent e) {
                                        actualizarFecha(posicion);
                                        lblFecha.setCursor(Cursor.getDefaultCursor());
                                }


                                @Override
                                public void mouseClicked(MouseEvent e) {
                    if (eventoSeleccionado == null || fechasActuales[posicion] == null) {
                            return;
                    }
                    if (estaReservada(posicion)) {
                            anularReserva(posicion);
                    } else if (estaAgotada(posicion)) {
                            JOptionPane.showMessageDialog(JFrameEventos.this,
                                            "Esta fecha está agotada, no se puede reservar", "Agotada",
                                            JOptionPane.WARNING_MESSAGE);
                    } else {
                            reservarFecha(posicion);
                    }
            }


                        });

                        lblFechas[i] = lblFecha;
                        panelFechas.add(lblFecha);
                }

                 // imagen que sale antes de elegir evento (IA)
        ImageIcon iconoLogo = new ImageIcon("src/Resources/Images/Gemini_Generated_Image_p6xhrep6xhrep6xh.jpeg");
        Image logoEscalado = iconoLogo.getImage().getScaledInstance(620, 346, Image.SCALE_SMOOTH);
        JLabel lblImagen = new JLabel(new ImageIcon(logoEscalado), SwingConstants.CENTER);

        cardsFechas = new CardLayout();
        panelCartas = new JPanel(cardsFechas);
        panelCartas.add(lblImagen, "IMAGEN");
        panelCartas.add(panelFechas, "FECHAS");
        cardsFechas.show(panelCartas, "IMAGEN"); // al abrir sale la imagen

        panelCentro.add(panelCartas, BorderLayout.CENTER);
                return panelCentro;
        }

        private JPanel crearPanelMontaje() {
                JPanel panelMontaje = new JPanel(new BorderLayout (5,5));
                panelMontaje.setBorder(BorderFactory.createTitledBorder("Montaje del evento"));
                lblEstadoMontaje = new JLabel ("Reserva una fecha para montar el evento",SwingConstants.CENTER);
        barraMontaje = new JProgressBar(0, 100);
        barraMontaje.setStringPainted(true);

        btnMontar = new JButton("Montar evento");
        btnParar = new JButton("Detener montaje");
        btnMontar.setEnabled(false);
        btnParar.setEnabled(false);
        estiloBoton(btnMontar);
        estiloBoton(btnParar);
        barraMontaje.setForeground(MORADO);

        btnMontar.addActionListener(e -> {
            barraMontaje.setValue(0);
            btnMontar.setEnabled(false);
            btnParar.setEnabled(true);
            hiloMontaje = new HiloMontaje(reservaParaMontar);
            hiloMontaje.start();
    });

    btnParar.addActionListener(e -> {
            if (hiloMontaje != null) {
                    hiloMontaje.interrupt();
            }
            btnParar.setEnabled(false);
    });

    JPanel panelBotones = new JPanel();
    panelBotones.add(btnMontar);
    panelBotones.add(btnParar);

    panelMontaje.add(lblEstadoMontaje, BorderLayout.NORTH);
    panelMontaje.add(barraMontaje, BorderLayout.CENTER);
    panelMontaje.add(panelBotones, BorderLayout.SOUTH);
    return panelMontaje;
}

          private void mostrarFechas() {
                cardsFechas.show(panelCartas, "FECHAS"); // quita la imagen y enseña las fechas
                        lblEventoActual.setText("Evento: " + eventoSeleccionado);

                        // busco en la lista de la BD las fechas de este evento
                        int n = 0;
                        for (Evento f : fechas) {
                                if (f.getNombre().equals(eventoSeleccionado) && n < fechasActuales.length) {
                                        fechasActuales[n] = f;
                                        n++;
                                }
                        }

                        for (int i = 0; i < lblFechas.length; i++) {
                                if (i < n) {
                                        lblFechas[i].setVisible(true);
                                        actualizarFecha(i);
                                } else {
                                        // esa fecha ya se monto y no sale
                                        fechasActuales[i] = null;
                                        lblFechas[i].setVisible(false);
                                }
                        }
                }


        private void actualizarFecha(int posicion) {
                Evento f = fechasActuales[posicion];
                if (eventoSeleccionado == null || f == null) {
                        return;
                }
                int libres = bd.aforoLibre(f.getId()); // lo leo de la BD porque Iñigo también vende en esta fecha

                if (estaReservada(posicion)) {
                        ReservaEvento r = reservasPorFecha.get(f.getId());
                        lblFechas[posicion].setText(f.getFecha() + " - RESERVADO (" + r.getCliente() + ") - " + libres + " libres");
                        lblFechas[posicion].setBackground(COLOR_RESERVADO);
                } else if (libres == 0) {
                        lblFechas[posicion].setText(f.getFecha() + " - AGOTADA");
                        lblFechas[posicion].setBackground(COLOR_AGOTADO);
                } else {
                        lblFechas[posicion].setText(f.getFecha() + " - " + libres + " plazas libres");
                        lblFechas[posicion].setBackground(COLOR_LIBRE);
                }
        }

        private boolean estaReservada(int posicion) {
                Evento f = fechasActuales[posicion];
                return f != null && reservasPorFecha.get(f.getId()) != null;
        }

        private boolean estaAgotada(int posicion) {
                Evento f = fechasActuales[posicion];
                return f != null && bd.aforoLibre(f.getId()) == 0;
        }

          private void reservarFecha(int posicion) {
                Evento f = fechasActuales[posicion];

                JDialogReservaEvento dialogo = new JDialogReservaEvento(this, f);
                dialogo.setVisible(true); // modal: el código se para aquí hasta que se cierre

                ReservaEvento nueva = dialogo.getReserva();
                if (nueva != null) {
                        // primero quito las plazas en la BD: si no hay suficientes no se reserva
                        if (!bd.restarAforo(f.getId(), nueva.getPersonas())) {
                                JOptionPane.showMessageDialog(this,
                                                "No quedan plazas suficientes (libres: " + bd.aforoLibre(f.getId()) + ")",
                                                "Sin plazas", JOptionPane.WARNING_MESSAGE);
                        } else if (!bd.insertarReserva(nueva)) {
                                bd.sumarAforo(f.getId(), nueva.getPersonas()); // devuelvo las plazas que he quitado
                                JOptionPane.showMessageDialog(this, "No se ha podido guardar la reserva", "Error",
                                                JOptionPane.ERROR_MESSAGE);
                        } else {
                                reservasPorFecha.put(f.getId(), nueva);
                                reservaParaMontar = nueva;
                                lblEstadoMontaje.setText("Pendiente de montar: " + nueva);
                                btnMontar.setEnabled(hiloMontaje == null || !hiloMontaje.isAlive());
                        }
                }
                actualizarFecha(posicion);
        }
            // anular reserva: la borro de la BD y devuelvo las plazas
            private void anularReserva(int posicion) {
                Evento f = fechasActuales[posicion];
                ReservaEvento r = reservasPorFecha.get(f.getId());
                if (hiloMontaje != null && hiloMontaje.isAlive() && hiloMontaje.getReserva().getEvento().getId() == f.getId()) {
                    JOptionPane.showMessageDialog(this, "No se puede anular: se está montando ese evento", "Aviso",
                                    JOptionPane.WARNING_MESSAGE);
                    return;
            }
                int respuesta = JOptionPane.showConfirmDialog(this,
                                "¿Anular la reserva de " + r.getCliente() + " (DNI " + r.getDni() + ") para el "
                                                + r.getEvento().getFecha() + "?",
                                "Anular reserva", JOptionPane.YES_NO_OPTION);

                if (respuesta == JOptionPane.YES_OPTION) {
                    bd.borrarReserva(f.getId());
                    bd.sumarAforo(f.getId(), r.getPersonas());
                    reservasPorFecha.remove(f.getId());

                    if (reservaParaMontar != null && reservaParaMontar.getEvento().getId() == f.getId()) {
                            reservaParaMontar = null;
                            btnMontar.setEnabled(false);
                            lblEstadoMontaje.setText("Reserva anulada");
                    }
            }

                actualizarFecha(posicion);
        }

    // busca la siguiente fecha reservada (por orden de la BD) y la deja lista para montar
    private void prepararSiguienteMontaje() {
        reservaParaMontar = null;
        for (Evento f : fechas) {
            if (reservaParaMontar == null && reservasPorFecha.get(f.getId()) != null) {
                reservaParaMontar = reservasPorFecha.get(f.getId());
            }
        }

        barraMontaje.setValue(0);
        if (reservaParaMontar != null) {
            lblEstadoMontaje.setText("Pendiente de montar: " + reservaParaMontar);
            btnMontar.setEnabled(hiloMontaje == null || !hiloMontaje.isAlive());
        } else {
            lblEstadoMontaje.setText("Reserva una fecha para montar el evento");
            btnMontar.setEnabled(false);
        }
    }

    // boton volver, igual que el de julene en inventario
    private void volverAPantallaPrincipal() {
        // si el montaje está en marcha lo paro antes de salir
        if (hiloMontaje != null) {
            hiloMontaje.interrupt();
        }
        this.dispose();
        if (ventanaAnterior != null) {
            ventanaAnterior.toFront();
        }
    }
    private void estiloBoton(JButton boton) {
        boton.setBackground(MORADO);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Arial", Font.BOLD, 12));
        boton.setFocusPainted(false);
    }

        private class HiloMontaje extends Thread{
        //IA pasos del monjaje, productos de la clase de JFrameInventario asi cuadra con julene

                  private final String[] PASOS = { "Montando luces y escenario", "Probando el sonido del DJ",
                  "Preparando la barra (Hielo, Agua mineral, Coca-Cola, Heineken)", "Colocando seguridad en la puerta",
                  "Limpiando la pista", "Abriendo puertas" };

                  private ReservaEvento reserva;
                  public HiloMontaje(ReservaEvento reserva) {
                          this.reserva = reserva;
          }
                  public ReservaEvento getReserva() {
              return reserva;
      }

      @Override
      public void run() {
          for (int i = 0; i < PASOS.length && !isInterrupted(); i++) {
                  String paso = PASOS[i];
                  SwingUtilities.invokeLater(() -> lblEstadoMontaje.setText(reserva + ": " + paso + "..."));

                  try {
                          Thread.sleep(1500);
                  } catch (InterruptedException e) {
                          interrupt(); // el catch borra la marca, la vuelvo a poner
                          break;
                  }

                  int progreso = (i + 1) * 100 / PASOS.length;
                  SwingUtilities.invokeLater(() -> barraMontaje.setValue(progreso));
          }

          boolean terminado = !isInterrupted();
          // el hilo no toca la ventana directamente: se lo pide al EDT
          SwingUtilities.invokeLater(() -> {
                  if (terminado) {
                          // la fecha ya está montada: en la BD pasa a MONTADA (no se borra) y deja de salir
                          bd.marcarMontada(reserva.getEvento().getId());
                          cargarDatos();
                          if (eventoSeleccionado != null) {
                                  mostrarFechas();
                          }

                          // paso a la siguiente fecha reservada (la barra vuelve a 0)
                          hiloMontaje = null;
                          prepararSiguienteMontaje();
                          String listo = "¡" + reserva.getEvento().getNombre() + " del "
                                          + reserva.getEvento().getFecha() + " listo!";
                          if (reservaParaMontar != null) {
                                  lblEstadoMontaje.setText(listo + " Siguiente: " + reservaParaMontar);
                          } else {
                                  lblEstadoMontaje.setText(listo);
                          }
                  } else {
                          lblEstadoMontaje.setText("Montaje detenido");
                          btnMontar.setEnabled(reservaParaMontar != null);
                  }
                  btnParar.setEnabled(false);
          });
  }
}


        }