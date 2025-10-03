
import java.awt.*;
import java.awt.event.*;
import java.util.*;

class Obstacle {

    int x, y, w, h, s;

    public Obstacle(int x, int y, int w, int h, int s) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.s = s;
    }

    public void move(int sw, int sh) {
        x -= s;
        if (x + w < 0) {
            x = sw + (int) (Math.random() * 200);
            w = 40 + (int) (Math.random() * 80);
            h = 40 + (int) (Math.random() * 100);
            y = (int) (Math.random() * (sh - h));
        }
    }

    public void draw(Graphics g) {
        g.setColor(Color.magenta);
        g.fillRect(x, y, w, h);
    }
}

class Laser {

    int y;
    int st;
    int t;
    final int WT = 80;
    final int FT = 40;

    public Laser(int y) {
        this.y = y;
        this.st = 1;
        this.t = 0;
    }

    public void update() {
        t++;
        if (st == 1 && t > WT) {
            st = 2;
            t = 0;
        } else if (st == 2 && t > FT) {
            st = 0;
        }
    }

    public void draw(Graphics g, int sw) {
        if (st == 1) {
            g.setColor(Color.ORANGE);
            g.fillRect(0, y - 2, sw, 4);
        } else if (st == 2) {
            g.setColor(Color.CYAN);
            g.fillRect(0, y - 6, sw, 12);
        }
    }

    public boolean isF() {
        return st == 2;
    }

    public boolean isO() {
        return st == 0;
    }

    public Rectangle getBounds(int sw) {
        if (isF()) {
            return new Rectangle(0, y - 6, sw, 12);
        }
        return new Rectangle(0, 0, 0, 0);
    }
}

class Game extends Frame implements KeyListener, Runnable {

    int w = 800, h = 600;
    int pY = 550, pV = 0, g = 2, u = 1;
    final int PX = 350;
    final int PS = 40;
    boolean r = true;
    int score = 0;
    ArrayList<Obstacle> obs = new ArrayList<>();
    ArrayList<Laser> las = new ArrayList<>();
    private Image i;
    private Graphics gg;

    public Game() {
        super("Jumper Game");
        setSize(w, h);
        setResizable(false);
        setVisible(true);
        setBackground(Color.BLACK);

        addKeyListener(this);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });

        for (int j = 0; j < 4; j++) {
            int ox = 800 + j * 250;
            int ow = 40 + (int) (Math.random() * 80);
            int oh = 40 + (int) (Math.random() * 100);
            int oy = (int) (Math.random() * (h - oh));
            obs.add(new Obstacle(ox, oy, ow, oh, 4));
        }

        new Thread(this).start();
    }

    public void run() {
        while (r) {
            updateGame();
            repaint();
            try {
                Thread.sleep(30);
            } catch (Exception e) {
            }
        }
    }

    private void updateGame() {
        if (u == 1) {
            pY += pV;
            pV += g;
            if (pY >= h - PS) {
                pY = h - PS;
                pV = 0;
            }
        } else if (u == 2) {
            pY -= pV;
            pV += g;
            if (pY <= 0) {
                pY = 0;
                pV = 0;
            }
        }

        score++;

        for (Obstacle ob : obs) {
            ob.move(w, h);
        }

        if (Math.random() < 0.008 && las.size() < 2) {
            las.add(new Laser(50 + (int) (Math.random() * (h - 100))));
        }

        ArrayList<Laser> lR = new ArrayList<>();
        for (Laser l : las) {
            l.update();
            if (l.isO()) {
                lR.add(l);
            }
        }
        las.removeAll(lR);

        collided();
    }

    private void collided() {
        Rectangle pR = new Rectangle(PX, pY, PS, PS);

        for (Obstacle ob : obs) {
            Rectangle oR = new Rectangle(ob.x, ob.y, ob.w, ob.h);
            if (pR.intersects(oR)) {
                r = false;
            }
        }

        for (Laser l : las) {
            if (l.isF() && pR.intersects(l.getBounds(w))) {
                r = false;
            }
        }
    }

    public void update(Graphics g) {
        if (i == null) {
            i = createImage(this.getSize().width, this.getSize().height);
            gg = i.getGraphics();
        }
        gg.setColor(getBackground());
        gg.fillRect(0, 0, this.getSize().width, this.getSize().height);
        gg.setColor(getForeground());
        paint(gg);
        g.drawImage(i, 0, 0, this);
    }

    public void paint(Graphics g) {
        g.setColor(Color.RED);
        g.fillRect(PX, pY, PS, PS);

        for (Obstacle ob : obs) {
            ob.draw(g);
        }

        for (Laser l : las) {
            l.draw(g, w);
        }

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.drawString("Score: " + score, 20, 50);

        if (!r) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, w, h);

            //Game Over
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 60));
            g.drawString("GAME OVER", w / 2 - 200, h / 2);

            //Final Score
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 30));
            g.drawString("Final Score: " + score, w / 2 - 120, h / 2 + 50);

            //Restart Instruction
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Press SPACE to Restart", w / 2 - 110, h / 2 + 100);
        }
    }

    private void resetGame(){
        pY = 550;
        pV = 0;
        u = 1;
        r = true;
        score = 0;
        obs.clear();
        las.clear();
        for (int j = 0; j < 4; j++) {
            int ox = 800 + j * 250;
            int ow = 40 + (int) (Math.random() * 80);
            int oh = 40 + (int) (Math.random() * 100);
            int oy = (int) (Math.random() * (h - oh));
            obs.add(new Obstacle(ox, oy, ow, oh, 4));
        }
        new Thread(this).start();
    }

    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            if(!r){
                this.resetGame();
                return;
            }
            u = (u == 1) ? 2 : 1;
            pV = 0;
        }
    }

    public void keyReleased(KeyEvent e) {
    }

    public void keyTyped(KeyEvent e) {
    }
}

public class Jumper {

    public static void main(String[] args) {
        new Game();
    }
}
