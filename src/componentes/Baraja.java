package componentes;

import java.util.*;

public class Baraja 
{
	
	private List<Carta> cartas;

    private static final String[] FAMILIAS = {"Arabe", "Bantu", "China", "Esquimal", "India", "Mejicana", "Tiroles"};
    
	private static final List<String> PARENTESCOS = Arrays.asList( "Padre", "Madre", "Hijo", "Hija", "Abuelo", "Abuela" );


    public Baraja() //crear la baraja completa
    {  
        cartas = new ArrayList<>();
        for (String fam : FAMILIAS) 
        {
            for (String par : PARENTESCOS) 
            {
                cartas.add(new Carta(fam, par));
            }
        }
    }

    public List<List<Carta>> repartir(int numJugadores)
    {
    	Collections.shuffle(cartas); //barajar
        List<List<Carta>> manos = new ArrayList<>();
        for (int i = 0; i < numJugadores; i++)
        {
            manos.add(new ArrayList<>());
        }

        int index = 0;
        for (Carta c : cartas) 
        {
            manos.get(index % numJugadores).add(c); 
            index++;
        }
        return manos;
    }
}