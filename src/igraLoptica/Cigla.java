package igraLoptica;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class Cigla extends AktFigura {

    private int sirina, visina;
    private boolean pogodjen = false;
    private int zivoti;
    private int maxZivoti;
    private Color originalBoja;
    private int poeni;
    private double padanjeBrzina = 0;

    public Cigla(Scena scena, double x, double y, int cekaj, int sirina, int visina,
                 Color boja, int zivoti, int poeni) {
        super(scena, x, y, boja, cekaj);
        this.sirina = sirina;
        this.visina = visina;
        this.originalBoja = boja;
        this.zivoti = zivoti;
        this.maxZivoti = zivoti;
        this.poeni = poeni;
    }

    public Cigla(Scena scena, double x, double y, int cekaj, int sirina, int visina) {
        this(scena, x, y, cekaj, sirina, visina, Color.RED, 1, 10);
    }

    public int getSirina() { return sirina; }
    public int getVisina() { return visina; }
    public int getPoeni() { return poeni; }

    public synchronized void pogodi() {
        zivoti--;
        if (zivoti <= 0) {
            this.pogodjen = true;
            this.boja = new Color(90, 90, 90);
            padanjeBrzina = 0.5;
            scena.dodajPoene(poeni);
        } else {
            // Potamni boju da pokaze ostecenje
            double faktor = (double) zivoti / maxZivoti;
            this.boja = new Color(
                Math.max((int) (originalBoja.getRed() * faktor), 50),
                Math.max((int) (originalBoja.getGreen() * faktor), 50),
                Math.max((int) (originalBoja.getBlue() * faktor), 50)
            );
        }
        scena.repaint();
    }

    public boolean pogodjen() { return this.pogodjen; }

    public void azurirajPadanje() {
        if (pogodjen) {
            padanjeBrzina += 0.2;
            y += padanjeBrzina;
            if (y > scena.getHeight()) {
                unisti();
            }
        }
    }

    @Override
    public synchronized void azuriraj() throws InterruptedException {
        super.azuriraj();
    }

    @Override
    public void paint(Graphics g) {
        if (!(g instanceof Graphics2D)) return;
        Graphics2D g2 = (Graphics2D) g;

        if (!pogodjen) {
            // Gradijent ispuna
            GradientPaint gp = new GradientPaint(
                (float) x, (float) y, svetlijaVerzija(boja),
                (float) x, (float) (y + visina), boja);
            g2.setPaint(gp);
        } else {
            g2.setColor(boja);
        }
        g2.fillRect((int) x, (int) y, sirina, visina);

        if (!pogodjen) {
            // 3D osvetljenje (gornja-leva ivica)
            g2.setColor(svetlijaVerzija(boja));
            g2.drawLine((int) x, (int) y, (int) x + sirina - 1, (int) y);
            g2.drawLine((int) x, (int) y, (int) x, (int) y + visina - 1);

            // 3D senka (donja-desna ivica)
            g2.setColor(tamnijaVerzija(boja));
            g2.drawLine((int) x + 1, (int) y + visina - 1,
                    (int) x + sirina - 1, (int) y + visina - 1);
            g2.drawLine((int) x + sirina - 1, (int) y + 1,
                    (int) x + sirina - 1, (int) y + visina - 1);
        }

        // Indikator zivoticnosti (tackice za multi-hit cigle)
        if (!pogodjen && maxZivoti > 1) {
            g2.setColor(new Color(255, 255, 255, 180));
            int tackaR = 3;
            int startX = (int) x + sirina / 2 - (zivoti * (tackaR + 2)) / 2;
            for (int i = 0; i < zivoti; i++) {
                g2.fillOval(startX + i * (tackaR + 2), (int) y + visina / 2 - tackaR / 2,
                        tackaR, tackaR);
            }
        }
    }

    private Color svetlijaVerzija(Color c) {
        return new Color(
            Math.min(c.getRed() + 60, 255),
            Math.min(c.getGreen() + 60, 255),
            Math.min(c.getBlue() + 60, 255));
    }

    private Color tamnijaVerzija(Color c) {
        return new Color(
            Math.max(c.getRed() - 60, 0),
            Math.max(c.getGreen() - 60, 0),
            Math.max(c.getBlue() - 60, 0));
    }

    @Override
    public char dohvOznaku() { return 'C'; }
}
