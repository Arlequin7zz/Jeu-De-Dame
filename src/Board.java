/**
 * Représente le plateau de jeu (8x8).
 */
public class Board {
    public static final int SIZE = 8;
    private Piece[][] board;

    public Board() {
        board = new Piece[SIZE][SIZE];
        initializeBoard();
    }

    /**
     * Initialise le plateau avec les pièces de départ.
     */
    private void initializeBoard() {
        // Pions noirs en haut
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < SIZE; col++) {
                if ((row + col) % 2 == 1) {
                    board[row][col] = new Piece(Piece.Color.NOIR, row, col);
                }
            }
        }

        // Pions blancs en bas
        for (int row = SIZE - 3; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if ((row + col) % 2 == 1) {
                    board[row][col] = new Piece(Piece.Color.BLANC, row, col);
                }
            }
        }
    }

    public Piece getPiece(int row, int col) {
        if (!isValidPosition(row, col)) {
            return null;
        }
        return board[row][col];
    }

    public void setPiece(int row, int col, Piece piece) {
        if (!isValidPosition(row, col)) {
            return;
        }
        board[row][col] = piece;
        if (piece != null) {
            piece.setPosition(row, col);
        }
    }

    public void removePiece(int row, int col) {
        if (isValidPosition(row, col)) {
            board[row][col] = null;
        }
    }

    public boolean isEmpty(int row, int col) {
        return isValidPosition(row, col) && board[row][col] == null;
    }

    public boolean isValidPosition(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    /**
     * Copie le plateau.
     */
    public Board copy() {
        Board newBoard = new Board();
        newBoard.board = new Piece[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Piece piece = board[row][col];
                if (piece != null) {
                    Piece clone = new Piece(piece.getColor(), row, col);
                    if (piece.isDame()) {
                        clone.promoteToDame();
                    }
                    newBoard.board[row][col] = clone;
                }
            }
        }
        return newBoard;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("   0 1 2 3 4 5 6 7\n");
        for (int row = 0; row < SIZE; row++) {
            sb.append(row).append("  ");
            for (int col = 0; col < SIZE; col++) {
                Piece piece = board[row][col];
                if (piece == null) {
                    sb.append(". ");
                } else {
                    sb.append(piece).append(' ');
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
