package componentes;

import java.util.*;

public class Partida 
{
	private List<Jugador> jugadores;
    private int turno;
    private Baraja baraja;
    private List<Carta> descartadas;  //las del centro cuando completas familia
    private Map<Jugador, Integer> puntos; //puntos de cada jugador
    
    public Partida(List<Jugador> jugadores) 
    {
        this.jugadores = jugadores;
        this.turno = 0;
        this.baraja = new Baraja();
        this.descartadas = new ArrayList<>();
        this.puntos = new HashMap<>();
        for (Jugador j: jugadores)
        {
        	this.puntos.put(j, 0); //inicializar los puntos de cada jugador
        }
    }
    
    public synchronized List<Jugador> getJugadores() 
    {
        return Collections.unmodifiableList(jugadores);
    }
    
    public synchronized int getTurno() 
    {
    	return this.turno;
    }
    
    public void setTurno(int turno) 
    {
        this.turno = turno;
    }
    
    public int añadirJugador(Jugador j)
    {
        jugadores.add(j);
        puntos.put(j, 0);
        return jugadores.size() - 1; 
    }
    
    public void iniciar() 
    {
        List<List<Carta>> manos = baraja.repartir(jugadores.size());
        
        for (int i = 0; i < jugadores.size(); i++) 
        {
            jugadores.get(i).recibirCartas(manos.get(i)); //añadir cartas a mano de cada jugador
        }
        turno = 0;
    }

    public Jugador getJugadorEnTurno() //jugador que tiene el turno en cada instante
    { 
        return jugadores.get(turno);
    }

    public synchronized void avanzarTurno()
    {
    	int intentos = 0;
        do 
        {
            turno = (turno + 1) % jugadores.size();
            intentos++;
            if (intentos >= jugadores.size()) return;
        } while (jugadores.get(turno).estaDescartado() || jugadores.get(turno).cartasMano() == 0);
        
        notifyAll();
    }
    
    public synchronized boolean pedirCarta(int jugadorObjetivo, String familia, String parentesco)
    {
    	if (jugadorObjetivo < 0 || jugadorObjetivo >= jugadores.size()) {
            return false;
        }
    	Jugador actual = jugadores.get(turno);
        Jugador objetivo = jugadores.get(jugadorObjetivo);
        
        if (turno == jugadorObjetivo) 
        {
            return false; 
        }

        if (objetivo.tieneCarta(familia, parentesco))
        {
        	Carta carta = objetivo.entregarCarta(familia, parentesco);
            actual.recibirCarta(carta);

            return true;
        }
        return false;
    }

    
    public synchronized boolean juegoTerminado() // Termina cuando todos los jugadores se han descartado
    {
        for (Jugador j : jugadores)
        {
            if (!j.getMano().isEmpty()) return false;
        }
        return true;
    }   
    
    public void addDescartadas(List<Carta> descartadas)
    {
    	this.descartadas.addAll(descartadas);
    }
    
    public void sumarPunto(Jugador j)
    {
    	this.puntos.put(j, puntos.get(j)+1);
    }
    
    public int getPuntos(Jugador j) 
    {
    	return this.puntos.get(j);
    }
    
    public synchronized void setJugadores(List<Jugador> jugadores) 
    {
        this.jugadores = jugadores;
        this.puntos.clear();
        for (Jugador j : jugadores) 
        {
            this.puntos.put(j, 0);
        }
    }
    
    public synchronized int getPuesto(Jugador j) 
    {
        List<Jugador> ordenados = new ArrayList<>(jugadores);
        ordenados.sort((a, b) -> puntos.get(b).compareTo(puntos.get(a)));
        return ordenados.indexOf(j) + 1;  
    }
}