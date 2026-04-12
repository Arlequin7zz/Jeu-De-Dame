import java.awt.*;
import javax.swing.*;

public class GameGUI extends JFrame {
    private Game game;
    private JButton[][] boardButtons;
    private JLabel statusLabel;
    private JButton restartButton;
    private int selectedRow = -1;
    private int selectedCol = -1;
    
    private JTextArea historiqueArea; // L'historique des coups
    
    private JPanel welcomePanel;
    private JTextField player1Field;
    private JTextField player2Field;
    private JButton playButton;
    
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
        playButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        playButton.addActionListener(e -> startGame());
        cardPanel.add(playButton);

        welcomePanel.add(cardPanel);
        add(welcomePanel, BorderLayout.CENTER);
    }

    private void initializeGameGUI() {
        setTitle("Jeu de Dame - " + game.getPlayer1Name() + " vs " + game.getPlayer2Name());
        getContentPane().removeAll();
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(8, 24, 55));

        // Plateau central
        boardPanel = new JPanel(new GridLayout(8, 8, 4, 4));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        boardPanel.setBackground(new Color(8, 24, 55));
        boardButtons = new JButton[8][8];

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(86, 86));
                button.setFocusPainted(false);
                button.setBorder(BorderFactory.createLineBorder(new Color(15, 81, 170), 1));
                button.setOpaque(true);
                
                final int r = row;
                final int c = col;
                button.addActionListener(e -> handleSquareClick(r, c));

                boardButtons[row][col] = button;
                boardPanel.add(button);
            }
        }
        add(boardPanel, BorderLayout.CENTER);

        // Panneau Historique (à droite)
        JPanel historyPanel = new JPanel(new BorderLayout(0, 10));
        historyPanel.setBackground(new Color(8, 24, 55));
        historyPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 20));
        
        JLabel historyLabel = new JLabel("Historique des coups");
        historyLabel.setForeground(Color.WHITE);
        historyLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        historyLabel.setHorizontalAlignment(SwingConstants.CENTER);
        historyPanel.add(historyLabel, BorderLayout.NORTH);

        historiqueArea = new JTextArea(15, 20);
        historiqueArea.setEditable(false);
        historiqueArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        historiqueArea.setBackground(new Color(248, 251, 255));
        JScrollPane scrollPane = new JScrollPane(historiqueArea);
        historyPanel.add(scrollPane, BorderLayout.CENTER);
        add(historyPanel, BorderLayout.EAST);

        // Barre de statut en bas
        statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setBackground(new Color(8, 24, 55));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));
        statusLabel = new JLabel();
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        statusLabel.setForeground(new Color(240, 248, 255));
        statusPanel.add(statusLabel);

        restartButton = new JButton("Nouvelle Partie");
        restartButton.setBackground(new Color(0, 102, 204));
        restartButton.setForeground(Color.WHITE);
        restartButton.setFocusPainted(false);
        restartButton.addActionListener(e -> restartGame());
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
                    Color pieceColor = piece.getColor() == Piece.Color.BLANC ? Color.BLACK : new Color(0, 170, 90);
                    button.setIcon(new CircleIcon(pieceColor, piece.isDame()));
                } else {
                    button.setIcon(null);
                }

                if ((row + col) % 2 == 0) button.setBackground(new Color(241, 247, 255));
                else button.setBackground(new Color(15, 81, 170));
            }
        }

        if (selectedRow != -1 && selectedCol != -1) {
            boardButtons[selectedRow][selectedCol].setBackground(Color.YELLOW);
        }

        for (Move move : game.getValidMoves()) {
            if (move.getFromRow() == selectedRow && move.getFromCol() == selectedCol) {
                boardButtons[move.getToRow()][move.getToCol()].setBackground(new Color(0, 204, 0));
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

    private void updateHistory() {
        historiqueArea.setText("");
        int numero = 1;
        for (Move m : game.getHistoriqueCoups()) {
            String typeCoup = m.isCapture() ? " (Capture !)" : "";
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
                g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
                FontMetrics fm = g2.getFontMetrics();
                
                // LE SYMBOLE CORRIGE DE LA DAME EST ICI
                String symbol = "\u2654"; 
                
                int sx = x + (size - fm.stringWidth(symbol)) / 2;
                int sy = y + ((size - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(symbol, sx, sy);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() { return size; }
        @Override
        public int getIconHeight() { return size; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameGUI());
    }
}