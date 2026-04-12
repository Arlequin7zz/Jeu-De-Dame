/**
     * Initialise le plateau avec les pièces de départ
     */
    private void initializeBoard() {
        // Placer les pions noirs (haut)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < SIZE; col++) {
                if ((row + col) % 2 == 1) {
                    // MODIFICATION : On crée des Pion, plus des Piece
                    board[row][col] = new Pion(Piece.Color.NOIR, row, col);
                }
            }
        }
        
        // Placer les pions blancs (bas)
        for (int row = SIZE - 3; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if ((row + col) % 2 == 1) {
                    // MODIFICATION : On crée des Pion, plus des Piece
                    board[row][col] = new Pion(Piece.Color.BLANC, row, col);
                }
            }
        }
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
                    // MODIFICATION : On crée le bon type d'objet (Dame ou Pion)
                    if (originalPiece.isDame()) {
                        newBoard.board[row][col] = new Dame(originalPiece.getColor(), row, col);
                    } else {
                        newBoard.board[row][col] = new Pion(originalPiece.getColor(), row, col);
                    }
                }
            }
        }
        return newBoard;
    }