package servidorCliente;

import java.io.*;
import java.net.Socket;

import componentes.*;

public class JugadorConexion 
{
	private Jugador jugador;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Socket socket;
    
    public JugadorConexion(Socket socket) throws IOException
    {
        this.socket = socket;
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.out.flush();
        this.in = new ObjectInputStream(socket.getInputStream());
    }

    public JugadorConexion(Socket sPrimero, ObjectOutputStream outPrimero, ObjectInputStream inPrimero) {
		this.socket = sPrimero;
		this.out = outPrimero;
		this.in = inPrimero;
	}

	public void setJugador(Jugador jugador)
    {
    	this.jugador = jugador;
    }
    
    public Jugador getJugador()
    {
        return jugador;
    }

    public ObjectOutputStream getOutputStream() 
    {
        return out;
    }

    public ObjectInputStream getInputStream() 
    {
        return in;
    }
    
    public void enviarMensaje(String mensaje) 
    {
        try 
        {
            out.writeObject(mensaje);
            out.flush();
        }
        catch (IOException e)
        {
        	e.printStackTrace();
            System.out.println("Error enviando a " + jugador.getNombre() + ": " + e.getMessage());
        }
    }

    public void cerrar() 
    {
        try 
        { 
        	socket.close(); 
        } 
        catch (IOException e) 
        {
        	e.printStackTrace();
        }
    }

}