import java.util.*;

public class Game {
    private Board board;
    private Piece.Color currentPlayer;
    private List<Move> validMoves;
    
    private Joueur joueur1;
    private Joueur joueur2;
    
    // NOUVEAU : Historique des coups
    private List<Move> historiqueCoups;
    
    public Game(String nomJoueur1, String nomJoueur2) {
        board = new Board();
        currentPlayer = Piece.Color.BLANC;
        validMoves = new ArrayList<>();
        
        // Initialisation des joueurs
        this.joueur1 = new Joueur(nomJoueur1, Piece.Color.BLANC);
        this.joueur2 = new Joueur(nomJoueur2, Piece.Color.NOIR);
        
        // Initialisation de l'historique
        this.historiqueCoups = new ArrayList<>();
    }

    // NOUVEAU : Récupérer l'historique pour l'interface graphique
    public List<Move> getHistoriqueCoups() {
        return historiqueCoups;
    }

    // ... Garde tes méthodes getValidMoves(), etc. ...

    public boolean makeMove(Move move) {
        // ... (Garde ton code de vérification du mouvement ici) ...

        // Exécuter le mouvement
        Piece piece = board.getPiece(move.getFromRow(), move.getFromCol());
        board.removePiece(move.getFromRow(), move.getFromCol());
        piece.setPosition(move.getToRow(), move.getToCol());
        board.setPiece(move.getToRow(), move.getToCol(), piece);
        
        // NOUVEAU : Ajouter le coup à l'historique
        historiqueCoups.add(move);
        
        // Capturer la pièce si nécessaire
        if (move.isCapture()) {
            Piece captured = move.getCapturedPiece();
            board.removePiece(captured.getRow(), captured.getCol());
            
            // NOUVEAU : Mettre à jour le score du joueur
            if(currentPlayer == Piece.Color.BLANC) {
                joueur1.incrementerCaptures();
            } else {
                joueur2.incrementerCaptures();
            }
        }
        
        return true;
    }
    
}