import javax.swing.JFrame;// For Window

public class App {
    public static void main(String[] args) {
        
        int row=21;
        int column=22;
        int squareSize=32;
        int boardHeight=row*squareSize;
        int boardWidth=column*squareSize;


        JFrame window= new JFrame("PacMan");
        window.setSize(boardWidth, boardHeight);
        window.setVisible(true);
        window.setLocationRelativeTo(null);
        window.setResizable(false);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        PacMan game=new PacMan();
        window.add(game);
        window.pack(); 
        game.requestFocus();
        

    }
}
