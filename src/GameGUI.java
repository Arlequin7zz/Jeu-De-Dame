import java.awt.*;
import javax.swing.*;

public class GameGUI extends JFrame {
    private Game game;
    private JButton[][] boardButtons;
    private JLabel statusLabel;
    private JButton restartButton;
    private int selectedRow = -1;
    private int selectedCol = -1;
    
    private JTextArea historiqueArea;
    
    private JPanel welcomePanel;
    private JTextField player1Field;
    private JTextField player2Field;
    private JButton playButton;
    
    private JPanel boardPanel;
    private JPanel statusPanel;

    // --- COULEURS THEME ENFANT ---
    private final Color COLOR_BG = new Color(240, 248, 255); // Bleu très clair (AliceBlue)
    private final Color COLOR_BOARD_LIGHT = new Color(255, 250, 205); // Jaune citron pastel
    private final Color COLOR_BOARD_DARK = new Color(135, 206, 235); // Bleu ciel clair
    private final Color COLOR_P1 = new Color(255, 105, 180); // Rose vif
    private final Color COLOR_P2 = new Color(50, 205, 50); // Vert pomme

    public GameGUI() {
        initializeWelcomeScreen();
        setVisible(true);
    }

    private void initializeWelcomeScreen() {
        setTitle("Le Damier Magique !");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_BG);

        welcomePanel = new JPanel(new GridBagLayout());
        welcomePanel.setBackground(COLOR_BG);
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 165, 0), 4, true), // Bordure orange arrondie
            BorderFactory.createEmptyBorder(50, 60, 50, 60)
        ));
        cardPanel.setPreferredSize(new Dimension(780, 460));

        JLabel titleLabel = new JLabel("🌟 Le Damier Magique 🌟");
        titleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 42)); // Police plus ludique
        titleLabel.setForeground(new Color(255, 140, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(titleLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JLabel subtitleLabel = new JLabel("Amuse-toi bien et deviens un champion de la stratégie !");
        subtitleLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 20));
        subtitleLabel.setForeground(new Color(100, 149, 237));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(subtitleLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 35)));

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(2, 1, 0, 25));
        formPanel.setBackground(Color.WHITE);

        JPanel player1Panel = new JPanel(new BorderLayout(0, 8));
        player1Panel.setBackground(Color.WHITE);
        JLabel player1Label = new JLabel("🦄 Nom de l'Équipe Rose :");
        player1Label.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
        player1Label.setForeground(COLOR_P1);
        player1Field = new JTextField("Équipe Rose");
        player1Field.setFont(new Font("Comic Sans MS", Font.PLAIN, 15));
        player1Field.setPreferredSize(new Dimension(280, 45));
        player1Panel.add(player1Label, BorderLayout.NORTH);
        player1Panel.add(player1Field, BorderLayout.SOUTH);
        formPanel.add(player1Panel);

        JPanel player2Panel = new JPanel(new BorderLayout(0, 8));
        player2Panel.setBackground(Color.WHITE);
        JLabel player2Label = new JLabel("🦖 Nom de l'Équipe Verte :");
        player2Label.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
        player2Label.setForeground(COLOR_P2);
        player2Field = new JTextField("Équipe Verte");
        player2Field.setFont(new Font("Comic Sans MS", Font.PLAIN, 15));
        player2Field.setPreferredSize(new Dimension(280, 45));
        player2Panel.add(player2Label, BorderLayout.NORTH);
        player2Panel.add(player2Field, BorderLayout.SOUTH);
        formPanel.add(player2Panel);

        cardPanel.add(formPanel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 40)));

        playButton = new JButton("▶ C'EST PARTI !");
        playButton.setFont(new Font("Comic Sans MS", Font.BOLD, 24));
        playButton.setBackground(new Color(255, 215, 0)); // Jaune or
        playButton.setForeground(new Color(139, 69, 19)); // Marron
        playButton.setFocusPainted(false);
        playButton.setBorder(BorderFactory.createEmptyBorder(15, 40, 15, 40));
        playButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        playButton.addActionListener(e -> startGame());
        cardPanel.add(playButton);

        welcomePanel.add(cardPanel);
        add(welcomePanel, BorderLayout.CENTER);
    }

    private void initializeGameGUI() {
        setTitle("Le Damier Magique - " + game.getPlayer1Name() + " VS " + game.getPlayer2Name());
        getContentPane().removeAll();
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_BG);

        boardPanel = new JPanel(new GridLayout(8, 8, 2, 2));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        boardPanel.setBackground(COLOR_BG);
        boardButtons = new JButton[8][8];

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(80, 80));
                button.setFocusPainted(false);
                button.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
                button.setOpaque(true);
                
                final int r = row;
                final int c = col;
                button.addActionListener(e -> handleSquareClick(r, c));

                boardButtons[row][col] = button;
                boardPanel.add(button);
            }
        }
        add(boardPanel, BorderLayout.CENTER);

        JPanel historyPanel = new JPanel(new BorderLayout(0, 10));
        historyPanel.setBackground(COLOR_BG);
        historyPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 15));
        
        JLabel historyLabel = new JLabel("📜 Le Carnet d'Aventures");
        historyLabel.setForeground(new Color(70, 130, 180));
        historyLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
        historyLabel.setHorizontalAlignment(SwingConstants.CENTER);
        historyPanel.add(historyLabel, BorderLayout.NORTH);

        historiqueArea = new JTextArea(15, 20);
        historiqueArea.setEditable(false);
        historiqueArea.setFont(new Font("Comic Sans MS", Font.PLAIN, 14));
        historiqueArea.setBackground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(historiqueArea);
        historyPanel.add(scrollPane, BorderLayout.CENTER);
        add(historyPanel, BorderLayout.EAST);

        statusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        statusPanel.setBackground(Color.WHITE);
        statusPanel.setBorder(BorderFactory.createLineBorder(new Color(135, 206, 235), 3));
        statusLabel = new JLabel();
        statusLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
        statusLabel.setForeground(new Color(70, 130, 180));
        statusPanel.add(statusLabel);

        restartButton = new JButton("🔄 Rejouer");
        restartButton.setFont(new Font("Comic Sans MS", Font.BOLD, 14));
        restartButton.setBackground(new Color(255, 165, 0));
        restartButton.setForeground(Color.WHITE);
        restartButton.setFocusPainted(false);
        restartButton.addActionListener(e -> restartGame());
        statusPanel.add(Box.createHorizontalStrut(20));
        statusPanel.add(restartButton);

        add(statusPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private void startGame() {
        game = new Game(player1Field.getText(), player2Field.getText());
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
                    Color pieceColor = piece.getColor() == Piece.Color.BLANC ? COLOR_P1 : COLOR_P2;
                    button.setIcon(new CircleIcon(pieceColor, piece.isDame()));
                } else {
                    button.setIcon(null);
                }

                if ((row + col) % 2 == 0) button.setBackground(COLOR_BOARD_LIGHT);
                else button.setBackground(COLOR_BOARD_DARK);
            }
        }

        if (selectedRow != -1 && selectedCol != -1) {
            boardButtons[selectedRow][selectedCol].setBackground(Color.YELLOW);
        }

        for (Move move : game.getValidMoves()) {
            if (move.getFromRow() == selectedRow && move.getFromCol() == selectedCol) {
                // Indicateur de mouvement possible en Vert Fluo
                boardButtons[move.getToRow()][move.getToCol()].setBackground(new Color(173, 255, 47));
            }
        }
    }

    private void updateStatus() {
        String status = game.getPlayer1Name() + " : " + game.countPieces(Piece.Color.BLANC) + " 🦄" +
                        "   |   " + game.getPlayer2Name() + " : " + game.countPieces(Piece.Color.NOIR) + " 🦖" +
                        "   |   C'est à " + game.getCurrentPlayerName() + " de jouer !";

        if (game.isGameOver()) {
            status = "🏆 BRAVO " + game.getWinnerName() + " ! Tu as gagné ! 🏆";
            restartButton.setEnabled(true);
        } else {
            restartButton.setEnabled(false);
        }
        statusLabel.setText(status);
    }

    private void updateHistory() {
        historiqueArea.setText("");
        int numero = 1;
        for (Move m : game.getHistoriqueCoups()) {
            String typeCoup = m.isCapture() ? " (Miam ! 🍬)" : " (Avance 🐾)";
            historiqueArea.append(numero + ". " + m.toString() + typeCoup + "\n");
            numero++;
        }
        historiqueArea.setCaretPosition(historiqueArea.getDocument().getLength());
    }

    private void handleSquareClick(int row, int col) {
        if (game.isGameOver()) return;

        Piece piece = game.getBoard().getPiece(row, col);

        if (selectedRow == -1 && selectedCol == -1) {
            if (piece != null && piece.getColor() == game.getCurrentPlayer()) {
                selectedRow = row; selectedCol = col;
                updateBoard();
            }
        } else {
            if (row == selectedRow && col == selectedCol) {
                selectedRow = -1; selectedCol = -1;
                updateBoard();
            } else {
                Move move = new Move(selectedRow, selectedCol, row, col);
                if (game.makeMove(move)) {
                    selectedRow = -1; selectedCol = -1;
                    updateBoard();
                    updateStatus();
                    updateHistory();

                    if (game.isGameOver()) {
                        JOptionPane.showMessageDialog(this,
                            "Félicitations " + game.getWinnerName() + " ! Tu es le grand gagnant !",
                            "🎉 Victoire ! 🎉", JOptionPane.INFORMATION_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Oups ! Tu ne peux pas aller là.", "Coup invalide", JOptionPane.WARNING_MESSAGE);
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
        private final int size = 50; // Pions un peu plus gros

        public CircleIcon(Color color, boolean king) {
            this.color = color;
            this.king = king;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Dessin du pion avec une ombre pour faire "jouet"
            g2.setColor(color.darker().darker());
            g2.fillOval(x + 2, y + 4, size, size);
            
            g2.setColor(color);
            g2.fillOval(x, y, size, size);
            
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(3));
            g2.drawOval(x + 5, y + 5, size - 10, size - 10);
            
            // Si c'est une dame, on dessine une belle étoile !
            if (king) {
                g2.setColor(Color.YELLOW);
                g2.setFont(new Font("Segoe UI Emoji", Font.BOLD, 26));
                FontMetrics fm = g2.getFontMetrics();
                String symbol = "⭐"; 
                int sx = x + (size - fm.stringWidth(symbol)) / 2;
                int sy = y + ((size - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(symbol, sx, sy);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() { return size + 5; }
        @Override
        public int getIconHeight() { return size + 5; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameGUI());
    }
}