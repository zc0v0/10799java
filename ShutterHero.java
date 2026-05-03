import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class ShutterHero extends JFrame {
    public static final int WIDTH = 1200;
    public static final int HEIGHT = 700;
    
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private MenuPanel menuPanel;
    private GamePanel gamePanel;
    private GameOverPanel gameOverPanel;
    private int finalScore;
    private int finalWave;
    
    public ShutterHero() {
        setTitle("快门超人 - Shutter Hero");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        menuPanel = new MenuPanel(this);
        gamePanel = new GamePanel(this);
        gameOverPanel = new GameOverPanel(this);
        
        mainPanel.add(menuPanel, "MENU");
        mainPanel.add(gamePanel, "GAME");
        mainPanel.add(gameOverPanel, "GAMEOVER");
        
        add(mainPanel);
        cardLayout.show(mainPanel, "MENU");
        
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    public void showMenu() {
        cardLayout.show(mainPanel, "MENU");
        gamePanel.stopGame();
    }
    
    public void startGame() {
        cardLayout.show(mainPanel, "GAME");
        gamePanel.startGame();
    }
    
    public void showGameOver(int score, int wave) {
        finalScore = score;
        finalWave = wave;
        gameOverPanel.setScore(score, wave);
        cardLayout.show(mainPanel, "GAMEOVER");
        gamePanel.stopGame();
    }
    
    public static Font getChineseFont(int style, int size) {
        Font font = new Font("Microsoft YaHei", style, size);
        if (font.canDisplay('中')) {
            return font;
        }
        font = new Font("SimHei", style, size);
        if (font.canDisplay('中')) {
            return font;
        }
        font = new Font("Dialog", style, size);
        return font;
    }
    
    public static void main(String[] args) {
        try {
            System.setProperty("file.encoding", "UTF-8");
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

class MenuPanel extends JPanel {
    private ShutterHero mainFrame;
    private JButton startButton;
    private JButton helpButton;
    private JButton exitButton;
    private JLabel titleLabel;
    private JLabel subtitleLabel;
    private JTextArea helpArea;
    private boolean showHelp;
    
    public MenuPanel(ShutterHero frame) {
        this.mainFrame = frame;
        this.showHelp = false;
        setLayout(null);
        setBackground(new Color(20, 20, 35));
        
        initializeComponents();
    }
    
    private void initializeComponents() {
        titleLabel = new JLabel("快门超人");
        titleLabel.setFont(ShutterHero.getChineseFont(Font.BOLD, 72));
        titleLabel.setForeground(new Color(100, 180, 255));
        titleLabel.setBounds(400, 100, 400, 100);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel);
        
        subtitleLabel = new JLabel("Shutter Hero");
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 28));
        subtitleLabel.setForeground(new Color(150, 200, 255));
        subtitleLabel.setBounds(450, 190, 300, 50);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(subtitleLabel);
        
        startButton = createStyledButton("开始游戏", 450, 320, 300, 60);
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainFrame.startGame();
            }
        });
        
        helpButton = createStyledButton("游戏说明", 450, 400, 300, 60);
        helpButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleHelp();
            }
        });
        
        exitButton = createStyledButton("退出游戏", 450, 480, 300, 60);
        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        
        helpArea = new JTextArea();
        helpArea.setFont(ShutterHero.getChineseFont(Font.PLAIN, 16));
        helpArea.setForeground(Color.WHITE);
        helpArea.setBackground(new Color(30, 30, 50));
        helpArea.setEditable(false);
        helpArea.setLineWrap(true);
        helpArea.setWrapStyleWord(true);
        helpArea.setBounds(50, 280, 1100, 400);
        helpArea.setBorder(new EmptyBorder(20, 20, 20, 20));
        helpArea.setText(getHelpText());
        helpArea.setVisible(false);
        add(helpArea);
    }
    
    private JButton createStyledButton(String text, int x, int y, int width, int height) {
        JButton button = new JButton(text);
        button.setFont(ShutterHero.getChineseFont(Font.BOLD, 24));
        button.setBounds(x, y, width, height);
        button.setBackground(new Color(60, 100, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(80, 130, 220));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(60, 100, 180));
            }
        });
        
        add(button);
        return button;
    }
    
    private void toggleHelp() {
        showHelp = !showHelp;
        helpArea.setVisible(showHelp);
        startButton.setVisible(!showHelp);
        exitButton.setVisible(!showHelp);
        
        if (showHelp) {
            helpButton.setText("返回菜单");
        } else {
            helpButton.setText("游戏说明");
            helpButton.setBounds(450, 400, 300, 60);
        }
        
        repaint();
    }
    
    private String getHelpText() {
        return "【游戏说明】\n\n" +
               "你是快门超人，一位可以借助相机使用能力的超级英雄！\n\n" +
               "【核心玩法】\n" +
               "● 快门攻击：按住鼠标左键聚焦，松开时释放快门攻击\n" +
               "● 景深秒杀：当敌人处于红色闪烁的攻击临界点时，对准敌人释放快门可直接秒杀！\n" +
               "● 焦距判定：攻击范围是你面前30度扇形区域，焦距越远攻击范围越大\n\n" +
               "【操作方式】\n" +
               "WASD / 方向键  -  移动角色\n" +
               "鼠标左键        -  按住聚焦，松开攻击\n" +
               "鼠标移动        -  瞄准方向\n" +
               "空格键          -  释放过曝奥义（需100%能量）\n\n" +
               "【战斗技巧】\n" +
               "1. 敌人靠近你时会开始蓄力攻击，注意观察攻击范围圈\n" +
               "2. 当外圈变成红色快速闪烁时，就是攻击的最佳时机！\n" +
               "3. 完美闪避：在敌人攻击临界点保持聚焦，可中断敌人并积累闪光灯能量\n" +
               "4. 过曝奥义：全屏致盲，眩晕所有敌人并造成伤害\n\n" +
               "【提示】\n" +
               "普通击杀：100分 × 敌人等级\n" +
               "景深秒杀：200分 × 敌人等级\n" +
               "完美闪避：+20% 闪光灯能量";
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        g2d.setColor(new Color(40, 40, 70));
        for (int i = 0; i < ShutterHero.WIDTH; i += 50) {
            g2d.drawLine(i, 0, i, ShutterHero.HEIGHT);
        }
        for (int i = 0; i < ShutterHero.HEIGHT; i += 50) {
            g2d.drawLine(0, i, ShutterHero.WIDTH, i);
        }
        
        float vignetteIntensity = 0.4f;
        RadialGradientPaint rgp = new RadialGradientPaint(
            ShutterHero.WIDTH / 2, ShutterHero.HEIGHT / 2,
            Math.max(ShutterHero.WIDTH, ShutterHero.HEIGHT) / 2,
            new float[]{0.0f, 0.6f, 1.0f},
            new Color[]{
                new Color(0, 0, 0, 0),
                new Color(0, 0, 0, (int)(vignetteIntensity * 0.5 * 255)),
                new Color(0, 0, 0, (int)(vignetteIntensity * 255))
            }
        );
        g2d.setPaint(rgp);
        g2d.fillRect(0, 0, ShutterHero.WIDTH, ShutterHero.HEIGHT);
    }
}

class GameOverPanel extends JPanel {
    private ShutterHero mainFrame;
    private JLabel titleLabel;
    private JLabel scoreLabel;
    private JLabel waveLabel;
    private JButton restartButton;
    private JButton menuButton;
    private JButton exitButton;
    private int currentScore;
    private int currentWave;
    
    public GameOverPanel(ShutterHero frame) {
        this.mainFrame = frame;
        setLayout(null);
        setBackground(new Color(25, 25, 40));
        
        initializeComponents();
    }
    
    private void initializeComponents() {
        titleLabel = new JLabel("游戏结束");
        titleLabel.setFont(ShutterHero.getChineseFont(Font.BOLD, 60));
        titleLabel.setForeground(new Color(220, 80, 80));
        titleLabel.setBounds(400, 120, 400, 80);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel);
        
        scoreLabel = new JLabel("最终分数: 0");
        scoreLabel.setFont(ShutterHero.getChineseFont(Font.BOLD, 36));
        scoreLabel.setForeground(new Color(255, 220, 100));
        scoreLabel.setBounds(350, 250, 500, 50);
        scoreLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(scoreLabel);
        
        waveLabel = new JLabel("到达波次: 1");
        waveLabel.setFont(ShutterHero.getChineseFont(Font.BOLD, 28));
        waveLabel.setForeground(new Color(150, 220, 255));
        waveLabel.setBounds(400, 310, 400, 40);
        waveLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(waveLabel);
        
        restartButton = createStyledButton("再来一局", 450, 400, 300, 60);
        restartButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainFrame.startGame();
            }
        });
        
        menuButton = createStyledButton("返回主菜单", 450, 480, 300, 60);
        menuButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainFrame.showMenu();
            }
        });
        
        exitButton = createStyledButton("退出游戏", 450, 560, 300, 60);
        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
    }
    
    private JButton createStyledButton(String text, int x, int y, int width, int height) {
        JButton button = new JButton(text);
        button.setFont(ShutterHero.getChineseFont(Font.BOLD, 22));
        button.setBounds(x, y, width, height);
        button.setBackground(new Color(60, 100, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(80, 130, 220));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(60, 100, 180));
            }
        });
        
        add(button);
        return button;
    }
    
    public void setScore(int score, int wave) {
        currentScore = score;
        currentWave = wave;
        scoreLabel.setText("最终分数: " + score);
        waveLabel.setText("到达波次: " + wave);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        g2d.setColor(new Color(50, 50, 80));
        for (int i = 0; i < ShutterHero.WIDTH; i += 50) {
            g2d.drawLine(i, 0, i, ShutterHero.HEIGHT);
        }
        for (int i = 0; i < ShutterHero.HEIGHT; i += 50) {
            g2d.drawLine(0, i, ShutterHero.WIDTH, i);
        }
        
        float vignetteIntensity = 0.5f;
        RadialGradientPaint rgp = new RadialGradientPaint(
            ShutterHero.WIDTH / 2, ShutterHero.HEIGHT / 2,
            Math.max(ShutterHero.WIDTH, ShutterHero.HEIGHT) / 2,
            new float[]{0.0f, 0.6f, 1.0f},
            new Color[]{
                new Color(0, 0, 0, 0),
                new Color(0, 0, 0, (int)(vignetteIntensity * 0.5 * 255)),
                new Color(0, 0, 0, (int)(vignetteIntensity * 255))
            }
        );
        g2d.setPaint(rgp);
        g2d.fillRect(0, 0, ShutterHero.WIDTH, ShutterHero.HEIGHT);
    }
}

class GamePanel extends JPanel implements KeyListener, MouseListener, MouseMotionListener {
    private ShutterHero mainFrame;
    private Timer gameTimer;
    private boolean isRunning;
    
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
    private float focusIntensity;
    private boolean isPerfectDodge;
    private boolean wasFocusing;
    
    private Color backgroundColor;
    private float vignetteIntensity;
    private float bloomEffect;
    
    public GamePanel(ShutterHero frame) {
        this.mainFrame = frame;
        setPreferredSize(new Dimension(ShutterHero.WIDTH, ShutterHero.HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        setDoubleBuffered(true);
        
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        
        keys = new boolean[256];
        mousePos = new Point(ShutterHero.WIDTH / 2, ShutterHero.HEIGHT / 2);
        isRunning = false;
    }
    
    public void startGame() {
        initializeGame();
        isRunning = true;
        requestFocusInWindow();
        
        if (gameTimer != null && gameTimer.isRunning()) {
            gameTimer.stop();
        }
        
        gameTimer = new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isRunning) {
                    update();
                    repaint();
                }
            }
        });
        gameTimer.start();
    }
    
    public void stopGame() {
        isRunning = false;
        if (gameTimer != null) {
            gameTimer.stop();
        }
    }
    
    private void initializeGame() {
        player = new Player(ShutterHero.WIDTH / 2, ShutterHero.HEIGHT / 2);
        enemies = new ArrayList<>();
        particles = new ArrayList<>();
        random = new Random();
        
        score = 0;
        wave = 1;
        flashCharge = 0;
        isOverexposed = false;
        overexposureTimer = 0;
        isMousePressed = false;
        focusIntensity = 0f;
        isPerfectDodge = false;
        wasFocusing = false;
        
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
                case 0: x = random.nextInt(ShutterHero.WIDTH); y = -50; break;
                case 1: x = ShutterHero.WIDTH + 50; y = random.nextInt(ShutterHero.HEIGHT); break;
                case 2: x = random.nextInt(ShutterHero.WIDTH); y = ShutterHero.HEIGHT + 50; break;
                default: x = -50; y = random.nextInt(ShutterHero.HEIGHT); break;
            }
            
            enemies.add(new Enemy(x, y, Math.min(waveNumber, 5)));
        }
    }
    
    public void update() {
        if (!isRunning) return;
        
        if (!isOverexposed) {
            updatePlayer();
            updateEnemies();
            checkCollisions();
            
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
        
        wasFocusing = focusIntensity > 0.3f;
        
        if (isMousePressed) {
            focusIntensity = Math.min(1.0f, focusIntensity + 0.03f);
        } else {
            if (wasFocusing && focusIntensity > 0.3f) {
                performShutterAttack();
            }
            focusIntensity = Math.max(0f, focusIntensity - 0.08f);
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
                
                if (enemy.isInCriticalWindow()) {
                    if (focusIntensity > 0.2f) {
                        isPerfectDodge = true;
                        flashCharge = Math.min(100, flashCharge + 25);
                        createFlashEffect(player.getX(), player.getY());
                        enemy.interruptAttack();
                    }
                }
                
                if (enemy.isAttackJustHit() && !isPerfectDodge) {
                    if (distance < enemy.getAttackRange()) {
                        player.takeDamage(1);
                        createHitEffect(player.getX(), player.getY());
                        enemy.markAttacked();
                        
                        if (player.getHealth() <= 0) {
                            mainFrame.showGameOver(score, wave);
                            return;
                        }
                    } else {
                        enemy.markAttacked();
                    }
                }
            }
            isPerfectDodge = false;
        }
    }
    
    private void performShutterAttack() {
        if (focusIntensity < 0.2f) return;
        
        createShutterEffect();
        
        float focusRange = player.getFocusRange() * focusIntensity;
        float attackAngle = player.getAttackAngle();
        boolean killedAny = false;
        int killCount = 0;
        
        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);
            double distance = player.getDistanceTo(enemy);
            if (distance > focusRange) continue;
            
            double angleToEnemy = Math.atan2(
                enemy.getY() - player.getY(),
                enemy.getX() - player.getX()
            );
            double angleDiff = Math.abs(angleToEnemy - player.getLookAngle());
            if (angleDiff > Math.PI) angleDiff = 2 * Math.PI - angleDiff;
            
            if (angleDiff < attackAngle / 2) {
                if (enemy.isInCriticalWindow()) {
                    enemy.kill();
                    score += 200 * enemy.getLevel();
                    createFocusKillEffect(enemy.getX(), enemy.getY());
                    killedAny = true;
                    killCount++;
                    player.heal(2);
                } else {
                    enemy.takeDamage(1);
                    createHitEffect(enemy.getX(), enemy.getY());
                    if (enemy.isDead()) {
                        createDeathParticles(enemy.getX(), enemy.getY(), enemy.getColor());
                        score += 100 * enemy.getLevel();
                        killCount++;
                        player.heal(1);
                    }
                }
            }
        }
        
        if (killCount > 0) {
            flashCharge = Math.min(100, flashCharge + killCount * 5);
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
            double angle = player.getLookAngle() + (random.nextDouble() - 0.5) * 0.8;
            double speed = 5 + random.nextDouble() * 8;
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
            int x = random.nextInt(ShutterHero.WIDTH);
            int y = random.nextInt(ShutterHero.HEIGHT);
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
        g2d.fillRect(0, 0, ShutterHero.WIDTH, ShutterHero.HEIGHT);
        
        g2d.setColor(new Color(40, 40, 60));
        for (int i = 0; i < ShutterHero.WIDTH; i += 50) {
            g2d.drawLine(i, 0, i, ShutterHero.HEIGHT);
        }
        for (int i = 0; i < ShutterHero.HEIGHT; i += 50) {
            g2d.drawLine(0, i, ShutterHero.WIDTH, i);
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
                    float flashAlpha = 0.5f + (float)Math.sin(System.currentTimeMillis() / 50) * 0.5f;
                    g2d.setColor(new Color(255, 50, 50, (int)(flashAlpha * 255)));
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
            
            double halfAngle = player.getAttackAngle() / 2;
            double leftAngle = lookAngle - halfAngle;
            double rightAngle = lookAngle + halfAngle;
            int leftX = x + (int)(Math.cos(leftAngle) * range);
            int leftY = y + (int)(Math.sin(leftAngle) * range);
            int rightX = x + (int)(Math.cos(rightAngle) * range);
            int rightY = y + (int)(Math.sin(rightAngle) * range);
            
            g2d.drawLine(x, y, leftX, leftY);
            g2d.drawLine(x, y, rightX, rightY);
            g2d.drawArc(x - (int)range, y - (int)range, (int)range*2, (int)range*2,
                (int)(-rightAngle * 180 / Math.PI), (int)(player.getAttackAngle() * 180 / Math.PI));
            
            g2d.setFont(ShutterHero.getChineseFont(Font.BOLD, 18));
            g2d.setColor(new Color(100, 200, 255, 200));
            String focusText = String.format("聚焦: %.0f%%", focusIntensity * 100);
            g2d.drawString(focusText, x - 40, y - 35);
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
        g2d.setFont(ShutterHero.getChineseFont(Font.BOLD, 14));
        g2d.drawString("生命: " + player.getHealth() + "/" + player.getMaxHealth(), 30, 38);
        
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(20, 55, 200, 25);
        g2d.setColor(new Color(255, 220, 50));
        g2d.fillRect(20, 55, (int)(200 * (double)flashCharge / 100), 25);
        g2d.setColor(Color.WHITE);
        g2d.drawString("闪光灯: " + flashCharge + "%", 30, 73);
        
        if (flashCharge >= 100) {
            g2d.setColor(Color.YELLOW);
            g2d.setFont(ShutterHero.getChineseFont(Font.BOLD, 16));
            float flash = 0.5f + (float)Math.sin(System.currentTimeMillis() / 100) * 0.5f;
            g2d.setColor(new Color(1f, 1f, 0f, flash));
            g2d.drawString("按 SPACE 释放过曝奥义!", 20, 110);
        }
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(ShutterHero.getChineseFont(Font.BOLD, 24));
        g2d.drawString("分数: " + score, ShutterHero.WIDTH - 220, 45);
        g2d.drawString("波次: " + wave, ShutterHero.WIDTH - 220, 80);
        
        g2d.setFont(ShutterHero.getChineseFont(Font.PLAIN, 14));
        g2d.setColor(new Color(200, 200, 200));
        g2d.drawString("WASD/方向键: 移动", 20, ShutterHero.HEIGHT - 60);
        g2d.drawString("鼠标左键: 按住聚焦，松开攻击", 20, ShutterHero.HEIGHT - 40);
        g2d.drawString("SPACE: 过曝奥义", 20, ShutterHero.HEIGHT - 20);
        g2d.drawString("敌人红圈闪烁时攻击可秒杀!", ShutterHero.WIDTH - 260, ShutterHero.HEIGHT - 40);
        g2d.drawString("聚焦时闪避可积累闪光灯!", ShutterHero.WIDTH - 260, ShutterHero.HEIGHT - 20);
        
        g2d.setFont(ShutterHero.getChineseFont(Font.PLAIN, 12));
        g2d.setColor(new Color(150, 150, 150));
        g2d.drawString("ESC: 返回主菜单", ShutterHero.WIDTH / 2 - 70, 30);
    }
    
    private void drawOverexposure(Graphics2D g2d) {
        float intensity = (float)Math.sin((double)overexposureTimer / 180 * Math.PI) * 0.7f;
        g2d.setColor(new Color(1.0f, 1.0f, 1.0f, intensity));
        g2d.fillRect(0, 0, ShutterHero.WIDTH, ShutterHero.HEIGHT);
        
        g2d.setColor(new Color(1.0f, 1.0f, 0.8f, intensity * 0.5f));
        g2d.setStroke(new BasicStroke(5));
        for (int i = 0; i < 8; i++) {
            double angle = (double)i / 8 * Math.PI * 2 + (double)(180 - overexposureTimer) / 180 * Math.PI;
            int x1 = ShutterHero.WIDTH / 2 + (int)(Math.cos(angle) * 100);
            int y1 = ShutterHero.HEIGHT / 2 + (int)(Math.sin(angle) * 100);
            int x2 = ShutterHero.WIDTH / 2 + (int)(Math.cos(angle) * (600 + (180 - overexposureTimer) * 3));
            int y2 = ShutterHero.HEIGHT / 2 + (int)(Math.sin(angle) * (600 + (180 - overexposureTimer) * 3));
            g2d.drawLine(x1, y1, x2, y2);
        }
    }
    
    private void drawVignette(Graphics2D g2d) {
        float intensity = vignetteIntensity;
        RadialGradientPaint rgp = new RadialGradientPaint(
            ShutterHero.WIDTH / 2, ShutterHero.HEIGHT / 2,
            Math.max(ShutterHero.WIDTH, ShutterHero.HEIGHT) / 2,
            new float[]{0.0f, 0.7f, 1.0f},
            new Color[]{
                new Color(0, 0, 0, 0),
                new Color(0, 0, 0, (int)(intensity * 0.5 * 255)),
                new Color(0, 0, 0, (int)(intensity * 255))
            }
        );
        g2d.setPaint(rgp);
        g2d.fillRect(0, 0, ShutterHero.WIDTH, ShutterHero.HEIGHT);
        
        if (bloomEffect > 0.01f) {
            g2d.setColor(new Color(1.0f, 1.0f, 1.0f, bloomEffect * 0.3f));
            g2d.fillRect(0, 0, ShutterHero.WIDTH, ShutterHero.HEIGHT);
        }
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        keys[e.getKeyCode()] = true;
        
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            triggerOverexposure();
        }
        
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            mainFrame.showMenu();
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
    private float attackAngle;
    private final int speed = 5;
    
    public Player(int startX, int startY) {
        x = startX;
        y = startY;
        health = 8;
        maxHealth = 8;
        lookAngle = 0;
        focusRange = 400;
        attackAngle = (float)Math.PI / 3;
    }
    
    public void move(int dx, int dy) {
        x += dx * speed;
        y += dy * speed;
        
        x = Math.max(30, Math.min(ShutterHero.WIDTH - 30, x));
        y = Math.max(30, Math.min(ShutterHero.HEIGHT - 30, y));
    }
    
    public void lookAt(int targetX, int targetY) {
        lookAngle = Math.atan2(targetY - y, targetX - x);
    }
    
    public void takeDamage(int amount) {
        health -= amount;
    }
    
    public void heal(int amount) {
        health = Math.min(maxHealth, health + amount);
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
    public float getAttackAngle() { return attackAngle; }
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
    private boolean hasAttacked;
    
    public Enemy(int x, int y, int level) {
        super(x, y);
        this.level = level;
        maxHealth = 2 + level;
        health = maxHealth;
        speed = 0.8 + level * 0.2;
        
        if (level == 1) {
            color = new Color(180, 80, 80);
        } else if (level == 2) {
            color = new Color(180, 140, 60);
        } else if (level == 3) {
            color = new Color(160, 60, 160);
        } else if (level == 4) {
            color = new Color(60, 160, 120);
        } else {
            color = new Color(200, 80, 120);
        }
        
        isAttacking = false;
        attackTimer = 0;
        attackWindup = 100 + level * 20;
        criticalWindowStart = attackWindup - 40;
        criticalWindowEnd = attackWindup - 5;
        isStunned = false;
        stunTimer = 0;
        hasAttacked = false;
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
            hasAttacked = false;
        }
        
        if (isAttacking) {
            attackTimer++;
            if (attackTimer >= attackWindup + 20) {
                isAttacking = false;
                attackTimer = 0;
                hasAttacked = false;
            }
        }
    }
    
    public boolean isAttackJustHit() {
        return isAttacking && attackTimer == attackWindup && !hasAttacked;
    }
    
    public void markAttacked() {
        hasAttacked = true;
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
    public int getAttackRange() { return 70 + level * 5; }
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
        vx *= 0.97;
        vy *= 0.97;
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
