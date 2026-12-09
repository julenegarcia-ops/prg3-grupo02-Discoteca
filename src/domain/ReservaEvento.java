package domain;

public class ReservaEvento {


    private Evento evento; 
    private String cliente;
    private String dni;
    private int personas; 

    public ReservaEvento(Evento evento, String cliente, String dni, int personas) {
            super();
            this.evento = evento;
            this.cliente = cliente;
            this.dni = dni;
            this.personas = personas;
    }

    public Evento getEvento() {
            return evento;
    }

    public String getCliente() {
            return cliente;
    }

    public String getDni() {
            return dni;
    }

    public int getPersonas() {
            return personas;
    }

    @Override
    public String toString() {
            return evento.getNombre() + " " + evento.getFecha() + " - " + cliente + " (" + personas + " pers.)";
    }


	
	
}
