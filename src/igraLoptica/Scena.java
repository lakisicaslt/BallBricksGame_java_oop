package igraLoptica;

import java.awt.Canvas;
import java.awt.Graphics;
import java.awt.image.BufferStrategy;
import java.util.ArrayList;
import java.util.List;

public class Scena extends Canvas implements Runnable {

    ArrayList<Figura> figure;
    private Thread nit = new Thread(this);
    private boolean radi;
    Igrac igrac;  

    public Scena() {
        figure = new ArrayList<>();
        nit.start(); 
    }

    public void dodajFiguru(Figura f) {
        synchronized (this) {
            figure.add(f);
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

            repaint();
        }
    }



    public synchronized void pokreni() {
        radi = true;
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

        do {
            do {
                g = bufferStrategy.getDrawGraphics();
                g.clearRect(0, 0, getWidth(), getHeight());
                synchronized (this) {
                    for (Figura f : figure) {
                        f.paint(g);
                    }
                }
                g.dispose();
            } while (bufferStrategy.contentsRestored());

            bufferStrategy.show();
        } while (bufferStrategy.contentsLost());
    }

    

    
}
