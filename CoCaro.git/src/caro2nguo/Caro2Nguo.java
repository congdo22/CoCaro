import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Caro2Nguo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CaroFrame().setVisible(true);
        });
    }
}

class CaroFrame extends JFrame {
    private CaroBoard board;
    private JButton btnReset, btnSave, btnLoad;
    private JLabel status;

    CaroFrame() {
        setTitle("Cờ Caro - 2 Người Chơi");
        setSize(720, 780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        board = new CaroBoard(15);
        add(board, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));

        btnReset = new JButton("Reset");
        btnSave  = new JButton("Save");
        btnLoad  = new JButton("Load");
        status   = new JLabel("Lượt: X");

        bottom.add(btnReset);
        bottom.add(btnSave);
        bottom.add(btnLoad);
        bottom.add(status);

        add(bottom, BorderLayout.SOUTH);

        btnReset.addActionListener(e -> {
            board.reset();
            status.setText("Lượt: X");
        });

        btnSave.addActionListener(e -> board.saveToFile());
        btnLoad.addActionListener(e -> board.loadFromFile());

        board.setStatusListener(s -> status.setText(s));
    }
}

class CaroBoard extends JPanel {
    private final int size;
    private final int cell = 40;
    private final int margin = 20;

    private int[][] board;
    private boolean xTurn = true;
    private boolean finished = false;

    private java.util.function.Consumer<String> statusListener;

    CaroBoard(int size) {
        this.size = size;
        board = new int[size][size];

        setPreferredSize(new Dimension(margin * 2 + size * cell,
                                       margin * 2 + size * cell));
        setBackground(Color.WHITE);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (finished) return;

                int mx = e.getX() - margin;
                int my = e.getY() - margin;
                int c = mx / cell;
                int r = my / cell;

                if (r < 0 || r >= size || c < 0 || c >= size) return;
                if (board[r][c] != 0) return;

                board[r][c] = xTurn ? 1 : 2;
                repaint();

                if (checkWin(r, c, board[r][c])) {
                    finished = true;
                    String winner = xTurn ? "X" : "O";
                    if (statusListener != null) statusListener.accept("Người thắng: " + winner);
                    JOptionPane.showMessageDialog(null, "Người thắng: " + winner);
                    return;
                }

                xTurn = !xTurn;
                if (statusListener != null) statusListener.accept("Lượt: " + (xTurn ? "X" : "O"));
            }
        });
    }

    void setStatusListener(java.util.function.Consumer<String> listener) {
        this.statusListener = listener;
    }

    void reset() {
        board = new int[size][size];
        finished = false;
        xTurn = true;
        repaint();
    }

    // ==========================
    // SAVE GAME
    // ==========================
    void saveToFile() {
        try {
            java.io.PrintWriter pw = new java.io.PrintWriter("caro_save.txt");

            pw.println(xTurn ? "X" : "O");
            pw.println(size);

            for (int r = 0; r < size; r++) {
                for (int c = 0; c < size; c++) {
                    pw.print(board[r][c] + " ");
                }
                pw.println();
            }

            pw.close();
            JOptionPane.showMessageDialog(this, "Đã lưu game!");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi lưu!");
        }
    }

    // ==========================
    // LOAD GAME
    // ==========================
    void loadFromFile() {
        try {
            java.io.File file = new java.io.File("caro_save.txt");
            if (!file.exists()) {
                JOptionPane.showMessageDialog(this, "Chưa có file lưu!");
                return;
            }

            java.util.Scanner sc = new java.util.Scanner(file);

            String turn = sc.nextLine();
            xTurn = turn.equals("X");

            int n = Integer.parseInt(sc.nextLine());
            board = new int[n][n];

            for (int r = 0; r < n; r++) {
                for (int c = 0; c < n; c++) {
                    board[r][c] = sc.nextInt();
                }
            }

            sc.close();
            finished = false;

            if (statusListener != null)
                statusListener.accept("Lượt: " + (xTurn ? "X" : "O"));

            repaint();
            JOptionPane.showMessageDialog(this, "Đã tải game!");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tải!");
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        for (int i = 0; i <= size; i++) {
            g2.drawLine(margin + i * cell, margin,
                        margin + i * cell, margin + size * cell);

            g2.drawLine(margin, margin + i * cell,
                        margin + size * cell, margin + i * cell);
        }

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (board[r][c] == 1) drawX(g2, r, c);
                else if (board[r][c] == 2) drawO(g2, r, c);
            }
        }
    }

    private void drawX(Graphics2D g2, int r, int c) {
        int x = margin + c * cell;
        int y = margin + r * cell;
        g2.setColor(Color.BLUE);
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(x + 5, y + 5, x + cell - 5, y + cell - 5);
        g2.drawLine(x + 5, y + cell - 5, x + cell - 5, y + 5);
    }

    private void drawO(Graphics2D g2, int r, int c) {
        int x = margin + c * cell;
        int y = margin + r * cell;
        g2.setColor(Color.RED);
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(x + 5, y + 5, cell - 10, cell - 10);
    }

    private boolean checkWin(int r, int c, int player) {
        return checkDir(r, c, player, 1, 0)
            || checkDir(r, c, player, 0, 1)
            || checkDir(r, c, player, 1, 1)
            || checkDir(r, c, player, 1, -1);
    }

    private boolean checkDir(int r, int c, int player, int dr, int dc) {
        int count = 1;

        int rr = r + dr, cc = c + dc;
        while (inBoard(rr, cc) && board[rr][cc] == player) {
            count++;
            rr += dr; cc += dc;
        }

        rr = r - dr; cc = c - dc;
        while (inBoard(rr, cc) && board[rr][cc] == player) {
            count++;
            rr -= dr; cc -= dc;
        }

        return count >= 5;
    }

    private boolean inBoard(int r, int c) {
        return r >= 0 && r < size && c >= 0 && c < size;
    }
}
