import java.util.*;

/**
 * Représente le plateau de jeu de dame (8x8)
 */
public class Board {
    private static final int SIZE = 8;
    private Piece[][] board;
    
    public Board() {
        board = new Piece[SIZE][SIZE];
        initializeBoard();
    }
    
    /**
     * Initialise le plateau avec les pièces de départ
     */
    private void initializeBoard() {
        // Placer les pions noirs (haut)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < SIZE; col++) {
                if ((row + col) % 2 == 1) {
                    board[row][col] = new Piece(Piece.Color.NOIR, row, col);
                }
            }
        }
        
        // Placer les pions blancs (bas)
        for (int row = SIZE - 3; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if ((row + col) % 2 == 1) {
                    board[row][col] = new Piece(Piece.Color.BLANC, row, col);
                }
            }
        }
    }
    
    public Piece getPiece(int row, int col) {
        if (isValid(row, col)) {
            return board[row][col];
        }
        return null;
    }
    
    public void setPiece(int row, int col, Piece piece) {
        if (isValid(row, col)) {
            board[row][col] = piece;
        }
    }
    
    public void removePiece(int row, int col) {
        if (isValid(row, col)) {
            board[row][col] = null;
        }
    }
    
    public boolean isValid(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }
    
    public boolean isEmptySquare(int row, int col) {
        return isValid(row, col) && board[row][col] == null;
    }
    
    public int getSize() {
        return SIZE;
    }
    
    /**
     * Affiche le plateau
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("   0 1 2 3 4 5 6 7\n");
        
        for (int row = 0; row < SIZE; row++) {
            sb.append(row).append(" ");
            for (int col = 0; col < SIZE; col++) {
                if (board[row][col] != null) {
                    sb.append("|").append(board[row][col]);
                } else {
                    sb.append("| ");
                }
            }
            sb.append("|\n");
        }
        return sb.toString();
    }
    
    /**
     * Copie le plateau
     */
    public Board copy() {
        Board newBoard = new Board();
        newBoard.board = new Piece[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (board[row][col] != null) {
                    Piece originalPiece = board[row][col];
                    Piece newPiece = new Piece(originalPiece.getColor(), row, col);
                    if (originalPiece.isDame()) {
                        newPiece.promouvoir();
                    }
                    newBoard.board[row][col] = newPiece;
                }
            }
        }
        return newBoard;
    }
}
