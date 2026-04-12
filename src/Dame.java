public class Dame extends Piece {
    
    public Dame(Color color, int row, int col) {
        super(color, row, col);
    }

    @Override
    public boolean isDame() {
        return true; // C'est une dame
    }

    @Override
    public String toString() {
        return (color == Color.BLANC) ? "b" : "n";
    }
}