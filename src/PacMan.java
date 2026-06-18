import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import java.util.HashSet;
import javax.swing.*;


public class PacMan extends JPanel implements ActionListener,KeyListener {

    
    private final  int row=21;
    private final int column=22;
    private final int squareSize=32;
    private final int boardHeight=row*squareSize;
    private final int boardWidth=column*squareSize;

    //square wall image
    private Image wallImage;
    //Ghost image
    private Image blueGhost;
    private Image whiteGhost;
    private Image foode;
    //Pacman Image
    private Image upImage;
    private Image downImage;
    private Image leftImage;
    private Image rightImage;

    class Block {
        int X;
        int Y;
        int height;
        int width;
        Image image;

        int startX;
        int startY;
        char direction='U';
        char nextDirections='U';
        int velocityX=0;
        int velocityY=0;

        Block(int X,int Y,Image i, int w, int h ){
            this.X=X;
            this.Y=Y;
            image=i;
            height=h;
            width=w;
            startX=X;
            startY=Y;
        }

        void updateDirection(char dir){
            this.nextDirections=dir;

            if(this.image==blueGhost||this.image==whiteGhost){
                this.direction=dir;
                updateVelocity();
            }
        }

        void applyNextDirections(){
            if(this.image==blueGhost||this.image==whiteGhost){
                return;
            }
            if(this.direction==this.nextDirections){
                return;
            }
                
            
            char prevDirection=this.direction;
            this.direction=this.nextDirections;
            updateVelocity();
            this.X+=this.velocityX;
            this.Y+=this.velocityY;

            boolean collided=false;
            for(Block wall:walls){
                if(collision(this,wall)){
                    collided=true;
                    break;
                }
            }

            if(collided){
                this.X-=this.velocityX;
                this.Y-=this.velocityY;
                this.direction=prevDirection;
                updateVelocity();

            }
            else {
                this.X-=this.velocityX;
                this.Y-=this.velocityY;
            }

            if(this.direction=='U'){
                this.image=upImage;

            }
            else if(this.direction=='D'){
                this.image=downImage;
                
            }
            else if(this.direction=='L'){
                this.image=leftImage;
                
            }
            else if(this.direction=='R'){
                this.image=rightImage;
                
            }
        }
        void updateVelocity(){

            if(this.direction=='U'){
                this.velocityX=0;
                this.velocityY=-squareSize/4;
            }
            else if(this.direction=='D'){
                this.velocityX=0;
                this.velocityY=squareSize/4;
            }
            else if(this.direction=='L'){
                this.velocityX=-squareSize/4;
                this.velocityY=0;
            }
            else if(this.direction=='R'){
                this.velocityX=squareSize/4;
                this.velocityY=0;
            }

            
        }
        void reset(){
            this.X=this.startX;
            this.Y=this.startY;
        }

    }
    HashSet<Block> walls;
    HashSet<Block> foods;
    HashSet<Block> ghosts;
    HashSet<Block> Skip;
    Block pacMan;

    Timer gameLoop;
    char[] directions= {'U','D','L','R'};
    Random random=new Random();

    //game information
    int score=0;
    int lives=3;
    boolean gameOver=false;

    //X = walls, O= skip, P= pacman,
    //' '=food, Ghost: w=Whitw,b=Blue

    private String[] squireMap={
        "XXXXXXXXXOOXXXXXXXXXXX",
        "X       XXOX         X",
        "X XXX X  XXX XXX X X X",
        "X X   X      X   X X X",
        "X XXX X XXXX XX XX   X",
        "X   X         X  X XXX",
        "XXX   XXXX  X XX     X",
        "X XXX       X    XXX X",
        "X     XXX   X XX   X X",
        "X  X XX   XXXB   X   X",
        "X XX         WXXX XX X",
        "X  X X X XXX         X",
        "X XX   X X X XX XXXX X",
        "X X    X X         X X",
        "X   XX   X X X X     X",
        "XXX XX X     X  X XX X",
        "X        XX XX X   X X",
        "X  XX  X p      XX X X",
        "X X XX X XX XXX      X",
        "X           XOX XX X X",
        "XXXXXXXXXXXXXOXXXXXXXX"
    };

    
    public void loadMap(){
        walls=new HashSet<Block>();
        foods=new HashSet<Block>();
        ghosts=new HashSet<Block>();
        Skip=new HashSet<Block>();

        for(int r=0;r<row;r++){
            for(int c=0;c<column;c++){
                String row=squireMap[r];
                char tileMapChar=row.charAt(c);

                int x=c*squareSize;
                int y=r*squareSize;

                if(tileMapChar=='X'){
                    Block wall=new Block(x, y, wallImage, squareSize, squareSize);
                    walls.add(wall);
                }
                else if(tileMapChar=='B'){
                    Block ghost=new Block(x, y, blueGhost, squareSize, squareSize);
                    ghosts.add(ghost);
                }
                else if(tileMapChar=='W'){
                    Block ghost=new Block(x, y, whiteGhost, squareSize, squareSize);
                    ghosts.add(ghost);
                }else if(tileMapChar=='p'){
                    pacMan=new Block(x, y, leftImage, squareSize, squareSize);   
                }
                else if(tileMapChar==' '){
                    Block food=new Block(x+12, y+12,foode , 6, 6);
                    foods.add(food);
                }
                
            }
        }
    }


    PacMan(){ // Constructor
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.DARK_GRAY);
        addKeyListener(this);
        setFocusable(true);

        //load images
        wallImage =new ImageIcon(getClass().getResource("./Square.png")).getImage();
        blueGhost =new ImageIcon(getClass().getResource("./blueGhost.png")).getImage();
        whiteGhost =new ImageIcon(getClass().getResource("./WhiteGhost.png")).getImage();
        foode =new ImageIcon(getClass().getResource("./food.png")).getImage();

        upImage =new ImageIcon(getClass().getResource("./pacmanUp.png")).getImage();
        downImage =new ImageIcon(getClass().getResource("./pacmanDown.png")).getImage();
        leftImage =new ImageIcon(getClass().getResource("./pacmanLeft.png")).getImage();
        rightImage =new ImageIcon(getClass().getResource("./pacManRight.png")).getImage();

        loadMap();// Loading loadMap() Method

        for(Block ghost:ghosts){
            char newDirection=directions[random.nextInt(4)];
            ghost.updateDirection(newDirection);
        }

        //how long it takes to start timer, milliseconds gone between frames
        gameLoop=new Timer(50,this);//1000 ms/50=20 fps //this --> pacman object
        gameLoop.start();
    }

    public void paintComponent(Graphics g){
        super.paintComponent(g);
        draw(g);
    }

    //draw frame
    public void draw(Graphics g){
        g.drawImage(pacMan.image,pacMan.X,pacMan.Y,pacMan.width,pacMan.height,null);

        for(Block gh:ghosts){
            g.drawImage(gh.image,gh.X, gh.Y,gh.width,gh.height,null);
        }

        for(Block wall: walls){
            g.drawImage(wall.image,wall.X,wall.Y,wall.width,wall.height,null);
        }

        // g.setColor(Color.GREEN);
        for(Block food: foods){
            g.drawImage(food.image,food.X,food.Y,food.width,food.height,null); 
        }

        //score
        g.setFont(new Font("Arial",Font.PLAIN,18));
        if(gameOver){
            g.drawString("Game Over: "+String.valueOf(score),squareSize/2,squareSize/2);
        }
        else {
            g.drawString("x"+String.valueOf(lives)+"Score: "+String.valueOf(score),squareSize/2,squareSize/2);
        }
    }

    public void move(){
        pacMan.applyNextDirections();

        pacMan.X+=pacMan.velocityX;
        pacMan.Y+=pacMan.velocityY;

        //wall collision check
        for(Block wall: walls){
            if(collision(pacMan, wall)){
                pacMan.X-=pacMan.velocityX;
                pacMan.Y-=pacMan.velocityY;
                break;
            }
        }

        //check ghost collision
        for(Block ghost:ghosts){
            if(collision(ghost,pacMan)){
                lives-=1;
                if(lives==0){
                    gameOver=true;
                    return;
                }
                resetPositions();
            }
            
            ghost.X+=ghost.velocityX;
            ghost.Y+=ghost.velocityY;
            for(Block wall:walls){
                if(collision(ghost, wall)){
                    ghost.X-=ghost.velocityX;
                    ghost.Y-=ghost.velocityY;

                    char currentDir=ghost.direction;
                    char newDirection=currentDir;

                    int attempts=0;
                    while(attempts<10){
                        newDirection=directions[random.nextInt(4)];

                        if((currentDir=='U'&&newDirection =='D')||
                            (currentDir=='D'&&newDirection=='U')||
                            (currentDir=='L'&&newDirection =='R')||
                            (currentDir=='R'&&newDirection =='L')){
                                attempts++;
                                continue;
                            }
                            break;
                    }
                    ghost.updateDirection(newDirection);
                }
            }
        }

        //check food collision with pacman
        Block foodEaten=null;
        for(Block food:foods){
            if(collision(pacMan,food)){
                foodEaten=food;
                score+=15;
            }
        }
        foods.remove(foodEaten);

        if(foods.isEmpty()){
            loadMap();
            resetPositions(); 
        }
        
    }

    //collision ditection
    public boolean collision(Block a,Block b){
        return a.X<b.X+b.width &&
                a.X+a.width>b.X&&
                a.Y<b.Y+b.height&&
                a.Y+a.height>b.Y;
    }


    public void resetPositions(){
        pacMan.reset();
        pacMan.velocityX=0;
        pacMan.velocityY=0;
        for(Block ghost:ghosts){
            ghost.reset();
            char newDirection=directions[random.nextInt(4)];
            ghost.updateDirection(newDirection);
        }
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        move();
       repaint();
       if(gameOver){
        gameLoop.stop();
       }
    }


    @Override
    public void keyTyped(KeyEvent e) {
        
    }


    @Override
    public void keyPressed(KeyEvent e){
        if(e.getKeyCode()==KeyEvent.VK_UP){
            pacMan.updateDirection('U');
        }
        else if(e.getKeyCode()==KeyEvent.VK_DOWN){
            pacMan.updateDirection('D');
        }
        else if(e.getKeyCode()==KeyEvent.VK_LEFT){
            pacMan.updateDirection('L');
        }
        else if(e.getKeyCode()==KeyEvent.VK_RIGHT){
            pacMan.updateDirection('R');
        }
    }

    @Override
    public void keyReleased(KeyEvent e){
        if (gameOver){
            loadMap();
            resetPositions();
            lives = 3;
            score = 0;
            gameOver = false;
            gameLoop.start();
        }
    }

}
