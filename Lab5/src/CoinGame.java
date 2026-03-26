import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Random;

public class CoinGame extends JFrame {
    private int coins;
    private boolean userTurn;
    private JLabel statusLabel;
    private JButton take1Button, take2Button;
    private Random random = new Random();

    public CoinGame() {
        setTitle("Гра в монети");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(statusLabel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        take1Button = new JButton("Взяти 1");
        take2Button = new JButton("Взяти 2");
        buttonPanel.add(take1Button);
        buttonPanel.add(take2Button);
        add(buttonPanel, BorderLayout.SOUTH);

        take1Button.addActionListener(e -> makeUserMove(1));
        take2Button.addActionListener(e -> makeUserMove(2));

        startNewGame();
    }

    private void startNewGame() {
        coins = random.nextInt(16) + 5; // Випадково від 5 до 20
        userTurn = random.nextBoolean();

        updateStatus();
        toggleButtons(userTurn);

        if (!userTurn) {
            makeComputerMove();
        }
    }

    private void updateStatus() {
        statusLabel.setText("Монет залишилось: " + coins + ". Хід: " + (userTurn ? "Ваш" : "Комп'ютера"));
    }

    private void toggleButtons(boolean enable) {
        take1Button.setEnabled(enable && coins >= 1);
        take2Button.setEnabled(enable && coins >= 2);
    }

    private void makeUserMove(int num) {
        if (num > coins || num < 1 || num > 2) return;

        coins -= num;
        checkWin();

        userTurn = false;
        updateStatus();
        toggleButtons(false);

        if (coins > 0) {
            makeComputerMove();
        }
    }

    private void makeComputerMove() {
        updateStatus(); // Показуємо, що хід комп'ютера

        // Оптимальний алгоритм: брати так, щоб лишалось число, яке ділиться на 3
        int take;
        int mod = coins % 3;
        if (mod == 0) {
            take = random.nextInt(2) + 1; // Випадково, бо програшна позиція
        } else {
            take = mod; // Залишаємо кратне 3
        }

        if (take > coins) take = coins; // Захист

        coins -= take;
        statusLabel.setText("Комп'ютер взяв " + take + ". Монет: " + coins);

        checkWin();

        userTurn = true;
        updateStatus();
        toggleButtons(true);
    }

    private void checkWin() {
        if (coins <= 0) {
            String winner = userTurn ? "Ви" : "Комп'ютер";
            JOptionPane.showMessageDialog(this, winner + " виграв(ла)!");
            startNewGame();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new CoinGame().setVisible(true);
        });
    }
}