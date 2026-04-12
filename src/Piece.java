/**
 * Représente une pièce générique sur le plateau
 */
public abstract class Piece {
    public enum Color {
        BLANC, NOIR
    }

    protected Color color;
    protected int row;
    protected int col;

    public Piece(Color color, int row, int col) {
        this.color = color;
        this.row = row;
        this.col = col;
    }

    public Color getColor() { return color; }
    public int getRow() { return row; }
    public int getCol() { return col; }

    public void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
    }

    // Méthodes abstraites que les enfants devront implémenter (Polymorphisme)
    public abstract boolean isDame();
    @Override
    public abstract String toString();
}