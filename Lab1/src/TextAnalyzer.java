import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.util.*;
import java.util.regex.*;

public class TextAnalyzer extends JFrame {

    private final JTextArea resultArea;
    private final JButton selectFileButton;

    public TextAnalyzer() {
        setTitle("Аналізатор тексту");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(780, 580);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Верхня панель з кнопкою
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        selectFileButton = new JButton("Обрати текстовий файл");
        selectFileButton.setFont(new Font("Consolas", Font.PLAIN, 16));
        selectFileButton.setPreferredSize(new Dimension(280, 50));
        topPanel.add(selectFileButton);

        // Область результатів
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setMargin(new Insets(12, 15, 12, 15));

        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Обробник кнопки
        selectFileButton.addActionListener(this::selectAndAnalyzeFile);

        setVisible(true);
    }

    private void selectAndAnalyzeFile(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Оберіть текстовий файл");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Текстові файли (*.txt)", "txt"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                String content = readFile(selectedFile);
                String analysis = analyzeText(content, selectedFile.getName());
                resultArea.setText(analysis);
            } catch (IOException ex) {
                resultArea.setText("Помилка при читанні файлу:\n" + ex.getMessage());
            }
        }
    }

    private String readFile(File file) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    private String analyzeText(String text, String fileName) {
        StringBuilder result = new StringBuilder();
        result.append("Файл: ").append(fileName).append("\n\n");

        // Слова (з урахуванням роздільників)
        String[] words = text.split("\\s+");
        int totalWords = 0;
        for (String w : words) {
            if (!w.trim().isEmpty()) totalWords++;
        }

        // Унікальні слова + частота
        Set<String> uniqueWords = new HashSet<>();
        Map<String, Integer> frequency = new HashMap<>();

        Pattern wordPattern = Pattern.compile("\\p{L}+");
        Matcher matcher = wordPattern.matcher(text.toLowerCase());

        while (matcher.find()) {
            String word = matcher.group();
            uniqueWords.add(word);
            frequency.merge(word, 1, Integer::sum);
        }
        int originalWords = uniqueWords.size();

        // Речення
        int sentences = 0;
        Pattern sentenceEnd = Pattern.compile("[.!?]+");
        Matcher sentMatcher = sentenceEnd.matcher(text);
        while (sentMatcher.find()) {
            sentences++;
        }
        if (sentences == 0 && !text.trim().isEmpty()) sentences = 1;

        // Знаки пунктуації
        int punctuation = 0;
        Pattern punct = Pattern.compile("[\\p{Punct}&&[^\\s]]");
        Matcher punctMatcher = punct.matcher(text);
        while (punctMatcher.find()) punctuation++;

        // Середні значення
        double totalLength = 0;
        int validWords = 0;
        for (String word : frequency.keySet()) {
            totalLength += word.length() * frequency.get(word);
            validWords += frequency.get(word);
        }
        double avgWordLength = validWords > 0 ? totalLength / validWords : 0;
        double avgSentenceLength = sentences > 0 ? (double) validWords / sentences : 0;

        java.util.List<Map.Entry<String, Integer>> topWords =
                new ArrayList<>(frequency.entrySet());

        topWords.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        result.append("Кількість усіх слів:              ").append(totalWords).append("\n");
        result.append("Кількість унікальних слів:       ").append(originalWords).append("\n");
        result.append("Кількість речень:                ").append(sentences).append("\n");
        result.append("Кількість знаків пунктуації:     ").append(punctuation).append("\n");
        result.append("Середня довжина слова:           ").append(String.format("%.2f", avgWordLength)).append("\n");
        result.append("Середня довжина речення (слів):  ").append(String.format("%.2f", avgSentenceLength)).append("\n\n");

        result.append("Найчастіші 10 слів:\n");
        for (int i = 0; i < Math.min(10, topWords.size()); i++) {
            Map.Entry<String, Integer> entry = topWords.get(i);
            result.append(String.format("%2d. %-20s  —  %d разів\n",
                    i + 1, entry.getKey(), entry.getValue()));
        }

        return result.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new TextAnalyzer();
        });
    }
}