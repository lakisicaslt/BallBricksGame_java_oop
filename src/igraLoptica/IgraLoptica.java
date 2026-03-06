package igraLoptica;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Menu;
import java.awt.MenuBar;
import java.awt.MenuItem;
import java.awt.MenuShortcut;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class IgraLoptica extends Frame {

    private Scena scena = new Scena();
    private Igrac igrac;

    private static final Color[] BOJE_REDOVA = {
        new Color(255, 50, 50),     // crvena
        new Color(255, 140, 30),    // narandzasta
        new Color(255, 220, 40),    // zuta
        new Color(50, 200, 50),     // zelena
        new Color(50, 180, 220)     // plava
    };

    private static final int[] POENI_REDOVA = {50, 40, 30, 20, 10};
    private static final int[] ZIVOTI_REDOVA = {2, 2, 1, 1, 1};

    public IgraLoptica() {
        setTitle("Igra Loptica - Breakout");
        setSize(600, 500);
        setLayout(new BorderLayout());
        add(scena, BorderLayout.CENTER);
        setResizable(false);
        setVisible(true);
        requestFocus();
        populateWindow();
        dodajListenere();
        dodajMeni();
    }

    private void dodajMeni() {
        MenuBar bar = new MenuBar();
        setMenuBar(bar);
        Menu menu = new Menu("Akcija");
        bar.add(menu);
        MenuItem novaIgra = new MenuItem("Nova igra", new MenuShortcut('N'));
        menu.add(novaIgra);
        novaIgra.addActionListener(e -> novaIgra());
        menu.addSeparator();
        MenuItem zatvori = new MenuItem("Zatvori", new MenuShortcut('Z'));
        zatvori.addActionListener(e -> {
            scena.zavrsi();
            dispose();
        });
        menu.add(zatvori);
    }

    private void novaIgra() {
        scena.resetuj();
        populateWindow();
        scena.pokreni();
        scena.requestFocus();
    }

    private void dodajListenere() {
        scena.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:
                        igrac.pomeriX(-15);
                        break;
                    case KeyEvent.VK_RIGHT:
                        igrac.pomeriX(15);
                        break;
                }
            }
        });

        scena.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (igrac != null
                        && !"kraj".equals(scena.getStanje())
                        && !"pobeda".equals(scena.getStanje())) {
                    new Thread(() -> {
                        igrac.ispaliLopticu();
                    }).start();
                }
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                scena.zavrsi();
                dispose();
            }
        });
    }

    private void populateWindow() {
        int sirinaCigle = 55;
        int visinaCigle = 20;
        int razmak = 4;
        int offsetY = 30;
        int brojRedova = 5;
        int brojCigalaPoRedu = (scena.getWidth() - razmak) / (sirinaCigle + razmak);

        // Centriraj cigle horizontalno
        int ukupnaSirina = brojCigalaPoRedu * (sirinaCigle + razmak) - razmak;
        int offsetX = (scena.getWidth() - ukupnaSirina) / 2;

        for (int j = 0; j < brojRedova; j++) {
            Color boja = BOJE_REDOVA[j % BOJE_REDOVA.length];
            int poeni = POENI_REDOVA[j % POENI_REDOVA.length];
            int zivotiCigle = ZIVOTI_REDOVA[j % ZIVOTI_REDOVA.length];
            for (int i = 0; i < brojCigalaPoRedu; i++) {
                int x = offsetX + i * (sirinaCigle + razmak);
                int y = offsetY + j * (visinaCigle + razmak);
                new Cigla(scena, x, y, 10, sirinaCigle, visinaCigle, boja, zivotiCigle, poeni);
            }
        }
        igrac = new Igrac(scena, 80, 12);
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        scena.repaint();
    }

    public static void main(String[] args) {
        new IgraLoptica();
    }
}
