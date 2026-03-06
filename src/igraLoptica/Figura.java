package igraLoptica;

import java.awt.Color;
import java.awt.Graphics;

public abstract class Figura {
	
	protected Scena scena;
	protected double x;
	protected double y;
	protected Color boja;
	public Figura(Scena scena, double x, double y, Color boja) {
		super();
		this.scena = scena;
		this.x = x;
		this.y = y;
		this.boja = boja;
		scena.dodajFiguru(this);
	}
	
	public synchronized void unisti() {
            scena.ukloniFiguru(this);
            scena.repaint();
       
	}
	
	public abstract void paint(Graphics g);
	public abstract char dohvOznaku();
	
	public synchronized void pomeriX(int i) {
            this.x += i;
            scena.repaint();
      
	}
	
	public synchronized void pomeriY(int i) {
		
            this.y += i;
            scena.repaint();
      
    }

	public double getX() { return x; }
	public double getY() { return y; }

}
