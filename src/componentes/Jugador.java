package componentes;

import java.util.*;

public class Jugador 
{	
	private String nombre;
    private List<Carta> mano;
    private boolean descartado; 
    private int familiasCompletadas = 0;
    
    public Jugador(String nombre) 
    {
        this.nombre = nombre;
        this.mano = new ArrayList<>();
        this.descartado = false;
    }

    public String getNombre() 
    {
        return this.nombre;
    }

    public void setNombre(String nombre)
    {
    	this.nombre = nombre;
    }
    
    public List<Carta> getMano() 
    {
        return this.mano;
    }

    // Añadir carta a la mano
    public void recibirCarta(Carta carta) 
    {
        mano.add(carta);
    }
    
    public boolean estaDescartado() 
    {
        return this.descartado;
    }
    
    public void setDescartado(boolean b) {
    	this.descartado=b;
    }

    // Añadir varias cartas al inicio de la partida (al inicio en el reparto)
    public void recibirCartas(List<Carta> cartas)
    {
        mano.addAll(cartas);
    }
    
    public int getFamiliasCompletadas()
    {
    	return this.familiasCompletadas;
    }
    
    public void setFamiliasCompletadas(int n)
    {
    	this.familiasCompletadas = n;
    }
    
    // Entregar una carta si coinciden familia y parentesco
    public Carta entregarCarta(String familia, String parentesco)
    {
        for (Carta c : mano) 
        {
            if (c.getFamilia().equalsIgnoreCase(familia) && c.getParentesco().equalsIgnoreCase(parentesco)) 
            {
                mano.remove(c);
                return c;
            }
        }
        return null; 
    }

    // Saber si tiene una carta concreta
    public boolean tieneCarta(String familia, String parentesco) 
    {
    	if (familia == null || parentesco == null) return false;
        
        for (Carta c : mano)
        {
            if (c.getFamilia().equalsIgnoreCase(familia) && 
                c.getParentesco().equalsIgnoreCase(parentesco))
            {
                return true;  
            }
        }
        return false;
    }

    // Saber si tiene completa una familia
    public boolean familiaCompleta(String familia) 
    {
        int contador = 0;
        for (Carta c : mano) 
        {
            if (c.getFamilia().equalsIgnoreCase(familia))
            {
                contador++;
            }
        }
        return contador == 6;
    }

    // Obtener todas las cartas de una familia (para descartarlas al centro)
    public List<Carta> tomarFamilia(String familia) 
    {
    	List<Carta> lista = new ArrayList<>();
    	List<Carta> copia_mano = new ArrayList<>(mano);

        // Recorremos la mano y recogemos las cartas de esa familia
        for (Carta c : copia_mano)
        {  
            if (c.getFamilia().equalsIgnoreCase(familia)) 
            {
                lista.add(c); //añadir a la del centro
                mano.remove(c); //elimino de mis cartas
            }
        }
        this.familiasCompletadas++;
        if (mano.isEmpty()) 
        {
            descartado = true;
            System.out.println(nombre + " ya se ha descartado de todas sus cartas!");
        }
        
        return lista;
    }
    
    public int cartasMano() //devuelve el número de cartas de la mano
    {
    	return this.mano.size();
    }
    
    public String mostrarCartas()
    {
    	String res = "";
    	for (Carta c: mano)
    	{
    		res = res + c.getFamilia() + "-" + c.getParentesco() + ";";
    	}
    	return res;
    }
    
    @Override
    public String toString() 
    {
        return nombre;
    }
    
    public void limpiarMano() 
    {
        this.mano.clear();  
    }
    
}