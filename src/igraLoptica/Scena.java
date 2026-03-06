package igraLoptica;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferStrategy;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Scena extends Canvas implements Runnable {

    ArrayList<Figura> figure;
    private Thread nit;
    private boolean radi;
    Igrac igrac;

    // Rezultat i zivoti
    private int poeni = 0;
    private int zivoti = 3;
    private String stanje = "cekam"; // "cekam", "igra", "kraj", "pobeda"

    // Zvezde u pozadini
    private boolean zvezdeInit = false;
    private int[] zvezdeX, zvezdeY, zvezdeVel;

    public Scena() {
        figure = new ArrayList<>();
        setBackground(new Color(15, 15, 35));
        nit = new Thread(this);
        nit.setDaemon(true);
        nit.start();
    }

    private void initZvezde() {
        if (zvezdeInit) return;
        zvezdeInit = true;
        Random rnd = new Random(42);
        int n = 70;
        zvezdeX = new int[n];
        zvezdeY = new int[n];
        zvezdeVel = new int[n];
        int w = Math.max(getWidth(), 200);
        int h = Math.max(getHeight(), 200);
        for (int i = 0; i < n; i++) {
            zvezdeX[i] = rnd.nextInt(w);
            zvezdeY[i] = rnd.nextInt(h);
            zvezdeVel[i] = rnd.nextInt(2) + 1;
        }
    }

    public void dodajFiguru(Figura f) {
        synchronized (this) {
            if (!figure.contains(f)) {
                figure.add(f);
            }
            if (f instanceof Igrac) {
                igrac = (Igrac) f;
            }
            repaint();
        }
    }

    public void dohvFiguru(int i) {
        synchronized (this) {
            figure.get(i);
        }
    }

    public void ukloniFiguru(Figura f) {
        synchronized (this) {
            figure.remove(f);
            repaint();
        }
    }

    public synchronized void dodajPoene(int p) {
        poeni += p;
        proveriPobedu();
    }

    public synchronized void izgubiZivot() {
        zivoti--;
        if (zivoti <= 0) {
            stanje = "kraj";
        }
    }

    private void proveriPobedu() {
        boolean imaCigli = false;
        for (Figura f : figure) {
            if (f instanceof Cigla && !((Cigla) f).pogodjen()) {
                imaCigli = true;
                break;
            }
        }
        if (!imaCigli) {
            stanje = "pobeda";
        }
    }

    public synchronized void resetuj() {
        radi = false;
        poeni = 0;
        zivoti = 3;
        stanje = "cekam";
        for (Figura f : figure) {
            if (f instanceof AktFigura) {
                ((AktFigura) f).zavrsi();
            }
        }
        figure.clear();
        igrac = null;
        if (!nit.isAlive()) {
            nit = new Thread(this);
            nit.setDaemon(true);
            nit.start();
        }
    }

    @Override
    public void run() {
        while (!Thread.interrupted()) {
            try {
                synchronized (this) {
                    while (!radi) {
                        wait();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            List<Figura> copyOfFigures;
            synchronized (this) {
                copyOfFigures = new ArrayList<>(figure);
            }

            for (Figura f : copyOfFigures) {
                if (f instanceof Loptica) {
                    ((Loptica) f).azuriraj();
                }
            }

            // Azuriranje padajucih cigli
            for (Figura f : copyOfFigures) {
                if (f instanceof Cigla && ((Cigla) f).pogodjen()) {
                    ((Cigla) f).azurirajPadanje();
                }
            }

            repaint();
        }
    }

    public synchronized void pokreni() {
        radi = true;
        stanje = "igra";
        for (Figura f : figure) {
            if (f instanceof AktFigura) {
                AktFigura ff = (AktFigura) f;
                ff.pokreni();
            }
        }
        notifyAll();
    }

    public synchronized void zavrsi() {
        for (Figura f : figure) {
            if (f instanceof AktFigura) {
                AktFigura ff = (AktFigura) f;
                ff.zavrsi();
            }
        }
        nit.interrupt();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        createBufferStrategy(2);
    }

    @Override
    public void paint(Graphics g) {
        BufferStrategy bufferStrategy = getBufferStrategy();
        if (bufferStrategy == null) {
            return;
        }

        initZvezde();

        do {
            do {
                Graphics2D g2 = (Graphics2D) bufferStrategy.getDrawGraphics();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                // Gradijent pozadina
                GradientPaint pozadina = new GradientPaint(
                        0, 0, new Color(15, 15, 50),
                        0, getHeight(), new Color(5, 5, 20));
                g2.setPaint(pozadina);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Zvezde
                if (zvezdeX != null) {
                    for (int i = 0; i < zvezdeX.length; i++) {
                        int sjaj = 60 + (int) (40 * Math.sin(System.currentTimeMillis() * 0.001 + i));
                        g2.setColor(new Color(sjaj, sjaj, sjaj + 30));
                        g2.fillRect(zvezdeX[i], zvezdeY[i], zvezdeVel[i], zvezdeVel[i]);
                    }
                }

                // Grid linije za atmosferu
                g2.setColor(new Color(25, 25, 55));
                for (int i = 0; i < getWidth(); i += 40) {
                    g2.drawLine(i, 0, i, getHeight());
                }
                for (int i = 0; i < getHeight(); i += 40) {
                    g2.drawLine(0, i, getWidth(), i);
                }

                // Bočne ivice (neon)
                g2.setColor(new Color(40, 80, 200));
                g2.fillRect(0, 0, 2, getHeight());
                g2.fillRect(getWidth() - 2, 0, 2, getHeight());
                g2.fillRect(0, 0, getWidth(), 2);

                // Zone smrti (donja ivica)
                g2.setColor(new Color(255, 40, 40, 115));
                g2.fillRect(0, getHeight() - 4, getWidth(), 4);

                synchronized (this) {
                    for (Figura f : figure) {
                        f.paint(g2);
                    }
                }

                // HUD
                nacrtajHUD(g2);

                // Overlay za kraj/pobedu
                if ("kraj".equals(stanje)) {
                    nacrtajOverlay(g2, "GAME OVER", new Color(220, 40, 40));
                } else if ("pobeda".equals(stanje)) {
                    nacrtajOverlay(g2, "POBEDA!", new Color(40, 220, 40));
                }

                g2.dispose();
            } while (bufferStrategy.contentsRestored());

            bufferStrategy.show();
        } while (bufferStrategy.contentsLost());
    }

    private void nacrtajHUD(Graphics2D g2) {
        // Poeni
        g2.setFont(new Font("Consolas", Font.BOLD, 16));
        g2.setColor(new Color(200, 200, 255));
        g2.drawString("Poeni: " + poeni, 10, getHeight() - 10);

        // Zivoti kao srca
        String srca = "";
        for (int i = 0; i < zivoti; i++) srca += "\u2665 ";
        g2.setColor(new Color(255, 80, 80));
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(srca, getWidth() - fm.stringWidth(srca) - 10, getHeight() - 8);
    }

    private void nacrtajOverlay(Graphics2D g2, String tekst, Color boja) {
        // Poluprovidna pozadina
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Senka teksta
        g2.setFont(new Font("Consolas", Font.BOLD, 40));
        FontMetrics fm = g2.getFontMetrics();
        int tx = (getWidth() - fm.stringWidth(tekst)) / 2;
        int ty = getHeight() / 2;
        g2.setColor(new Color(0, 0, 0));
        g2.drawString(tekst, tx + 3, ty + 3);

        // Glavni tekst
        g2.setColor(boja);
        g2.drawString(tekst, tx, ty);

        // Poeni ispod
        g2.setFont(new Font("Consolas", Font.BOLD, 20));
        String poeniTxt = "Poeni: " + poeni;
        fm = g2.getFontMetrics();
        g2.setColor(new Color(220, 220, 255));
        g2.drawString(poeniTxt, (getWidth() - fm.stringWidth(poeniTxt)) / 2, ty + 40);

        // Uputstvo
        g2.setFont(new Font("Consolas", Font.PLAIN, 14));
        String uputstvo = "Ctrl+N za novu igru";
        fm = g2.getFontMetrics();
        g2.setColor(new Color(160, 160, 180));
        g2.drawString(uputstvo, (getWidth() - fm.stringWidth(uputstvo)) / 2, ty + 70);
    }

    public int getPoeni() { return poeni; }
    public int getZivoti() { return zivoti; }
    public String getStanje() { return stanje; }
}
