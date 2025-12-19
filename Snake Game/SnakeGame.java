import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class SnakeGame extends JPanel implements ActionListener, KeyListener {

    private Timer timer;
    private int delay = 120;
    private final int tile = 20;
    private final int width = 600;
    private final int height = 600;

    private int dirX = tile, dirY = 0;
    private boolean running = true;

    private int score = 0;

    private ArrayList<Point> snake = new ArrayList<>();
    private Point food;
    private Random rand = new Random();

    private JButton restartButton;

    public SnakeGame() {
        setPreferredSize(new Dimension(width, height));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
        setLayout(null);

        restartButton = new JButton("Restart");
        restartButton.setBounds(250, 330, 100, 30);
        restartButton.setVisible(false);
        restartButton.addActionListener(e -> restartGame());
        add(restartButton);

        startGame();
    }

    private void startGame() {
        snake.clear();
        snake.add(new Point(300, 300));
        dirX = tile;
        dirY = 0;
        score = 0;
        delay = 120;
        running = true;

        spawnFood();

        if (timer != null) timer.stop();
        timer = new Timer(delay, this);
        timer.start();
    }

    private void restartGame() {
        restartButton.setVisible(false);
        startGame();
        repaint();
    }

    private void spawnFood() {
        Point p;
        do {
            int x = rand.nextInt(width / tile) * tile;
            int y = rand.nextInt(height / tile) * tile;
            p = new Point(x, y);
        } while (snake.contains(p));
        food = p;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Comida
        g.setColor(Color.RED);
        g.fillOval(food.x, food.y, tile, tile);

        // Snake
        g.setColor(Color.GREEN);
        for (Point p : snake) {
            g.fillRect(p.x, p.y, tile, tile);
        }

        // Pontuação
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Score: " + score, 10, 20);

        // Game Over
        if (!running) {
            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("GAME OVER", 180, 260);

            g.setFont(new Font("Arial", Font.PLAIN, 18));
            g.drawString("Pressione R ou clique em Restart", 160, 300);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!running) return;

        Point head = snake.get(0);
        Point newHead = new Point(head.x + dirX, head.y + dirY);

        // Colisão com parede
        if (newHead.x < 0 || newHead.y < 0 ||
            newHead.x >= width || newHead.y >= height) {
            gameOver();
            return;
        }

        // Colisão com o próprio corpo
        if (snake.contains(newHead)) {
            gameOver();
            return;
        }

        snake.add(0, newHead);

        // Comer comida
        if (newHead.equals(food)) {
            score += 10;
            spawnFood();
            increaseSpeed();
        } else {
            snake.remove(snake.size() - 1);
        }

        repaint();
    }

    private void increaseSpeed() {
        if (delay > 50) {
            delay -= 5;
            timer.setDelay(delay);
        }
    }

    private void gameOver() {
        running = false;
        restartButton.setVisible(true);
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP -> {
                if (dirY == 0) { dirX = 0; dirY = -tile; }
            }
            case KeyEvent.VK_DOWN -> {
                if (dirY == 0) { dirX = 0; dirY = tile; }
            }
            case KeyEvent.VK_LEFT -> {
                if (dirX == 0) { dirX = -tile; dirY = 0; }
            }
            case KeyEvent.VK_RIGHT -> {
                if (dirX == 0) { dirX = tile; dirY = 0; }
            }
            case KeyEvent.VK_R -> {
                if (!running) restartGame();
            }
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Snake Game");

        SnakeGame game = new SnakeGame();
        frame.add(game);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setVisible(true);
    }
}