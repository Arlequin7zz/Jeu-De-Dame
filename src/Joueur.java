public class Joueur {
    private String nom;
    private Piece.Color couleur;
    private int piecesCapturees;

    public Joueur(String nom, Piece.Color couleur) {
        this.nom = nom;
        this.couleur = couleur;
        this.piecesCapturees = 0;
    }

    public String getNom() { return nom; }
    public Piece.Color getCouleur() { return couleur; }
    public int getPiecesCapturees() { return piecesCapturees; }

    public void incrementerCaptures() {
        this.piecesCapturees++;
    }
}