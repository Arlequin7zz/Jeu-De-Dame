public class Pion extends Piece {
    
    public Pion(Color color, int row, int col) {
        super(color, row, col);
    }

    @Override
    public boolean isDame() {
        return false; // Un pion n'est pas une dame
    }

    @Override
    public String toString() {
        return (color == Color.BLANC) ? "B" : "N";
    }
}