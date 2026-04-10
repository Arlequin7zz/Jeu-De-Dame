import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Interface graphique professionnelle pour le jeu de dame
 */
public class GameGUI extends JFrame {
    private Game game;
    private JButton[][] boardButtons;
    private JLabel statusLabel;
    private JButton restartButton;
    private int selectedRow = -1;
    private int selectedCol = -1;
    
    // Composants de l'écran d'accueil
    private JPanel welcomePanel;
    private JTextField player1Field;
    private JTextField player2Field;
    private JButton playButton;
    
    // Panel du jeu
    private JPanel gamePanel;
    private JPanel boardPanel;
    private JPanel statusPanel;

    public GameGUI() {
        initializeWelcomeScreen();
        setVisible(true);
    }

    private void initializeWelcomeScreen() {
        setTitle("Jeu de Dame - Accueil");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(8, 24, 55));

        welcomePanel = new JPanel(new GridBagLayout());
        welcomePanel.setBackground(new Color(8, 24, 55));
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(new Color(248, 251, 255));
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 110, 220), 2),
            BorderFactory.createEmptyBorder(50, 60, 50, 60)
        ));
        cardPanel.setPreferredSize(new Dimension(780, 460));

        JLabel titleLabel = new JLabel("Jouer aux Dames en Ligne");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 38));
        titleLabel.setForeground(new Color(14, 61, 137));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(titleLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        JLabel subtitleLabel = new JLabel("Le jeu de dames classique avec une interface moderne");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 19));
        subtitleLabel.setForeground(new Color(82, 107, 153));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(subtitleLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JLabel infoLabel = new JLabel("Entrez les noms des deux joueurs puis cliquez sur Jouer.");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        infoLabel.setForeground(new Color(82, 107, 153));
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(infoLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 35)));

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(2, 1, 0, 25));
        formPanel.setBackground(new Color(248, 251, 255));

        JPanel player1Panel = new JPanel(new BorderLayout(0, 8));
        player1Panel.setBackground(new Color(248, 251, 255));
        JLabel player1Label = new JLabel("Nom du joueur blanc");
        player1Label.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        player1Label.setForeground(new Color(14, 61, 137));
        player1Field = new JTextField("Joueur 1");
        player1Field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        player1Field.setPreferredSize(new Dimension(280, 40));
        player1Field.setBackground(new Color(235, 240, 255));
        player1Field.setBorder(BorderFactory.createLineBorder(new Color(170, 195, 230), 1));
        player1Panel.add(player1Label, BorderLayout.NORTH);
        player1Panel.add(player1Field, BorderLayout.SOUTH);
        formPanel.add(player1Panel);

        JPanel player2Panel = new JPanel(new BorderLayout(0, 8));
        player2Panel.setBackground(new Color(248, 251, 255));
        JLabel player2Label = new JLabel("Nom du joueur noir");
        player2Label.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        player2Label.setForeground(new Color(14, 61, 137));
        player2Field = new JTextField("Joueur 2");
        player2Field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        player2Field.setPreferredSize(new Dimension(280, 40));
        player2Field.setBackground(new Color(235, 240, 255));
        player2Field.setBorder(BorderFactory.createLineBorder(new Color(170, 195, 230), 1));
        player2Panel.add(player2Label, BorderLayout.NORTH);
        player2Panel.add(player2Field, BorderLayout.SOUTH);
        formPanel.add(player2Panel);

        cardPanel.add(formPanel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 40)));

        playButton = new JButton("▶ Jouer");
        playButton.setFont(new Font("Segoe UI", Font.BOLD, 20));
        playButton.setBackground(new Color(0, 120, 215));
        playButton.setForeground(Color.WHITE);
        playButton.setFocusPainted(false);
        playButton.setBorder(BorderFactory.createEmptyBorder(14, 36, 14, 36));
        playButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        playButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startGame();
            }
        });
        cardPanel.add(playButton);

        welcomePanel.add(cardPanel);
        add(welcomePanel, BorderLayout.CENTER);
    }

    private void initializeGameGUI() {
        setTitle("Jeu de Dame - " + game.getPlayer1Name() + " vs " + game.getPlayer2Name());
        getContentPane().removeAll();
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(8, 24, 55));

        // Panel du plateau
        boardPanel = new JPanel(new GridLayout(8, 8, 4, 4));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        boardPanel.setBackground(new Color(8, 24, 55));
        boardButtons = new JButton[8][8];

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(86, 86));
                button.setFont(new Font("Segoe UI", Font.BOLD, 18));
                button.setFocusPainted(false);
                button.setBorder(BorderFactory.createLineBorder(new Color(15, 81, 170), 1));
                button.setOpaque(true);
                button.setContentAreaFilled(true);
                button.setHorizontalAlignment(SwingConstants.CENTER);
                button.setVerticalAlignment(SwingConstants.CENTER);

                // Couleur des cases blanc / bleu
                if ((row + col) % 2 == 0) {
                    button.setBackground(new Color(237, 244, 255)); // Blanc bleuâtre
                } else {
                    button.setBackground(new Color(10, 86, 188)); // Bleu foncé
                }

                final int r = row;
                final int c = col;
                button.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        handleSquareClick(r, c);
                    }
                });

                boardButtons[row][col] = button;
                boardPanel.add(button);
            }
        }

        add(boardPanel, BorderLayout.CENTER);

        // Panel d'état
        statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setBackground(new Color(8, 24, 55));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));
        statusLabel = new JLabel();
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        statusLabel.setForeground(new Color(240, 248, 255));
        statusPanel.add(statusLabel);

        restartButton = new JButton("Nouvelle Partie");
        restartButton.setFont(new Font("Arial", Font.PLAIN, 14));
        restartButton.setBackground(new Color(0, 102, 204));
        restartButton.setForeground(Color.WHITE);
        restartButton.setFocusPainted(false);
        restartButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                restartGame();
            }
        });
        statusPanel.add(restartButton);

        add(statusPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private void startGame() {
        String p1 = player1Field.getText().trim();
        String p2 = player2Field.getText().trim();
        
        if (p1.isEmpty()) p1 = "Joueur 1";
        if (p2.isEmpty()) p2 = "Joueur 2";
        
        game = new Game(p1, p2);
        initializeGameGUI();
        updateBoard();
        updateStatus();
        revalidate();
        repaint();
    }

    private void updateBoard() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                JButton button = boardButtons[row][col];
                Piece piece = game.getBoard().getPiece(row, col);

                if (piece != null) {
                    Color pieceColor = piece.getColor() == Piece.Color.BLANC ? Color.BLACK : new Color(0, 170, 90);
                    button.setIcon(new CircleIcon(pieceColor, piece.isDame()));
                    button.setText("");
                } else {
                    button.setIcon(null);
                    button.setText("");
                }

                // Réinitialiser la couleur de fond blanc / bleu
                if ((row + col) % 2 == 0) {
                    button.setBackground(new Color(241, 247, 255));
                } else {
                    button.setBackground(new Color(15, 81, 170));
                }
            }
        }

        // Mettre en évidence la pièce sélectionnée
        if (selectedRow != -1 && selectedCol != -1) {
            boardButtons[selectedRow][selectedCol].setBackground(Color.YELLOW);
        }

        // Mettre en évidence les mouvements valides
        List<Move> validMoves = game.getValidMoves();
        for (Move move : validMoves) {
            if (move.getFromRow() == selectedRow && move.getFromCol() == selectedCol) {
                boardButtons[move.getToRow()][move.getToCol()].setBackground(new Color(0, 204, 0)); // Vert
            }
        }
    }

    private void updateStatus() {
        String status = game.getPlayer1Name() + " (Blanc): " + game.countPieces(Piece.Color.BLANC) +
                       " | " + game.getPlayer2Name() + " (Noir): " + game.countPieces(Piece.Color.NOIR) +
                       " | Tour de: " + game.getCurrentPlayerName();

        if (game.isGameOver()) {
            status += " | GAGNANT: " + game.getWinnerName();
            restartButton.setEnabled(true);
        } else {
            restartButton.setEnabled(false);
        }

        statusLabel.setText(status);
    }

    private void handleSquareClick(int row, int col) {
        if (game.isGameOver()) {
            return;
        }

        Piece piece = game.getBoard().getPiece(row, col);

        if (selectedRow == -1 && selectedCol == -1) {
            // Première sélection
            if (piece != null && piece.getColor() == game.getCurrentPlayer()) {
                selectedRow = row;
                selectedCol = col;
                updateBoard();
            }
        } else {
            // Deuxième sélection - tentative de mouvement
            if (row == selectedRow && col == selectedCol) {
                // Désélectionner
                selectedRow = -1;
                selectedCol = -1;
                updateBoard();
            } else {
                // Tenter le mouvement
                Move move = new Move(selectedRow, selectedCol, row, col);
                if (game.makeMove(move)) {
                    selectedRow = -1;
                    selectedCol = -1;
                    updateBoard();
                    updateStatus();

                    if (game.isGameOver()) {
                        JOptionPane.showMessageDialog(this,
                            "Jeu terminé! Gagnant: " + game.getWinnerName(),
                            "Fin du jeu", JOptionPane.INFORMATION_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Mouvement invalide!", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void restartGame() {
        getContentPane().removeAll();
        initializeWelcomeScreen();
        revalidate();
        repaint();
    }

    private static class CircleIcon implements Icon {
        private final Color color;
        private final boolean king;
        private final int size = 42;

        public CircleIcon(Color color, boolean king) {
            this.color = color;
            this.king = king;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y, size, size);
            g2.setColor(color.darker());
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(x, y, size, size);
            if (king) {
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
                FontMetrics fm = g2.getFontMetrics();
                String symbol = "♔";
                int sx = x + (size - fm.stringWidth(symbol)) / 2;
                int sy = y + ((size - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(symbol, sx, sy);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new GameGUI();
            }
        });
    }
}