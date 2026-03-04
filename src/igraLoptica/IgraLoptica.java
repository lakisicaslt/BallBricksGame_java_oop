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

    public IgraLoptica() {
        setTitle("Aplikacija");
        setSize(400, 400);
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
    	novaIgra.addActionListener(e->scena.pokreni());
    	menu.addSeparator();
    	MenuItem zatvori = new MenuItem("zatvori", new MenuShortcut('Z'));
    	zatvori.addActionListener(e->{scena.zavrsi();
        dispose();});
    	menu.add(zatvori);
    	
    	
    	
	}

	private void dodajListenere() {
        scena.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:
                        igrac.pomeriX(-10);
                        break;
                    case KeyEvent.VK_RIGHT:
                        igrac.pomeriX(10);
                        break;
                }
            }
        });
        
        scena.addMouseListener(new MouseAdapter() {
        	@Override
            public void mouseClicked(MouseEvent e) {
                if (igrac != null) {
                    new Thread(() -> {
                        System.out.println("Mouse clicked.");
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
        int sirinaCigle = 50;
        int visinaCigle = 20;
        int razmak = 5; // razmak između cigli
        int brojCigalaPoRedu = (getWidth() - razmak) / (sirinaCigle + razmak);
        for (int i = 0; i < brojCigalaPoRedu; i++) {
            for (int j = 0; j < 3; j++) {
                int x = i * (sirinaCigle + razmak) + razmak / 2;
                int y = j * (visinaCigle + razmak) + razmak / 2;
                scena.dodajFiguru(new Cigla(scena, x, y, 10, sirinaCigle, visinaCigle));
            }
        }
        igrac = new Igrac(scena, 60, 10); // sirina 60, visina 10
        scena.dodajFiguru(igrac);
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
