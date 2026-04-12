import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Game {
    private Board board;
    private Piece.Color currentPlayer;
    private Joueur joueur1;
    private Joueur joueur2;
    private final List<Move> historiqueCoups;

    public Game(String nomJoueur1, String nomJoueur2) {
        board = new Board();
        currentPlayer = Piece.Color.BLANC;
        joueur1 = new Joueur(nomJoueur1, Piece.Color.BLANC);
        joueur2 = new Joueur(nomJoueur2, Piece.Color.NOIR);
        historiqueCoups = new ArrayList<>();
    }

    public Board getBoard() { return board; }
    public Piece.Color getCurrentPlayer() { return currentPlayer; }
    public String getPlayer1Name() { return joueur1.getNom(); }
    public String getPlayer2Name() { return joueur2.getNom(); }
    
    public String getCurrentPlayerName() {
        return currentPlayer == Piece.Color.BLANC ? joueur1.getNom() : joueur2.getNom();
    }

    public List<Move> getHistoriqueCoups() {
        return Collections.unmodifiableList(historiqueCoups);
    }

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

    public Piece.Color getWinner() {
        if (countPieces(Piece.Color.BLANC) == 0) return Piece.Color.NOIR;
        if (countPieces(Piece.Color.NOIR) == 0) return Piece.Color.BLANC;
        if (getValidMoves().isEmpty()) {
            return currentPlayer == Piece.Color.BLANC ? Piece.Color.NOIR : Piece.Color.BLANC;
        }
        return null;
    }

    public String getWinnerName() {
        Piece.Color winner = getWinner();
        if (winner == Piece.Color.BLANC) return joueur1.getNom();
        if (winner == Piece.Color.NOIR) return joueur2.getNom();
        return "Aucun";
    }

    public boolean isGameOver() {
        return getWinner() != null;
    }

    public List<Move> getValidMoves() {
        List<Move> captures = new ArrayList<>();
        List<Move> simpleMoves = new ArrayList<>();

        for (int row = 0; row < board.getSize(); row++) {
            for (int col = 0; col < board.getSize(); col++) {
                Piece piece = board.getPiece(row, col);
                if (piece != null && piece.getColor() == currentPlayer) {
                    captures.addAll(getCaptureMoves(row, col));
                }
            }
        }

        // Si une capture est possible, elle est obligatoire
        if (!captures.isEmpty()) return captures;

        for (int row = 0; row < board.getSize(); row++) {
            for (int col = 0; col < board.getSize(); col++) {
                Piece piece = board.getPiece(row, col);
                if (piece != null && piece.getColor() == currentPlayer) {
                    simpleMoves.addAll(getSimpleMoves(row, col));
                }
            }
        }

        return simpleMoves;
    }

    private List<Move> getSimpleMoves(int row, int col) {
        List<Move> moves = new ArrayList<>();
        Piece piece = board.getPiece(row, col);
        if (piece == null) return moves;

        int[][] directions = { { -1, -1 }, { -1, 1 }, { 1, -1 }, { 1, 1 } };

        for (int[] dir : directions) {
            int nextRow = row + dir[0];
            int nextCol = col + dir[1];

            while (board.isValidPosition(nextRow, nextCol) && board.isEmptySquare(nextRow, nextCol)) {
                if (!piece.isDame()) {
                    // Les pions blancs montent (vers l'index 0), les noirs descendent
                    if (piece.getColor() == Piece.Color.BLANC && dir[0] > 0) break;
                    if (piece.getColor() == Piece.Color.NOIR && dir[0] < 0) break;

                    moves.add(new Move(row, col, nextRow, nextCol));
                    break;
                }

                moves.add(new Move(row, col, nextRow, nextCol));
                nextRow += dir[0];
                nextCol += dir[1];
            }
        }
        return moves;
    }

    private List<Move> getCaptureMoves(int row, int col) {
        List<Move> moves = new ArrayList<>();
        Piece piece = board.getPiece(row, col);
        if (piece == null) return moves;

        int[][] directions = { { -1, -1 }, { -1, 1 }, { 1, -1 }, { 1, 1 } };

        for (int[] dir : directions) {
            
            // LA REGLE EST ICI : On empêche les pions de capturer en arrière
            if (!piece.isDame()) {
                if (piece.getColor() == Piece.Color.BLANC && dir[0] > 0) continue;
                if (piece.getColor() == Piece.Color.NOIR && dir[0] < 0) continue;
            }

            int targetRow = row + dir[0];
            int targetCol = col + dir[1];

            // La dame cherche la pièce adverse le long de la diagonale
            if (piece.isDame()) {
                while (board.isValidPosition(targetRow, targetCol) && board.isEmptySquare(targetRow, targetCol)) {
                    targetRow += dir[0];
                    targetCol += dir[1];
                }
            }

            if (board.isValidPosition(targetRow, targetCol)) {
                Piece targetPiece = board.getPiece(targetRow, targetCol);
                if (targetPiece != null && targetPiece.getColor() != piece.getColor()) {
                    int landRow = targetRow + dir[0];
                    int landCol = targetCol + dir[1];

                    // Cases libres d'atterrissage après la pièce mangée
                    while (board.isValidPosition(landRow, landCol) && board.isEmptySquare(landRow, landCol)) {
                        Move move = new Move(row, col, landRow, landCol);
                        move.setCapturedPiece(targetPiece);
                        moves.add(move);

                        if (!piece.isDame()) break; // Le pion atterrit juste derrière

                        landRow += dir[0];
                        landCol += dir[1];
                    }
                }
            }
        }
        return moves;
    }

    public boolean makeMove(Move move) {
        if (move == null || isGameOver()) return false;

        List<Move> validMovesList = getValidMoves();
        Move selectedMove = null;

        for (Move v : validMovesList) {
            if (v.getFromRow() == move.getFromRow() && v.getFromCol() == move.getFromCol() &&
                v.getToRow() == move.getToRow() && v.getToCol() == move.getToCol()) {
                selectedMove = v;
                break;
            }
        }

        if (selectedMove == null) return false;

        Piece piece = board.getPiece(selectedMove.getFromRow(), selectedMove.getFromCol());
        board.removePiece(selectedMove.getFromRow(), selectedMove.getFromCol());
        piece.setPosition(selectedMove.getToRow(), selectedMove.getToCol());
        board.setPiece(selectedMove.getToRow(), selectedMove.getToCol(), piece);

        historiqueCoups.add(selectedMove);

        // Gestion des captures multiples (La Rafle)
        if (selectedMove.isCapture()) {
            board.removePiece(selectedMove.getCapturedPiece().getRow(), selectedMove.getCapturedPiece().getCol());
            
            if(currentPlayer == Piece.Color.BLANC) joueur1.incrementerCaptures();
            else joueur2.incrementerCaptures();
            
            List<Move> extraCaptures = getCaptureMoves(piece.getRow(), piece.getCol());
            if (!extraCaptures.isEmpty()) {
                // On redonne la main au même joueur pour continuer à manger
                return true; 
            }
        }

        checkPromotion(piece);
        
        // Fin du tour, on passe à l'adversaire
        currentPlayer = (currentPlayer == Piece.Color.BLANC) ? Piece.Color.NOIR : Piece.Color.BLANC;
        return true;
    }

    private void checkPromotion(Piece piece) {
        if (piece.isDame()) return;

        if (piece.getColor() == Piece.Color.BLANC && piece.getRow() == 0) {
            board.setPiece(piece.getRow(), piece.getCol(), new Dame(Piece.Color.BLANC, piece.getRow(), piece.getCol()));
        } else if (piece.getColor() == Piece.Color.NOIR && piece.getRow() == board.getSize() - 1) {
            board.setPiece(piece.getRow(), piece.getCol(), new Dame(Piece.Color.NOIR, piece.getRow(), piece.getCol()));
        }
    }
}