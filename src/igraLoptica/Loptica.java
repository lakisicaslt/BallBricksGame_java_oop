package igraLoptica;

import java.awt.Color;
import java.awt.Graphics;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Random;

public class Loptica extends AktFigura {
    private int r;
    private double dx, dy;
    private double nextX, nextY;
    private int periodBrojac = 0;
    SecureRandom rand = new SecureRandom();
    private Cigla poslednjaPogodjenaCigla = null;

    public Loptica(Scena scena, double x, double y, int cekaj, int r) {
        super(scena, x, y, Color.green, cekaj);
        this.r = r;
        this.dx = rand.nextDouble() * 2 - 1; // [-1, 1)
        this.dy = rand.nextDouble() * -1; // [0, -1)
        System.out.println("Loptica kreirana: dx = " + dx + ", dy = " + dy);
    }

    @Override
    public synchronized void azuriraj() {
        nextX = x + dx;
        nextY = y + dy;


        if (nextX <= 0 || nextX + r >= scena.getWidth()) {
            System.out.println("Sudar sa zidom");
            dx = -dx;
            nextX = x + dx;  
            periodBrojac++;
        }

        
        if (nextY <= 0) {
            System.out.println("Sudar sa gornjom ivicom");
            dy = -dy;
            nextY = y + dy;  
            periodBrojac++;
        }
        if (nextY + r >= scena.getHeight()) {
            System.out.println("Sudar sa donjom ivicom");
            scena.ukloniFiguru(this); 
            return;
        }
        if (periodBrojac >= 100) {
            dx *= 1.1;
            dy *= 1.1;
            periodBrojac = 0;
            System.out.println("Brzina povećana: dx = " + dx + ", dy = " + dy);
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
                if (f instanceof Cigla && sudarSaCiglom((Cigla) f, nextX, nextY)) {
                    if (f != poslednjaPogodjenaCigla) {
                        System.out.println("Sudar sa ciglom");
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
                System.out.println("Sudar sa igracem");
                periodBrojac++;
                dy = -dy;  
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
        g.setColor(boja);
        g.fillOval((int)x, (int)y, r, r);
    }

    @Override
    public char dohvOznaku() {
        return 'L';
    }
}
