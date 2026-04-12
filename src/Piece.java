public class Piece {
    public enum Color {
        BLANC, NOIR
    }

    protected Color color;
    protected int row;
    protected int col;
    protected boolean dame;

    public Piece(Color color, int row, int col) {
        this.color = color;
        this.row = row;
        this.col = col;
        this.dame = false;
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
        return dame;
    }

    public void promoteToDame() {
        this.dame = true;
    }

    @Override
    public String toString() {
        if (color == Color.BLANC) {
            return dame ? "B" : "b";
        }
        return dame ? "N" : "n";
    }
}
