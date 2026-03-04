package igraLoptica;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Igrac extends Figura {
    private int sirina, visina;

    public Igrac(Scena scena, int sirina, int visina) {
        super(scena, scena.getWidth() / 2 - sirina / 2, scena.getHeight() - visina - 20, Color.BLUE);
        this.sirina = sirina;
        this.visina = visina;
    }

    public int getSirina() {
        return sirina;
    }

    public int getVisina() {
        return visina;
    }

    public void pomeriX(int dx) {
        int novaX = (int) (x + dx);
        if (novaX >= 0 && novaX + sirina <= scena.getWidth()) {
            x = novaX;
            scena.repaint();
        }
    }

    public void ispaliLopticu() {
        int lopticaX = (int) (x + sirina / 2 - visina / 2);
        int lopticaY = (int) (y - visina);
        Loptica novaLoptica = new Loptica(scena, lopticaX, lopticaY, 10, visina);
        scena.dodajFiguru(novaLoptica);
        novaLoptica.pokreni();
        scena.pokreni();
    }

    @Override
    public void paint(Graphics g) {
        g.setColor(boja);
        g.fillRect((int)x, (int)y, sirina, visina);
    }

    @Override
    public char dohvOznaku() {
        return 'I';
    }
    
    
    
}
