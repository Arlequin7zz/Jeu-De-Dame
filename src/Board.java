public class Board {
    public static final int SIZE = 8;
    private Piece[][] board;

    public Board() {
        board = new Piece[SIZE][SIZE];
        initializeBoard();
    }

    private void initializeBoard() {
        // Pions noirs en haut (On utilise bien new Pion)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < SIZE; col++) {
                if ((row + col) % 2 == 1) {
                    board[row][col] = new Pion(Piece.Color.NOIR, row, col);
                }
            }
        }

        // Pions blancs en bas (On utilise bien new Pion)
        for (int row = SIZE - 3; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if ((row + col) % 2 == 1) {
                    board[row][col] = new Pion(Piece.Color.BLANC, row, col);
                }
            }
        }
    }

    public Piece getPiece(int row, int col) {
        if (!isValidPosition(row, col)) return null;
        return board[row][col];
    }

    public void setPiece(int row, int col, Piece piece) {
        if (!isValidPosition(row, col)) return;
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

    public boolean isEmptySquare(int row, int col) {
        return isValidPosition(row, col) && board[row][col] == null;
    }

    public boolean isValidPosition(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }
    
    public int getSize() {
        return SIZE;
    }

    public Board copy() {
        Board newBoard = new Board();
        newBoard.board = new Piece[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Piece piece = board[row][col];
                if (piece != null) {
                    if (piece.isDame()) {
                        newBoard.board[row][col] = new Dame(piece.getColor(), row, col);
                    } else {
                        newBoard.board[row][col] = new Pion(piece.getColor(), row, col);
                    }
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