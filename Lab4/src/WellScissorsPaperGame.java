import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.*;
import javax.swing.Timer;

public class WellScissorsPaperGame extends JFrame {
    private int numSessions;
    private int currentSession = 0;
    private int userWins = 0;
    private int computerWins = 0;
    private String computerMode = "Випадковий";

    private JLabel statusLabel;
    private JButton wellButton, scissorsButton, paperButton;
    private JButton startButton, statsButton;
    private JComboBox<String> modeComboBox;
    private JTextField sessionsField;

    private Map<String, Integer> userChoicesCurrent = new HashMap<>(); // Для режиму 2
    private Map<String, Integer> userChoicesHistory = new HashMap<>(); // Для режиму 3

    private static final String FILE_NAME = "game_history.txt";

    private enum Choice { WELL, SCISSORS, PAPER }

    public WellScissorsPaperGame() {
        setTitle("Гра: Криниця-Ножиці-Папір");
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Верхня панель: налаштування
        JPanel setupPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        setupPanel.add(new JLabel("Кількість сеансів:"));
        sessionsField = new JTextField("5");
        setupPanel.add(sessionsField);

        setupPanel.add(new JLabel("Режим комп'ютера:"));
        String[] modes = {"Випадковий", "З урахуванням поточного сеансу", "З урахуванням історії"};
        modeComboBox = new JComboBox<>(modes);
        setupPanel.add(modeComboBox);

        startButton = new JButton("Почати гру");
        setupPanel.add(startButton);

        statsButton = new JButton("Переглянути статистику");
        setupPanel.add(statsButton);

        add(setupPanel, BorderLayout.NORTH);

        // Центральна панель: статус
        statusLabel = new JLabel("Натисніть 'Почати гру' для початку.", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        add(statusLabel, BorderLayout.CENTER);

        // Нижня панель: вибір користувача (спочатку прихована)
        JPanel choicePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        wellButton = new JButton("Криниця");
        scissorsButton = new JButton("Ножиці");
        paperButton = new JButton("Папір");
        choicePanel.add(wellButton);
        choicePanel.add(scissorsButton);
        choicePanel.add(paperButton);
        add(choicePanel, BorderLayout.SOUTH);

        hideChoiceButtons();

        startButton.addActionListener(e -> startGame());
        statsButton.addActionListener(e -> showStatistics());
        wellButton.addActionListener(e -> playRound(Choice.WELL));
        scissorsButton.addActionListener(e -> playRound(Choice.SCISSORS));
        paperButton.addActionListener(e -> playRound(Choice.PAPER));

        loadHistory();
    }

    private void startGame() {
        try {
            numSessions = Integer.parseInt(sessionsField.getText());
            if (numSessions <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Введіть додатне ціле число сеансів!");
            return;
        }

        computerMode = (String) modeComboBox.getSelectedItem();
        currentSession = 0;
        userWins = 0;
        computerWins = 0;
        userChoicesCurrent.clear();

        startNextSession();
    }

    private void startNextSession() {
        currentSession++;
        if (currentSession > numSessions) {
            endGame();
            return;
        }

        statusLabel.setText("Сеанс " + currentSession + "/" + numSessions + ". Оберіть знак:");
        showChoiceButtons();
    }

    private void playRound(Choice userChoice) {
        // Оновлюємо статистику виборів
        String choiceStr = userChoice.toString();
        userChoicesCurrent.put(choiceStr, userChoicesCurrent.getOrDefault(choiceStr, 0) + 1);
        userChoicesHistory.put(choiceStr, userChoicesHistory.getOrDefault(choiceStr, 0) + 1);

        // Хід комп'ютера
        Choice computerChoice = getComputerChoice();

        // Визначення переможця
        if (userChoice == computerChoice) {
            statusLabel.setText("Нічия! Граємо ще раз.");
            return; // Повторюємо раунд
        }

        boolean userWon = false;
        if (userChoice == Choice.WELL && computerChoice == Choice.SCISSORS) userWon = true;
        else if (userChoice == Choice.SCISSORS && computerChoice == Choice.PAPER) userWon = true;
        else if (userChoice == Choice.PAPER && computerChoice == Choice.WELL) userWon = true;

        String result = userWon ? "Ви перемогли!" : "Комп'ютер переміг!";
        statusLabel.setText(result + " Ваш хід: " + userChoice + ", Комп'ютер: " + computerChoice);

        if (userWon) userWins++;
        else computerWins++;

        // Запис у файл
        saveToFile(userChoice, computerChoice, userWon ? "user" : "computer");

        hideChoiceButtons();
        Timer timer = new Timer(2000, e -> startNextSession());
        timer.setRepeats(false);
        timer.start();
    }

    private Choice getComputerChoice() {
        if (computerMode.equals("Випадковий")) {
            return Choice.values()[(int) (Math.random() * 3)];
        } else {
            Map<String, Integer> choices = computerMode.equals("З урахуванням поточного сеансу")
                    ? userChoicesCurrent : userChoicesHistory;

            if (choices.isEmpty()) return Choice.values()[(int) (Math.random() * 3)];

            // Знаходимо найчастіший вибір користувача
            String mostFrequent = Collections.max(choices.entrySet(), Map.Entry.comparingByValue()).getKey();

            // Обираємо контр-хід
            if (mostFrequent.equals("WELL")) return Choice.PAPER;
            if (mostFrequent.equals("SCISSORS")) return Choice.WELL;
            return Choice.SCISSORS; // для PAPER
        }
    }

    private void endGame() {
        statusLabel.setText("Гра завершена! Ваші перемоги: " + userWins + ", Комп'ютера: " + computerWins);
    }

    private void showStatistics() {
        int totalUserWins = 0, totalComputerWins = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts[3].equals("user")) totalUserWins++;
                else totalComputerWins++;
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Файл статистики не знайдено.");
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Загальна статистика:\nПеремог користувача: " + totalUserWins +
                        "\nПеремог комп'ютера: " + totalComputerWins);
    }

    private void saveToFile(Choice user, Choice computer, String winner) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            bw.write(currentSession + "," + user + "," + computer + "," + winner);
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadHistory() {
        userChoicesHistory.put("WELL", 0);
        userChoicesHistory.put("SCISSORS", 0);
        userChoicesHistory.put("PAPER", 0);

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                String userChoice = parts[1];
                userChoicesHistory.put(userChoice, userChoicesHistory.get(userChoice) + 1);
            }
        } catch (IOException ignored) {}
    }

    private void showChoiceButtons() {
        wellButton.setVisible(true);
        scissorsButton.setVisible(true);
        paperButton.setVisible(true);
    }

    private void hideChoiceButtons() {
        wellButton.setVisible(false);
        scissorsButton.setVisible(false);
        paperButton.setVisible(false);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new WellScissorsPaperGame().setVisible(true);
        });
    }
}