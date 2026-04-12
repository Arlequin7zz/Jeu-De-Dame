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
        validMoves = computeValidMoves(currentPlayer);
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

    public String getWinnerName() {
        Piece.Color winner = getWinner();
        if (winner == null) {
            return "Aucun";
        }
        return winner == Piece.Color.BLANC ? player1Name : player2Name;
    }

    public Piece.Color getWinner() {
        int whiteCount = countPieces(Piece.Color.BLANC);
        int blackCount = countPieces(Piece.Color.NOIR);

        if (whiteCount == 0) {
            return Piece.Color.NOIR;
        }
        if (blackCount == 0) {
            return Piece.Color.BLANC;
        }

        if (computeValidMoves(currentPlayer).isEmpty()) {
            return currentPlayer == Piece.Color.BLANC ? Piece.Color.NOIR : Piece.Color.BLANC;
        }

        return null;
    }

    public boolean isGameOver() {
        return getWinner() != null;
    }

    public int countPieces(Piece.Color color) {
        int count = 0;
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Piece piece = board.getPiece(row, col);
                if (piece != null && piece.getColor() == color) {
                    count++;
                }
            }
        }
        return count;
    }

    public List<Move> getValidMoves() {
        validMoves = computeValidMoves(currentPlayer);
        return Collections.unmodifiableList(validMoves);
    }

    public List<Move> getHistoriqueCoups() {
        return Collections.unmodifiableList(historiqueCoups);
    }

    public boolean makeMove(Move requestedMove) {
        if (requestedMove == null || isGameOver()) {
            return false;
        }

        validMoves = computeValidMoves(currentPlayer);
        Move legalMove = findMatchingMove(requestedMove, validMoves);
        if (legalMove == null) {
            return false;
        }

        Piece piece = board.getPiece(legalMove.getFromRow(), legalMove.getFromCol());
        if (piece == null || piece.getColor() != currentPlayer) {
            return false;
        }

        board.removePiece(legalMove.getFromRow(), legalMove.getFromCol());
        board.setPiece(legalMove.getToRow(), legalMove.getToCol(), piece);

        if (legalMove.isCapture()) {
            Piece captured = legalMove.getCapturedPiece();
            board.removePiece(captured.getRow(), captured.getCol());
        }

        maybePromote(piece);
        historiqueCoups.add(legalMove);

        currentPlayer = (currentPlayer == Piece.Color.BLANC) ? Piece.Color.NOIR : Piece.Color.BLANC;
        validMoves = computeValidMoves(currentPlayer);
        return true;
    }

    private void maybePromote(Piece piece) {
        if (piece.isDame()) {
            return;
        }

        if (piece.getColor() == Piece.Color.BLANC && piece.getRow() == 0) {
            piece.promoteToDame();
        } else if (piece.getColor() == Piece.Color.NOIR && piece.getRow() == Board.SIZE - 1) {
            piece.promoteToDame();
        }
    }

    private Move findMatchingMove(Move requested, List<Move> legalMoves) {
        for (Move legal : legalMoves) {
            if (legal.getFromRow() == requested.getFromRow()
                && legal.getFromCol() == requested.getFromCol()
                && legal.getToRow() == requested.getToRow()
                && legal.getToCol() == requested.getToCol()) {
                return legal;
            }
        }
        return null;
    }

    private List<Move> computeValidMoves(Piece.Color player) {
        List<Move> captures = new ArrayList<>();
        List<Move> simpleMoves = new ArrayList<>();

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Piece piece = board.getPiece(row, col);
                if (piece == null || piece.getColor() != player) {
                    continue;
                }

                addMovesForPiece(piece, captures, simpleMoves);
            }
        }

        // Règle standard: la capture est prioritaire.
        return captures.isEmpty() ? simpleMoves : captures;
    }

    private void addMovesForPiece(Piece piece, List<Move> captures, List<Move> simpleMoves) {
        int[][] directions;
        if (piece.isDame()) {
            directions = new int[][] {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
        } else if (piece.getColor() == Piece.Color.BLANC) {
            directions = new int[][] {{-1, -1}, {-1, 1}};
        } else {
            directions = new int[][] {{1, -1}, {1, 1}};
        }

        for (int[] dir : directions) {
            int dr = dir[0];
            int dc = dir[1];

            int toRow = piece.getRow() + dr;
            int toCol = piece.getCol() + dc;
            if (board.isValidPosition(toRow, toCol) && board.isEmpty(toRow, toCol)) {
                simpleMoves.add(new Move(piece.getRow(), piece.getCol(), toRow, toCol));
            }

            int midRow = piece.getRow() + dr;
            int midCol = piece.getCol() + dc;
            int landRow = piece.getRow() + 2 * dr;
            int landCol = piece.getCol() + 2 * dc;

            if (!board.isValidPosition(landRow, landCol) || !board.isEmpty(landRow, landCol)) {
                continue;
            }

            Piece middle = board.getPiece(midRow, midCol);
            if (middle != null && middle.getColor() != piece.getColor()) {
                Move capture = new Move(piece.getRow(), piece.getCol(), landRow, landCol);
                capture.setCapturedPiece(middle);
                captures.add(capture);
            }
        }
    }
}
