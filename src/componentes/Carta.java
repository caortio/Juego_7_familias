package componentes;

public class Carta 
{
	private final String familia;    //arabe, bantu, china, esquinal, india, mejicana, tiroles
	private final String parentesco; // Padre, Madre, Hijo, Hija, Abuelo, Abuela
	
	public Carta(String familia, String parentesco)
	{
		this.familia = familia.trim().toLowerCase();
		this.parentesco = parentesco.trim().toLowerCase();
	}
	
	public String getFamilia()
	{
		return this.familia;
	}
	
	public String getParentesco()
	{
		return this.parentesco;
	}

	@Override
	public String toString() 
	{
        return familia + " - " + parentesco;
    }
}