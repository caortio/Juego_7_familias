package interfazGrafica;

public class ClienteInterfaz 
{
	public ClienteInterfaz(int numHumanos)
	{
	    for (int i = 0; i < numHumanos; i++) 
	    {
	        new Thread(() -> new ClienteConInterfaz()).start();
	        try 
	        {
				Thread.sleep(1000);
			} 
	        catch (InterruptedException e)
	        {
				e.printStackTrace();
			}
	    }
	}

}