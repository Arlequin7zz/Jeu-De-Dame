/**
 * Représente un mouvement sur le plateau
 */
public class Move {
    private int fromRow;
    private int fromCol;
    private int toRow;
    private int toCol;
    private Piece capturedPiece;
    
    public Move(int fromRow, int fromCol, int toRow, int toCol) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.capturedPiece = null;
    }
    
    public int getFromRow() {
        return fromRow;
    }
    
    public int getFromCol() {
        return fromCol;
    }
    
    public int getToRow() {
        return toRow;
    }
    
    public int getToCol() {
        return toCol;
    }
    
    public Piece getCapturedPiece() {
        return capturedPiece;
    }
    
    public void setCapturedPiece(Piece piece) {
        this.capturedPiece = piece;
    }
    
    public boolean isCapture() {
        return capturedPiece != null;
    }
    
    @Override
    public String toString() {
        return String.format("(%d,%d) -> (%d,%d)", fromRow, fromCol, toRow, toCol);
    }
}
