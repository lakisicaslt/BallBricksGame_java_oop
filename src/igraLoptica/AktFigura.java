package igraLoptica;

import java.awt.Color;
import java.awt.Graphics;

public abstract class AktFigura extends Figura implements Runnable {
	
	protected boolean radi = false;
	protected int cekaj;
	protected Thread nit = new Thread();

	public AktFigura(Scena scena, double x, double y, Color boja, int cekaj) {
		super(scena, x, y, boja);
		this.cekaj =  cekaj;
		//nit.start();
	}

	@Override
	public void run() {
		try {
            while (!Thread.interrupted()) {
                synchronized (this) {
                    while (!radi) wait();
                }
                azuriraj();
            }
        } catch (InterruptedException e) {
        }

	}
	
	public synchronized void azuriraj() throws InterruptedException {
		
		Thread.sleep(cekaj);
		this.scena.repaint();
		
		
	}

	@Override
	public abstract void paint(Graphics g);

	
	public synchronized void pokreni() {
		radi = true;
		notify();
	}
	
	public synchronized void zavrsi() {
		nit.interrupt();
	}

	@Override
	public abstract char dohvOznaku();
}
