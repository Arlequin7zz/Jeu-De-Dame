import java.util.*;
import javax.swing.SwingUtilities;

/**
 * Interface utilisateur console pour le jeu de dame
 */
public class GameUI {
    private Game game;
    private Scanner scanner;
    
    public GameUI() {
        game = new Game("Joueur 1", "Joueur 2");
        scanner = new Scanner(System.in);
    }
    
    /**
     * Lance le jeu
     */
    public void start() {
        System.out.println("=== JEU DE DAME ===\n");
        
        while (!game.isGameOver()) {
            displayBoard();
            displayGameStatus();
            
            if (!playTurn()) {
                System.out.println("Mouvement invalide. Veuillez réessayer.\n");
                continue;
            }
        }
        
        displayBoard();
        System.out.println("\n=== JEU TERMINÉ ===");
        Piece.Color winner = game.getWinner();
        System.out.println("Gagnant: " + (winner == Piece.Color.BLANC ? "BLANC" : "NOIR"));
    }
    
    /**
     * Affiche le plateau
     */
    private void displayBoard() {
        System.out.println(game.getBoard());
    }
    
    /**
     * Affiche l'état du jeu
     */
    private void displayGameStatus() {
        System.out.println("Pièces Blanches: " + game.countPieces(Piece.Color.BLANC));
        System.out.println("Pièces Noires: " + game.countPieces(Piece.Color.NOIR));
        System.out.println("Joueur actuel: " + 
                         (game.getCurrentPlayer() == Piece.Color.BLANC ? "BLANC" : "NOIR"));
        System.out.println();
    }
    
    /**
     * Gère un tour de jeu
     */
    private boolean playTurn() {
        List<Move> validMoves = game.getValidMoves();
        
        if (validMoves.isEmpty()) {
            System.out.println("Aucun mouvement valide disponible!");
            return true;
        }
        
        System.out.println("Mouvements valides disponibles:");
        for (int i = 0; i < validMoves.size(); i++) {
            Move move = validMoves.get(i);
            Piece piece = game.getBoard().getPiece(move.getFromRow(), move.getFromCol());
            String type = move.isCapture() ? " (capture)" : "";
            System.out.println((i + 1) + ". " + piece + " " + move + type);
        }
        
        System.out.print("Entrez le numéro du mouvement: ");
        try {
            int choice = Integer.parseInt(scanner.nextLine()) - 1;
            
            if (choice < 0 || choice >= validMoves.size()) {
                System.out.println("Choix invalide!");
                return false;
            }
            
            Move selectedMove = validMoves.get(choice);
            game.makeMove(selectedMove);
            return true;
        } catch (NumberFormatException e) {
            System.out.println("Entrée invalide!");
            return false;
        }
    }
    
    public static void main(String[] args) {
        // Lancer l'interface graphique
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new GameGUI();
            }
        });
    }
}
