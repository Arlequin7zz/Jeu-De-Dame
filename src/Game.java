import java.util.*;

/**
 * Classe principale gère la logique du jeu de dame
 */
public class Game {
    private Board board;
    private Piece.Color currentPlayer;
    private List<Move> validMoves;
    private boolean mustCapture;
    private String player1Name;
    private String player2Name;
    
    public Game() {
        this("Joueur Blanc", "Joueur Noir");
    }
    
    public Game(String player1, String player2) {
        board = new Board();
        currentPlayer = Piece.Color.BLANC;
        validMoves = new ArrayList<>();
        mustCapture = false;
        this.player1Name = player1;
        this.player2Name = player2;
    }
    
    /**
     * Récupère tous les mouvements valides pour le joueur actuel
     */
    public List<Move> getValidMoves() {
        List<Move> moves = new ArrayList<>();
        List<Move> captures = new ArrayList<>();
        
        // Vérifier tous les mouvements de capture d'abord
        for (int row = 0; row < board.getSize(); row++) {
            for (int col = 0; col < board.getSize(); col++) {
                Piece piece = board.getPiece(row, col);
                if (piece != null && piece.getColor() == currentPlayer) {
                    captures.addAll(getCaptureMoves(row, col));
                }
            }
        }
        
        // S'il y a des captures obligatoires
        if (!captures.isEmpty()) {
            return captures;
        }
        
        // Sinon, retourner tous les mouvements simples
        for (int row = 0; row < board.getSize(); row++) {
            for (int col = 0; col < board.getSize(); col++) {
                Piece piece = board.getPiece(row, col);
                if (piece != null && piece.getColor() == currentPlayer) {
                    moves.addAll(getSimpleMoves(row, col));
                }
            }
        }
        
        return moves;
    }
    
    /**
     * Récupère les mouvements simples (non-captures) d'une pièce
     */
    private List<Move> getSimpleMoves(int row, int col) {
        List<Move> moves = new ArrayList<>();
        Piece piece = board.getPiece(row, col);
        
        if (piece == null) return moves;
        
        // Directions diagonales
        int[][] directions = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
        
        for (int[] dir : directions) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            
            // Les pions ne peuvent aller que vers l'avant
            if (!piece.isDame()) {
                if (piece.getColor() == Piece.Color.BLANC && dir[0] > 0) {
                    continue;
                }
                if (piece.getColor() == Piece.Color.NOIR && dir[0] < 0) {
                    continue;
                }
            }
            
            if (board.isEmptySquare(newRow, newCol)) {
                moves.add(new Move(row, col, newRow, newCol));
            }
        }
        
        return moves;
    }
    
    /**
     * Récupère les mouvements de capture (sauts) d'une pièce
     */
    private List<Move> getCaptureMoves(int row, int col) {
        List<Move> moves = new ArrayList<>();
        Piece piece = board.getPiece(row, col);
        
        if (piece == null) return moves;
        
        // Directions diagonales
        int[][] directions = {{-2, -2}, {-2, 2}, {2, -2}, {2, 2}};
        
        for (int[] dir : directions) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            int captureRow = row + dir[0] / 2;
            int captureCol = col + dir[1] / 2;
            
            // Les pions ne peuvent sauter que vers l'avant
            if (!piece.isDame()) {
                if (piece.getColor() == Piece.Color.BLANC && dir[0] > 0) {
                    // continue;
                }
                if (piece.getColor() == Piece.Color.NOIR && dir[0] < 0) {
                    // continue;
                }
            }
            
            // Vérifier si le mouvement est valide
            if (board.isValid(newRow, newCol) && board.isEmptySquare(newRow, newCol)) {
                Piece capturedPiece = board.getPiece(captureRow, captureCol);
                if (capturedPiece != null && capturedPiece.getColor() != piece.getColor()) {
                    Move move = new Move(row, col, newRow, newCol);
                    move.setCapturedPiece(capturedPiece);
                    moves.add(move);
                }
            }
        }
        
        return moves;
    }
    
    /**
     * Effectue un mouvement
     */
    public boolean makeMove(Move move) {
        List<Move> validMovesList = getValidMoves();
        
        // Vérifier si le mouvement est valide
        boolean isValid = false;
        for (Move validMove : validMovesList) {
            if (validMove.getFromRow() == move.getFromRow() &&
                validMove.getFromCol() == move.getFromCol() &&
                validMove.getToRow() == move.getToRow() &&
                validMove.getToCol() == move.getToCol()) {
                move.setCapturedPiece(validMove.getCapturedPiece());
                isValid = true;
                break;
            }
        }
        
        if (!isValid) {
            return false;
        }
        
        // Exécuter le mouvement
        Piece piece = board.getPiece(move.getFromRow(), move.getFromCol());
        board.removePiece(move.getFromRow(), move.getFromCol());
        piece.setPosition(move.getToRow(), move.getToCol());
        board.setPiece(move.getToRow(), move.getToCol(), piece);
        
        // Capturer la pièce si nécessaire
        if (move.isCapture()) {
            Piece captured = move.getCapturedPiece();
            board.removePiece(captured.getRow(), captured.getCol());
        }
        
        // Promouvoir si nécessaire
        checkPromotion(piece);
        
        // Changer de joueur
        currentPlayer = (currentPlayer == Piece.Color.BLANC) ? 
                       Piece.Color.NOIR : Piece.Color.BLANC;
        
        return true;
    }
    
    /**
     * Vérifie si une pièce doit être promue
     */
    private void checkPromotion(Piece piece) {
        if (piece.getColor() == Piece.Color.BLANC && piece.getRow() == 0) {
            piece.promouvoir();
        } else if (piece.getColor() == Piece.Color.NOIR && piece.getRow() == board.getSize() - 1) {
            piece.promouvoir();
        }
    }
    
    /**
     * Compte les pièces restantes pour chaque couleur
     */
    public int countPieces(Piece.Color color) {
        int count = 0;
        for (int row = 0; row < board.getSize(); row++) {
            for (int col = 0; col < board.getSize(); col++) {
                Piece piece = board.getPiece(row, col);
                if (piece != null && piece.getColor() == color) {
                    count++;
                }
            }
        }
        return count;
    }
    
    /**
     * Vérifie si le jeu est terminé
     */
    public boolean isGameOver() {
        return countPieces(Piece.Color.BLANC) == 0 || 
               countPieces(Piece.Color.NOIR) == 0 ||
               getValidMoves().isEmpty();
    }
    
    /**
     * Récupère le gagnant
     */
    public Piece.Color getWinner() {
        if (countPieces(Piece.Color.BLANC) == 0) {
            return Piece.Color.NOIR;
        } else if (countPieces(Piece.Color.NOIR) == 0) {
            return Piece.Color.BLANC;
        } else if (getValidMoves().isEmpty()) {
            return currentPlayer == Piece.Color.BLANC ? 
                   Piece.Color.NOIR : Piece.Color.BLANC;
        }
        return null;
    }
    
    /**
     * Récupère le nom du gagnant
     */
    public String getWinnerName() {
        Piece.Color winner = getWinner();
        if (winner == Piece.Color.BLANC) return player1Name;
        if (winner == Piece.Color.NOIR) return player2Name;
        return null;
    }
    
    public Board getBoard() {
        return board;
    }
    
    public Piece.Color getCurrentPlayer() {
        return currentPlayer;
    }
    
    public String getCurrentPlayerName() {
        return currentPlayer == Piece.Color.BLANC ? player1Name : player2Name;
    }
    
    public String getPlayer1Name() {
        return player1Name;
    }
    
    public String getPlayer2Name() {
        return player2Name;
    }
}
