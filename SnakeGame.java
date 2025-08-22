import javax.swing.*; //for JFrame, JPanel
import java.awt.*;  //for Graphics 
import java.awt.event.*;  //for keyboard input and timer 
public class SnakeGame {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Snake Xenzia"); // create a window title
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); //allows the program to close if the window is closed
        frame.setResizable(false); //keeping the window size fixed

        GamePanel panel = new GamePanel(); //making a custom panel where game happens
        frame.add(panel); // Add panel to frame
        frame.pack(); //Resize frame to fit panel's preferred size
        frame.setLocationRelativeTo(null); //Center the window on screen 
        frame.setVisible(true); //this allows the window to be displayed
    }
}

class GamePanel extends JPanel implements ActionListener,KeyListener{
    //setting the final size pf the basic premises 
    static final int screem_width = 600; //width of window
    static final int screen_height = 600; //height of window
    static final int unit_size = 25; // size of one square of the grid in the window 
    static final int game_units = (screem_width *screen_height)/(unit_size * unit_size);
    static final int DELAY = 200; //speed of the game(milliseconds per move)

    // Body coordinates for the Snake(Nagini)
    final int x[] = new int[game_units];
    final int y[] = new int[game_units];
    int bodyParts = 1;
    int DiamondEaten ; //score
    int diamondX; // diamond's X coordinate
    int diamondY; // diamond's Y coordinate

    char direction = 'R'; //snake starts moving right 
    boolean running = false;
    Timer timer; //controls the game loop 

    //Constructor
    GamePanel(){
        this.setPreferredSize(new Dimension(screem_width, screen_height));
        this.setBackground(Color.PINK); // background colour
        this.setFocusable(true); // allows the panel to take input 
        this.addKeyListener(this); // listen for keyboard input
        startGame();
    }
    //startGame method
    public void startGame(){
        newDiamond(); // genertates the first Diamond to get the game started
        running = true;
        timer = new javax.swing.Timer(DELAY, this); // timer calls actionPerformed every DELAY ms
        timer.start();
    }
    //Gui components handling method
    public void paintComponent(Graphics g) {
        super.paintComponent(g); // clears the screen
        draw(g);
    }
    public void draw(Graphics g){
        if(running){
            //draw Diamond
            g.setColor(Color.BLUE);
            g.fillOval(diamondX,diamondY,unit_size,unit_size);

            //Draw snake
            for(int i = 0; i< bodyParts; i++){
                if(i == 0){
                    //head
                    g.setColor(Color.GREEN);
                    g.fillRect(x[i], y[i], unit_size,unit_size);
                } else {
                    g.setColor(new Color( (i*15)%255, 180, (i*25)%255 )); 
                    g.fillRect(x[i], y[i], unit_size, unit_size);
                }
            }
            //Making the Score storing corner
            g.setColor(Color.BLACK);
            g.setFont(new Font("Ink Free", Font.BOLD,25));
            g.drawString("Score: "+ DiamondEaten , 10, 25);
        } else{
            gameOver(g);
        }
    }
    // making a new diamond method 
    public void newDiamond() {
        diamondX = (int)(Math.random() * (screem_width/unit_size)) * unit_size;
        diamondY = (int)(Math.random() * (screen_height/unit_size)) * unit_size;
    }
    
    public void move(){
        for(int i = bodyParts; i>0; i--){
            x[i] = x[i-1];
            y[i] = y[i-1];
        }
        // move head
        switch(direction){
            case 'U': y[0] = y[0] - unit_size; break;
            case 'D': y[0] = y[0] + unit_size; break;
            case 'L': x[0] = x[0] - unit_size; break;
            case 'R': x[0] = x[0] + unit_size; break;
        }
    }
    public void checkDiamond() {
        if (x[0] == diamondX && y[0] == diamondY) {
            bodyParts++;
            DiamondEaten++;
            newDiamond();

            //increasing the speed of snake every 5 poinnts
            if(DiamondEaten%5==0){
                int newDelay = Math.max(50, timer.getDelay() -20);
                timer.setDelay(newDelay);
            }
        }
    }
    public void checkCollisions() {
        // Check if head collides with body
        for (int i = bodyParts; i > 0; i--) {
            if ((x[0] == x[i]) && (y[0] == y[i])) {
                running = false;
            }
        }
        //check if head touches the boundary
        if (x[0] < 0 || x[0] >= screem_width || y[0] < 0 || y[0] >= screen_height) {
            running = false;
        }

        if (!running) {
            timer.stop();
        }
    }
    public void gameOver(Graphics g) {
    // Score (centered at top)
    g.setColor(Color.red);
    Font scoreFont = new Font("Ink Free", Font.BOLD, 40);
    g.setFont(scoreFont);
    FontMetrics metrics1 = getFontMetrics(scoreFont);
    g.drawString("Score: " + DiamondEaten,
        (screem_width - metrics1.stringWidth("Score: " + DiamondEaten)) / 2,
        g.getFont().getSize()
    );

    // Game over message (centered in middle)
    g.setColor(Color.red);
    Font gameOverFont = new Font("Ink Free", Font.BOLD, 75);
    g.setFont(gameOverFont);
    FontMetrics metrics2 = getFontMetrics(gameOverFont);
    g.drawString("what a Noob",
        (screem_width - metrics2.stringWidth("what a Noob")) / 2,
        screen_height / 2
    );
    }
    @Override
    public void actionPerformed(ActionEvent e){
        if(running){
            move();
            checkDiamond();
            checkCollisions();
        }
        repaint(); //calls the paint component again
    }
    @Override
    public void keyPressed(KeyEvent e){
        switch(e.getKeyCode()){
            case KeyEvent.VK_LEFT:
                if (direction != 'R') direction = 'L';
                break;
            case KeyEvent.VK_RIGHT:
                if (direction != 'L') direction = 'R';
                break;
            case KeyEvent.VK_UP:
                if (direction != 'D') direction = 'U';
                break;
            case KeyEvent.VK_DOWN:
                if (direction != 'U') direction = 'D';
                break;
        }
    }
    @Override public void keyReleased(KeyEvent e){}
    @Override public void keyTyped(KeyEvent e){}
}
