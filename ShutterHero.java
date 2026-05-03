import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class ShutterHero extends JFrame {
    private GamePanel gamePanel;
    private Timer gameTimer;
    private boolean isRunning = false;
    
    public ShutterHero() {
        setTitle("快门超人 - Shutter Hero");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        gamePanel = new GamePanel();
        add(gamePanel);
        
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        
        startGame();
    }
    
    private void startGame() {
        isRunning = true;
        gameTimer = new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gamePanel.update();
                gamePanel.repaint();
            }
        });
        gameTimer.start();
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new ShutterHero();
            }
        });
    }
}

class GamePanel extends JPanel implements KeyListener, MouseListener, MouseMotionListener {
    private static final int WIDTH = 1200;
    private static final int HEIGHT = 700;
    
    private Player player;
    private ArrayList<Enemy> enemies;
    private ArrayList<Particle> particles;
    private Random random;
    private int score;
    private int wave;
    private int flashCharge;
    private boolean isOverexposed;
    private int overexposureTimer;
    private boolean[] keys;
    private Point mousePos;
    private boolean isMousePressed;
    private long lastShutterTime;
    private float focusIntensity;
    private boolean isPerfectDodge;
    private int perfectDodgeCount;
    
    private Color backgroundColor;
    private float vignetteIntensity;
    private float bloomEffect;
    
    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        
        initializeGame();
    }
    
    private void initializeGame() {
        player = new Player(WIDTH / 2, HEIGHT / 2);
        enemies = new ArrayList<>();
        particles = new ArrayList<>();
        random = new Random();
        
        score = 0;
        wave = 1;
        flashCharge = 0;
        isOverexposed = false;
        overexposureTimer = 0;
        keys = new boolean[256];
        mousePos = new Point(WIDTH / 2, HEIGHT / 2);
        isMousePressed = false;
        lastShutterTime = 0;
        focusIntensity = 0f;
        isPerfectDodge = false;
        perfectDodgeCount = 0;
        
        backgroundColor = new Color(20, 20, 30);
        vignetteIntensity = 0.3f;
        bloomEffect = 0f;
        
        spawnWave(wave);
    }
    
    private void spawnWave(int waveNumber) {
        int enemyCount = 2 + waveNumber;
        for (int i = 0; i < enemyCount; i++) {
            int side = random.nextInt(4);
            int x, y;
            
            switch (side) {
                case 0: x = random.nextInt(WIDTH); y = -50; break;
                case 1: x = WIDTH + 50; y = random.nextInt(HEIGHT); break;
                case 2: x = random.nextInt(WIDTH); y = HEIGHT + 50; break;
                default: x = -50; y = random.nextInt(HEIGHT); break;
            }
            
            enemies.add(new Enemy(x, y, waveNumber));
        }
    }
    
    public void update() {
        if (!isOverexposed) {
            updatePlayer();
            updateEnemies();
            checkCollisions();
            checkFocusAttack();
            
            if (enemies.isEmpty()) {
                wave++;
                spawnWave(wave);
            }
        } else {
            overexposureTimer--;
            if (overexposureTimer <= 0) {
                isOverexposed = false;
                for (Enemy enemy : enemies) {
                    enemy.setStunned(false);
                }
            }
        }
        
        updateParticles();
        updateVisualEffects();
    }
    
    private void updatePlayer() {
        int dx = 0, dy = 0;
        if (keys[KeyEvent.VK_W] || keys[KeyEvent.VK_UP]) dy -= 1;
        if (keys[KeyEvent.VK_S] || keys[KeyEvent.VK_DOWN]) dy += 1;
        if (keys[KeyEvent.VK_A] || keys[KeyEvent.VK_LEFT]) dx -= 1;
        if (keys[KeyEvent.VK_D] || keys[KeyEvent.VK_RIGHT]) dx += 1;
        
        if (dx != 0 && dy != 0) {
            dx *= 0.707;
            dy *= 0.707;
        }
        
        player.move(dx, dy);
        
        if (mousePos != null) {
            player.lookAt(mousePos.x, mousePos.y);
        }
        
        if (isMousePressed) {
            focusIntensity = Math.min(1.0f, focusIntensity + 0.05f);
        } else {
            focusIntensity = Math.max(0f, focusIntensity - 0.03f);
        }
    }
    
    private void updateEnemies() {
        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);
            enemy.update(player);
            
            if (enemy.isDead()) {
                createDeathParticles(enemy.getX(), enemy.getY(), enemy.getColor());
                score += 100 * enemy.getLevel();
                enemies.remove(i);
            }
        }
    }
    
    private void checkCollisions() {
        for (Enemy enemy : enemies) {
            if (enemy.isAttacking()) {
                double distance = player.getDistanceTo(enemy);
                
                if (distance < enemy.getAttackRange()) {
                    if (focusIntensity > 0.3f && enemy.isInCriticalWindow()) {
                        isPerfectDodge = true;
                        perfectDodgeCount++;
                        flashCharge = Math.min(100, flashCharge + 20);
                        createFlashEffect(player.getX(), player.getY());
                        enemy.interruptAttack();
                    } else if (!isPerfectDodge) {
                        player.takeDamage(1);
                        createHitEffect(player.getX(), player.getY());
                        enemy.resetAttack();
                    }
                }
            }
            isPerfectDodge = false;
        }
        
        if (player.getHealth() <= 0) {
            initializeGame();
        }
    }
    
    private void checkFocusAttack() {
        if (focusIntensity >= 0.9f && isMousePressed) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastShutterTime > 300) {
                lastShutterTime = currentTime;
                performShutterAttack();
            }
        }
    }
    
    private void performShutterAttack() {
        createShutterEffect();
        
        float focusRange = player.getFocusRange() * focusIntensity;
        
        for (Enemy enemy : enemies) {
            if (enemy.isInCriticalWindow()) {
                double angleToEnemy = Math.atan2(
                    enemy.getY() - player.getY(),
                    enemy.getX() - player.getX()
                );
                double angleDiff = Math.abs(angleToEnemy - player.getLookAngle());
                if (angleDiff > Math.PI) angleDiff = 2 * Math.PI - angleDiff;
                
                if (angleDiff < Math.PI / 6) {
                    enemy.kill();
                    score += 200 * enemy.getLevel();
                    createFocusKillEffect(enemy.getX(), enemy.getY());
                }
            }
        }
        
        focusIntensity = 0f;
    }
    
    private void triggerOverexposure() {
        if (flashCharge >= 100) {
            isOverexposed = true;
            overexposureTimer = 180;
            flashCharge = 0;
            bloomEffect = 1.0f;
            
            for (Enemy enemy : enemies) {
                enemy.setStunned(true);
                if (enemy.getHealth() <= 1) {
                    enemy.kill();
                } else {
                    enemy.takeDamage(1);
                }
            }
            
            createOverexposureEffect();
        }
    }
    
    private void updateParticles() {
        for (int i = particles.size() - 1; i >= 0; i--) {
            Particle p = particles.get(i);
            p.update();
            if (p.isDead()) {
                particles.remove(i);
            }
        }
    }
    
    private void updateVisualEffects() {
        vignetteIntensity = 0.3f + focusIntensity * 0.4f;
        if (bloomEffect > 0) {
            bloomEffect *= 0.98f;
        }
    }
    
    private void createDeathParticles(int x, int y, Color color) {
        for (int i = 0; i < 20; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 2 + random.nextDouble() * 4;
            particles.add(new Particle(x, y, 
                (int)(Math.cos(angle) * speed),
                (int)(Math.sin(angle) * speed),
                color, 60));
        }
    }
    
    private void createFlashEffect(int x, int y) {
        for (int i = 0; i < 15; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 3 + random.nextDouble() * 3;
            particles.add(new Particle(x, y,
                (int)(Math.cos(angle) * speed),
                (int)(Math.sin(angle) * speed),
                Color.YELLOW, 40));
        }
    }
    
    private void createHitEffect(int x, int y) {
        for (int i = 0; i < 10; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 2 + random.nextDouble() * 2;
            particles.add(new Particle(x, y,
                (int)(Math.cos(angle) * speed),
                (int)(Math.sin(angle) * speed),
                Color.RED, 30));
        }
    }
    
    private void createShutterEffect() {
        for (int i = 0; i < 30; i++) {
            double angle = player.getLookAngle() + (random.nextDouble() - 0.5) * 0.5;
            double speed = 5 + random.nextDouble() * 5;
            particles.add(new Particle(player.getX(), player.getY(),
                (int)(Math.cos(angle) * speed),
                (int)(Math.sin(angle) * speed),
                new Color(200, 220, 255), 50));
        }
    }
    
    private void createFocusKillEffect(int x, int y) {
        for (int i = 0; i < 40; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 4 + random.nextDouble() * 6;
            particles.add(new Particle(x, y,
                (int)(Math.cos(angle) * speed),
                (int)(Math.sin(angle) * speed),
                new Color(100, 150, 255), 80));
        }
    }
    
    private void createOverexposureEffect() {
        for (int i = 0; i < 100; i++) {
            int x = random.nextInt(WIDTH);
            int y = random.nextInt(HEIGHT);
            particles.add(new Particle(x, y,
                (random.nextInt(5) - 2),
                (random.nextInt(5) - 2),
                Color.WHITE, 120));
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        drawBackground(g2d);
        drawParticles(g2d);
        drawEnemies(g2d);
        drawPlayer(g2d);
        drawFocusRing(g2d);
        drawUI(g2d);
        
        if (isOverexposed) {
            drawOverexposure(g2d);
        }
        
        drawVignette(g2d);
    }
    
    private void drawBackground(Graphics2D g2d) {
        g2d.setColor(backgroundColor);
        g2d.fillRect(0, 0, WIDTH, HEIGHT);
        
        g2d.setColor(new Color(40, 40, 60));
        for (int i = 0; i < WIDTH; i += 50) {
            g2d.drawLine(i, 0, i, HEIGHT);
        }
        for (int i = 0; i < HEIGHT; i += 50) {
            g2d.drawLine(0, i, WIDTH, i);
        }
    }
    
    private void drawPlayer(Graphics2D g2d) {
        int x = player.getX();
        int y = player.getY();
        
        g2d.setColor(new Color(80, 120, 200));
        g2d.fillOval(x - 20, y - 20, 40, 40);
        
        g2d.setColor(new Color(150, 180, 220));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawOval(x - 20, y - 20, 40, 40);
        
        g2d.setColor(Color.WHITE);
        int lensX = x + (int)(Math.cos(player.getLookAngle()) * 25);
        int lensY = y + (int)(Math.sin(player.getLookAngle()) * 25);
        g2d.fillOval(lensX - 8, lensY - 8, 16, 16);
        
        g2d.setColor(new Color(200, 220, 255, 150));
        g2d.fillOval(lensX - 5, lensY - 5, 10, 10);
    }
    
    private void drawEnemies(Graphics2D g2d) {
        for (Enemy enemy : enemies) {
            int x = enemy.getX();
            int y = enemy.getY();
            int size = 30 + enemy.getLevel() * 5;
            
            Color baseColor = enemy.getColor();
            if (enemy.isStunned()) {
                baseColor = new Color(
                    Math.min(255, baseColor.getRed() + 100),
                    Math.min(255, baseColor.getGreen() + 100),
                    Math.min(255, baseColor.getBlue() + 100)
                );
            }
            g2d.setColor(baseColor);
            g2d.fillOval(x - size/2, y - size/2, size, size);
            
            g2d.setColor(new Color(255, 100, 100));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(x - size/2, y - size/2, size, size);
            
            if (enemy.isAttacking()) {
                double attackProgress = enemy.getAttackProgress();
                int indicatorSize = (int)(size + 20 + attackProgress * 40);
                
                if (enemy.isInCriticalWindow()) {
                    g2d.setColor(new Color(255, 50, 50, 200));
                } else {
                    g2d.setColor(new Color(255, 150, 50, 150));
                }
                g2d.setStroke(new BasicStroke(3));
                g2d.drawOval(x - indicatorSize/2, y - indicatorSize/2, indicatorSize, indicatorSize);
                
                float dashSize = 5 + (float)attackProgress * 15;
                float[] dash = {dashSize, 10};
                g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10, dash, 0));
                g2d.setColor(new Color(255, 255, 50, 200));
                g2d.drawOval(x - (int)(indicatorSize * 1.2)/2, y - (int)(indicatorSize * 1.2)/2,
                    (int)(indicatorSize * 1.2), (int)(indicatorSize * 1.2));
            }
            
            g2d.setColor(baseColor.darker());
            g2d.fillRect(x - 15, y - size/2 - 15, 30, 5);
            g2d.setColor(Color.RED);
            g2d.fillRect(x - 15, y - size/2 - 15, 
                (int)(30 * (double)enemy.getHealth() / enemy.getMaxHealth()), 5);
        }
    }
    
    private void drawFocusRing(Graphics2D g2d) {
        if (focusIntensity > 0.1f) {
            int x = player.getX();
            int y = player.getY();
            float range = player.getFocusRange() * focusIntensity;
            
            float alpha = focusIntensity * 0.5f;
            g2d.setColor(new Color(100, 200, 255, (int)(alpha * 255)));
            g2d.setStroke(new BasicStroke(3));
            
            int ringSize = (int)range * 2;
            g2d.drawOval(x - ringSize/2, y - ringSize/2, ringSize, ringSize);
            
            double lookAngle = player.getLookAngle();
            int endX = x + (int)(Math.cos(lookAngle) * range);
            int endY = y + (int)(Math.sin(lookAngle) * range);
            
            g2d.setColor(new Color(150, 220, 255, (int)(focusIntensity * 200)));
            g2d.setStroke(new BasicStroke(5));
            g2d.drawLine(x, y, endX, endY);
            
            g2d.setColor(new Color(200, 240, 255, (int)(focusIntensity * 150)));
            g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10, new float[]{10, 5}, 0));
            
            double leftAngle = lookAngle - Math.PI / 6;
            double rightAngle = lookAngle + Math.PI / 6;
            int leftX = x + (int)(Math.cos(leftAngle) * range);
            int leftY = y + (int)(Math.sin(leftAngle) * range);
            int rightX = x + (int)(Math.cos(rightAngle) * range);
            int rightY = y + (int)(Math.sin(rightAngle) * range);
            
            g2d.drawLine(x, y, leftX, leftY);
            g2d.drawLine(x, y, rightX, rightY);
            g2d.drawArc(x - (int)range, y - (int)range, (int)range*2, (int)range*2,
                (int)(-rightAngle * 180 / Math.PI), (int)(Math.PI / 3 * 180 / Math.PI));
        }
    }
    
    private void drawParticles(Graphics2D g2d) {
        for (Particle p : particles) {
            float alpha = (float)p.getLife() / p.getMaxLife();
            g2d.setColor(new Color(
                p.getColor().getRed(),
                p.getColor().getGreen(),
                p.getColor().getBlue(),
                (int)(alpha * 255)
            ));
            int size = (int)(5 * alpha) + 1;
            g2d.fillOval(p.getX() - size/2, p.getY() - size/2, size, size);
        }
    }
    
    private void drawUI(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(20, 20, 200, 25);
        g2d.setColor(new Color(220, 60, 80));
        g2d.fillRect(20, 20, (int)(200 * (double)player.getHealth() / player.getMaxHealth()), 25);
        g2d.setColor(Color.WHITE);
        g2d.drawString("生命: " + player.getHealth() + "/" + player.getMaxHealth(), 30, 38);
        
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(20, 55, 200, 25);
        g2d.setColor(new Color(255, 220, 50));
        g2d.fillRect(20, 55, (int)(200 * (double)flashCharge / 100), 25);
        g2d.setColor(Color.WHITE);
        g2d.drawString("闪光灯: " + flashCharge + "%", 30, 73);
        
        if (flashCharge >= 100) {
            g2d.setColor(Color.YELLOW);
            g2d.drawString("按 SPACE 释放过曝奥义!", 20, 110);
        }
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        g2d.drawString("分数: " + score, WIDTH - 200, 45);
        g2d.drawString("波次: " + wave, WIDTH - 200, 80);
        
        g2d.setFont(new Font("Arial", Font.PLAIN, 14));
        g2d.setColor(new Color(200, 200, 200));
        g2d.drawString("WASD/方向键: 移动", 20, HEIGHT - 60);
        g2d.drawString("鼠标左键: 聚焦/快门攻击", 20, HEIGHT - 40);
        g2d.drawString("SPACE: 过曝奥义", 20, HEIGHT - 20);
        g2d.drawString("敌人红圈闪烁时聚焦可秒杀!", WIDTH - 280, HEIGHT - 40);
        g2d.drawString("完美闪避可积累闪光灯能量!", WIDTH - 280, HEIGHT - 20);
    }
    
    private void drawOverexposure(Graphics2D g2d) {
        float intensity = (float)Math.sin((double)overexposureTimer / 180 * Math.PI) * 0.7f;
        g2d.setColor(new Color(1.0f, 1.0f, 1.0f, intensity));
        g2d.fillRect(0, 0, WIDTH, HEIGHT);
        
        g2d.setColor(new Color(1.0f, 1.0f, 0.8f, intensity * 0.5f));
        g2d.setStroke(new BasicStroke(5));
        for (int i = 0; i < 8; i++) {
            double angle = (double)i / 8 * Math.PI * 2 + (double)(180 - overexposureTimer) / 180 * Math.PI;
            int x1 = WIDTH / 2 + (int)(Math.cos(angle) * 100);
            int y1 = HEIGHT / 2 + (int)(Math.sin(angle) * 100);
            int x2 = WIDTH / 2 + (int)(Math.cos(angle) * (600 + (180 - overexposureTimer) * 3));
            int y2 = HEIGHT / 2 + (int)(Math.sin(angle) * (600 + (180 - overexposureTimer) * 3));
            g2d.drawLine(x1, y1, x2, y2);
        }
    }
    
    private void drawVignette(Graphics2D g2d) {
        float intensity = vignetteIntensity;
        RadialGradientPaint rgp = new RadialGradientPaint(
            WIDTH / 2, HEIGHT / 2,
            Math.max(WIDTH, HEIGHT) / 2,
            new float[]{0.0f, 0.7f, 1.0f},
            new Color[]{
                new Color(0, 0, 0, 0),
                new Color(0, 0, 0, (int)(intensity * 0.5 * 255)),
                new Color(0, 0, 0, (int)(intensity * 255))
            }
        );
        g2d.setPaint(rgp);
        g2d.fillRect(0, 0, WIDTH, HEIGHT);
        
        if (bloomEffect > 0.01f) {
            g2d.setColor(new Color(1.0f, 1.0f, 1.0f, bloomEffect * 0.3f));
            g2d.fillRect(0, 0, WIDTH, HEIGHT);
        }
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        keys[e.getKeyCode()] = true;
        
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            triggerOverexposure();
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        keys[e.getKeyCode()] = false;
    }
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            isMousePressed = true;
        }
    }
    
    @Override
    public void mouseReleased(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            isMousePressed = false;
        }
    }
    
    @Override
    public void mouseMoved(MouseEvent e) {
        mousePos = e.getPoint();
    }
    
    @Override
    public void mouseDragged(MouseEvent e) {
        mousePos = e.getPoint();
    }
    
    @Override
    public void mouseClicked(MouseEvent e) {}
    
    @Override
    public void mouseEntered(MouseEvent e) {}
    
    @Override
    public void mouseExited(MouseEvent e) {}
}

class Player {
    private int x, y;
    private int health, maxHealth;
    private double lookAngle;
    private float focusRange;
    private final int speed = 5;
    
    public Player(int startX, int startY) {
        x = startX;
        y = startY;
        health = 5;
        maxHealth = 5;
        lookAngle = 0;
        focusRange = 200;
    }
    
    public void move(int dx, int dy) {
        x += dx * speed;
        y += dy * speed;
        
        x = Math.max(30, Math.min(1170, x));
        y = Math.max(30, Math.min(670, y));
    }
    
    public void lookAt(int targetX, int targetY) {
        lookAngle = Math.atan2(targetY - y, targetX - x);
    }
    
    public void takeDamage(int amount) {
        health -= amount;
    }
    
    public double getDistanceTo(Entity other) {
        double dx = x - other.getX();
        double dy = y - other.getY();
        return Math.sqrt(dx * dx + dy * dy);
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public double getLookAngle() { return lookAngle; }
    public float getFocusRange() { return focusRange; }
}

class Enemy extends Entity {
    private int level;
    private int health, maxHealth;
    private double speed;
    private Color color;
    private boolean isAttacking;
    private int attackTimer;
    private int attackWindup;
    private int criticalWindowStart;
    private int criticalWindowEnd;
    private boolean isStunned;
    private int stunTimer;
    
    public Enemy(int x, int y, int level) {
        super(x, y);
        this.level = level;
        maxHealth = 2 + level;
        health = maxHealth;
        speed = 1.5 + level * 0.3;
        
        if (level == 1) {
            color = new Color(180, 80, 80);
        } else if (level == 2) {
            color = new Color(180, 140, 60);
        } else {
            color = new Color(160, 60, 160);
        }
        
        isAttacking = false;
        attackTimer = 0;
        attackWindup = 60 + level * 20;
        criticalWindowStart = attackWindup - 20;
        criticalWindowEnd = attackWindup - 5;
        isStunned = false;
        stunTimer = 0;
    }
    
    public void update(Player player) {
        if (isStunned) {
            stunTimer--;
            if (stunTimer <= 0) {
                isStunned = false;
            }
            return;
        }
        
        double dx = player.getX() - x;
        double dy = player.getY() - y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        if (distance > 60) {
            x += (dx / distance) * speed;
            y += (dy / distance) * speed;
        } else if (!isAttacking) {
            isAttacking = true;
            attackTimer = 0;
        }
        
        if (isAttacking) {
            attackTimer++;
            if (attackTimer >= attackWindup + 10) {
                isAttacking = false;
                attackTimer = 0;
            }
        }
    }
    
    public boolean isInCriticalWindow() {
        return isAttacking && attackTimer >= criticalWindowStart && attackTimer <= criticalWindowEnd;
    }
    
    public double getAttackProgress() {
        if (!isAttacking) return 0;
        return (double)attackTimer / attackWindup;
    }
    
    public void interruptAttack() {
        isAttacking = false;
        attackTimer = 0;
    }
    
    public void resetAttack() {
        isAttacking = false;
        attackTimer = 0;
    }
    
    public void kill() {
        health = 0;
    }
    
    public void takeDamage(int amount) {
        health -= amount;
    }
    
    public boolean isDead() {
        return health <= 0;
    }
    
    public void setStunned(boolean stunned) {
        isStunned = stunned;
        if (stunned) {
            stunTimer = 180;
        }
    }
    
    public int getLevel() { return level; }
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public Color getColor() { return color; }
    public boolean isAttacking() { return isAttacking; }
    public boolean isStunned() { return isStunned; }
    public int getAttackRange() { return 80 + level * 10; }
}

class Entity {
    protected int x, y;
    
    public Entity(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
}

class Particle {
    private int x, y;
    private int vx, vy;
    private Color color;
    private int life;
    private int maxLife;
    
    public Particle(int x, int y, int vx, int vy, Color color, int life) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.color = color;
        this.life = life;
        this.maxLife = life;
    }
    
    public void update() {
        x += vx;
        y += vy;
        vx *= 0.98;
        vy *= 0.98;
        life--;
    }
    
    public boolean isDead() {
        return life <= 0;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public Color getColor() { return color; }
    public int getLife() { return life; }
    public int getMaxLife() { return maxLife; }
}
