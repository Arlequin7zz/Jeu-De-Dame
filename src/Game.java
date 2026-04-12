import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Game {
    private Board board;
    private Piece.Color currentPlayer;
    private final String player1Name;
    private final String player2Name;
    private List<Move> validMoves;
    private final List<Move> historiqueCoups;

    public Game(String nomJoueur1, String nomJoueur2) {
        board = new Board();
        currentPlayer = Piece.Color.BLANC;
        player1Name = (nomJoueur1 == null || nomJoueur1.trim().isEmpty()) ? "Joueur 1" : nomJoueur1.trim();
        player2Name = (nomJoueur2 == null || nomJoueur2.trim().isEmpty()) ? "Joueur 2" : nomJoueur2.trim();
        historiqueCoups = new ArrayList<>();
        validMoves = new ArrayList<>();
    }

    public Board getBoard() {
        return board;
    }

    public Piece.Color getCurrentPlayer() {
        return currentPlayer;
    }

    public String getPlayer1Name() {
        return player1Name;
    }

    public String getPlayer2Name() {
        return player2Name;
    }

    public String getCurrentPlayerName() {
        return currentPlayer == Piece.Color.BLANC ? player1Name : player2Name;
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
        if (countPieces(Piece.Color.BLANC) == 0) {
            return Piece.Color.NOIR;
        }
        if (countPieces(Piece.Color.NOIR) == 0) {
            return Piece.Color.BLANC;
        }
        if (getValidMoves().isEmpty()) {
            return currentPlayer == Piece.Color.BLANC ? Piece.Color.NOIR : Piece.Color.BLANC;
        }
        return null;
    }

    public String getWinnerName() {
        Piece.Color winner = getWinner();
        if (winner == Piece.Color.BLANC)
            return player1Name;
        if (winner == Piece.Color.NOIR)
            return player2Name;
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

        if (!captures.isEmpty()) {
            return captures;
        }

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
        if (piece == null)
            return moves;

        int[][] directions = { { -1, -1 }, { -1, 1 }, { 1, -1 }, { 1, 1 } };

        for (int[] dir : directions) {
            int nextRow = row + dir[0];
            int nextCol = col + dir[1];

            while (board.isValid(nextRow, nextCol) && board.isEmptySquare(nextRow, nextCol)) {
                if (!piece.isDame()) {
                    if (piece.getColor() == Piece.Color.BLANC && dir[0] > 0)
                        break;
                    if (piece.getColor() == Piece.Color.NOIR && dir[0] < 0)
                        break;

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
        if (piece == null)
            return moves;

        int[][] directions = { { -1, -1 }, { -1, 1 }, { 1, -1 }, { 1, 1 } };

        for (int[] dir : directions) {
            int targetRow = row + dir[0];
            int targetCol = col + dir[1];

            if (piece.isDame()) {
                while (board.isValid(targetRow, targetCol) && board.isEmptySquare(targetRow, targetCol)) {
                    targetRow += dir[0];
                    targetCol += dir[1];
                }
            }

            if (board.isValid(targetRow, targetCol)) {
                Piece targetPiece = board.getPiece(targetRow, targetCol);
                if (targetPiece != null && targetPiece.getColor() != piece.getColor()) {
                    int landRow = targetRow + dir[0];
                    int landCol = targetCol + dir[1];

                    while (board.isValid(landRow, landCol) && board.isEmptySquare(landRow, landCol)) {
                        Move move = new Move(row, col, landRow, landCol);
                        move.setCapturedPiece(targetPiece);
                        moves.add(move);

                        if (!piece.isDame())
                            break;

                        landRow += dir[0];
                        landCol += dir[1];
                    }
                }
            }
        }
        return moves;
    }

    public boolean makeMove(Move move) {
        if (move == null || isGameOver()) {
            return false;
        }

        List<Move> validMovesList = getValidMoves();
        Move selectedMove = null;

        for (Move v : validMovesList) {
            if (v.getFromRow() == move.getFromRow() && v.getFromCol() == move.getFromCol() &&
                v.getToRow() == move.getToRow() && v.getToCol() == move.getToCol()) {
                selectedMove = v;
                break;
            }
        }s

        if (selectedMove == null) return false;

        Piece piece = board.getPiece(selectedMove.getFromRow(), selectedMove.getFromCol());
        board.removePiece(selectedMove.getFromRow(), selectedMove.getFromCol());
        piece.setPosition(selectedMove.getToRow(), selectedMove.getToCol());
        board.setPiece(selectedMove.getToRow(), selectedMove.getToCol(), piece);

        historiqueCoups.add(selectedMove);

        if (selectedMove.isCapture()) {
            board.removePiece(selectedMove.getCapturedPiece().getRow(), selectedMove.getCapturedPiece().getCol());
            
            List<Move> extraCaptures = getCaptureMoves(piece.getRow(), piece.getCol());
            if (!extraCaptures.isEmpty()) {
                return true; 
            }
        }

        checkPromotion(piece);
        
        currentPlayer = (currentPlayer == Piece.Color.BLANC) ? Piece.Color.NOIR : Piece.Color.BLANC;
        return true;
    }

    private void checkPromotion(Piece piece) {
        if (piece.isDame())
            return;

        if (piece.getColor() == Piece.Color.BLANC && piece.getRow() == 0) {
            board.setPiece(piece.getRow(), piece.getCol(), new Dame(Piece.Color.BLANC, piece.getRow(), piece.getCol()));
        } else if (piece.getColor() == Piece.Color.NOIR && piece.getRow() == board.getSize() - 1) {
            board.setPiece(piece.getRow(), piece.getCol(), new Dame(Piece.Color.NOIR, piece.getRow(), piece.getCol()));
        }
    }
}