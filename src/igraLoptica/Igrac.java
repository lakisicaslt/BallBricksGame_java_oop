package igraLoptica;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class Igrac extends Figura {
    private int sirina, visina;

    public Igrac(Scena scena, int sirina, int visina) {
        super(scena, scena.getWidth() / 2 - sirina / 2, scena.getHeight() - visina - 30, Color.BLUE);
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
        int velicinaLoptice = 14;
        int lopticaX = (int) (x + sirina / 2 - velicinaLoptice / 2);
        int lopticaY = (int) (y - velicinaLoptice - 2);
        Loptica novaLoptica = new Loptica(scena, lopticaX, lopticaY, 10, velicinaLoptice);
        novaLoptica.pokreni();
        scena.pokreni();
    }

    @Override
    public void paint(Graphics g) {
        if (!(g instanceof Graphics2D)) return;
        Graphics2D g2 = (Graphics2D) g;

        // Gradijent palica
        GradientPaint gp = new GradientPaint(
            (float) x, (float) y, new Color(80, 150, 255),
            (float) x, (float) (y + visina), new Color(25, 55, 190));
        g2.setPaint(gp);
        g2.fillRoundRect((int) x, (int) y, sirina, visina, 10, 10);

        // Gornji sjaj
        g2.setColor(new Color(170, 215, 255));
        g2.drawLine((int) x + 5, (int) y + 1, (int) x + sirina - 5, (int) y + 1);

        // Okvir
        g2.setColor(new Color(35, 75, 210));
        g2.drawRoundRect((int) x, (int) y, sirina - 1, visina - 1, 10, 10);
    }

    @Override
    public char dohvOznaku() {
        return 'I';
    }
}
