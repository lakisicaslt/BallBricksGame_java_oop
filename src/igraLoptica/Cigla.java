package igraLoptica;

import java.awt.Color;
import java.awt.Graphics;

public class Cigla extends AktFigura {

    private int sirina, visina;
    private boolean pogodjen = false;

    public Cigla(Scena scena, double x, double y, int cekaj, int sirina, int visina) {
        super(scena, x, y, Color.red, cekaj);
        this.sirina = sirina;
        this.visina = visina;
    }

    public int getSirina() {
        return sirina;
    }

    public int getVisina() {
        return visina;
    }

    public synchronized void pogodi() {
        this.boja = Color.gray;
        this.pogodjen = true;
        if (pogodjen) {
            y += 5; 
            if (y + visina / 2 > scena.getHeight()) {
                unisti();  
            }
        }
        scena.repaint();
    }

    public boolean pogodjen() {
        return this.pogodjen;
    }

    @Override
    public synchronized void azuriraj() throws InterruptedException {
        super.azuriraj();
        
    }

    @Override
    public void paint(Graphics g) {
        g.setColor(boja);
        g.fillRect((int)x, (int)y, sirina, visina);
    }

    @Override
    public char dohvOznaku() {
        return 'C';
    }
}
