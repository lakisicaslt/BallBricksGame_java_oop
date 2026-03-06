package igraLoptica;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.security.SecureRandom;

public class Loptica extends AktFigura {
    private int r;
    private double dx, dy;
    private double nextX, nextY;
    private int periodBrojac = 0;
    SecureRandom rand = new SecureRandom();
    private Cigla poslednjaPogodjenaCigla = null;

    // Trag efekat
    private static final int TRAG_DUZINA = 10;
    private double[] tragX = new double[TRAG_DUZINA];
    private double[] tragY = new double[TRAG_DUZINA];
    private int tragIndex = 0;
    private boolean tragInicijalizovan = false;

    public Loptica(Scena scena, double x, double y, int cekaj, int r) {
        super(scena, x, y, new Color(100, 255, 100), cekaj);
        this.r = r;
        this.dx = rand.nextDouble() * 2 - 1;
        this.dy = -(rand.nextDouble() * 0.5 + 0.8); // uvek ide gore
        for (int i = 0; i < TRAG_DUZINA; i++) {
            tragX[i] = x;
            tragY[i] = y;
        }
        tragInicijalizovan = true;
    }

    @Override
    public synchronized void azuriraj() {
        // Zapamti poziciju za trag
        tragX[tragIndex] = x;
        tragY[tragIndex] = y;
        tragIndex = (tragIndex + 1) % TRAG_DUZINA;

        nextX = x + dx;
        nextY = y + dy;

        if (nextX <= 0 || nextX + r >= scena.getWidth()) {
            dx = -dx;
            nextX = x + dx;
            periodBrojac++;
        }

        if (nextY <= 0) {
            dy = -dy;
            nextY = y + dy;
            periodBrojac++;
        }

        if (nextY + r >= scena.getHeight()) {
            scena.izgubiZivot();
            scena.ukloniFiguru(this);
            return;
        }

        if (periodBrojac >= 100) {
            dx *= 1.1;
            dy *= 1.1;
            periodBrojac = 0;
        }

        x = nextX;
        y = nextY;

        proveriSudarCigla(nextX, nextY);
        proveriSudarIgrac(nextX, nextY);
        this.scena.repaint();
    }

    private void proveriSudarCigla(double nextX, double nextY) {
        synchronized (scena) {
            for (Figura f : scena.figure) {
                if (f instanceof Cigla && !((Cigla) f).pogodjen()
                        && sudarSaCiglom((Cigla) f, nextX, nextY)) {
                    if (f != poslednjaPogodjenaCigla) {
                        dy = -dy;
                        ((Cigla) f).pogodi();
                        poslednjaPogodjenaCigla = (Cigla) f;
                        periodBrojac++;
                        break;
                    }
                }
            }
        }
    }

    private void proveriSudarIgrac(double nextX, double nextY) {
        synchronized (scena) {
            if (scena.igrac != null && sudarSaIgracem(scena.igrac, nextX, nextY)) {
                periodBrojac++;

                // Ugao odbijanja zavisi od pozicije pogodka na palici
                double igracCentar = scena.igrac.x + scena.igrac.getSirina() / 2.0;
                double lopticaCentar = nextX + r / 2.0;
                double offset = (lopticaCentar - igracCentar) / (scena.igrac.getSirina() / 2.0);
                offset = Math.max(-0.9, Math.min(0.9, offset));

                double brzina = Math.sqrt(dx * dx + dy * dy);
                double ugao = offset * Math.PI / 3; // max 60 stepeni
                dx = brzina * Math.sin(ugao);
                dy = -Math.abs(brzina * Math.cos(ugao));
            }
        }
    }

    private boolean sudarSaCiglom(Cigla cigla, double nextX, double nextY) {
        double ciglaX = cigla.x;
        double ciglaY = cigla.y;
        double ciglaSirina = cigla.getSirina();
        double ciglaVisina = cigla.getVisina();

        return nextX < ciglaX + ciglaSirina &&
               nextX + r > ciglaX &&
               nextY < ciglaY + ciglaVisina &&
               nextY + r > ciglaY;
    }

    private boolean sudarSaIgracem(Igrac igrac, double nextX, double nextY) {
        double igracX = igrac.x;
        double igracY = igrac.y;
        double igracSirina = igrac.getSirina();
        double igracVisina = igrac.getVisina();

        return nextX < igracX + igracSirina &&
               nextX + r > igracX &&
               nextY < igracY + igracVisina &&
               nextY + r > igracY;
    }

    @Override
    public void paint(Graphics g) {
        if (!(g instanceof Graphics2D)) return;
        if (!tragInicijalizovan) return;
        Graphics2D g2 = (Graphics2D) g;

        // Trag lopte (transparentni krugovi bez AlphaComposite)
        for (int i = 0; i < TRAG_DUZINA; i++) {
            int idx = (tragIndex + i) % TRAG_DUZINA;
            int alpha = (int) ((float) (i + 1) / TRAG_DUZINA * 80);
            int velicina = (int) (r * ((float) (i + 1) / TRAG_DUZINA) * 0.75);
            if (velicina < 2) velicina = 2;

            g2.setColor(new Color(80, 255, 80, alpha));
            int ox = (r - velicina) / 2;
            int oy = (r - velicina) / 2;
            g2.fillOval((int) tragX[idx] + ox, (int) tragY[idx] + oy, velicina, velicina);
        }

        // Glavna lopta sa gradijentom
        GradientPaint gp = new GradientPaint(
            (float) x, (float) y, new Color(190, 255, 190),
            (float) (x + r), (float) (y + r), new Color(20, 170, 20));
        g2.setPaint(gp);
        g2.fillOval((int) x, (int) y, r, r);

        // Sjaj
        g2.setColor(new Color(230, 255, 230));
        int hx = (int) (x + r * 0.25);
        int hy = (int) (y + r * 0.2);
        int hs = Math.max(r / 4, 2);
        g2.fillOval(hx, hy, hs, hs);

        // Tanak okvir
        g2.setColor(new Color(30, 140, 30));
        g2.drawOval((int) x, (int) y, r, r);
    }

    @Override
    public char dohvOznaku() {
        return 'L';
    }
}
