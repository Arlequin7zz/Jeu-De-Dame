/**
 * Représente une pièce sur le plateau de jeu de dame
 */
public class Piece {
    public enum Type {
        PION, DAME
    }
    
    public enum Color {
        BLANC, NOIR
    }
    
    private Type type;
    private Color color;
    private int row;
    private int col;
    
    public Piece(Color color, int row, int col) {
        this.type = Type.PION;
        this.color = color;
        this.row = row;
        this.col = col;
    }
    
    public Type getType() {
        return type;
    }
    
    public void promouvoir() {
        this.type = Type.DAME;
    }
    
    public Color getColor() {
        return color;
    }
    
    public int getRow() {
        return row;
    }
    
    public int getCol() {
        return col;
    }
    
    public void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
    }
    
    public boolean isDame() {
        return type == Type.DAME;
    }
    
    @Override
    public String toString() {
        String pieceChar = (color == Color.BLANC) ? "B" : "N";
        if (isDame()) {
            pieceChar = pieceChar.toLowerCase();
        }
        return pieceChar;
    }
}
