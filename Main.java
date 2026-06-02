import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class Main extends JFrame {

    private JTextArea inputArea;
    private JTextArea outputArea;
    private JButton summarizeButton;

    public Main() {
        setTitle("News Summarizer");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JLabel title = new JLabel("📰 News Summarizer", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));

        inputArea = new JTextArea();
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);

        outputArea = new JTextArea();
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setEditable(false);

        summarizeButton = new JButton("Generate Summary");

        summarizeButton.addActionListener(e -> generateSummary());

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));

        JScrollPane inputScroll = new JScrollPane(inputArea);
        JScrollPane outputScroll = new JScrollPane(outputArea);

        inputScroll.setBorder(BorderFactory.createTitledBorder("Paste News Article"));
        outputScroll.setBorder(BorderFactory.createTitledBorder("Summary"));

        centerPanel.add(inputScroll);
        centerPanel.add(outputScroll);

        panel.add(title, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(summarizeButton, BorderLayout.SOUTH);

        add(panel);
        setVisible(true);
    }

    private void generateSummary() {

        String article = inputArea.getText().trim();

        if (article.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a news article.");
            return;
        }

        String[] sentences = article.split("(?<=[.!?])\\s+");

        Map<String, Integer> wordFrequency = new HashMap<>();

        for (String sentence : sentences) {

            String[] words = sentence.toLowerCase()
                    .replaceAll("[^a-z ]", "")
                    .split("\\s+");

            for (String word : words) {

                if (word.length() > 2) {
                    wordFrequency.put(word,
                            wordFrequency.getOrDefault(word, 0) + 1);
                }
            }
        }

        Map<String, Integer> sentenceScores = new LinkedHashMap<>();

        for (String sentence : sentences) {

            int score = 0;

            String[] words = sentence.toLowerCase()
                    .replaceAll("[^a-z ]", "")
                    .split("\\s+");

            for (String word : words) {
                score += wordFrequency.getOrDefault(word, 0);
            }

            sentenceScores.put(sentence, score);
        }

        List<Map.Entry<String, Integer>> ranked =
                new ArrayList<>(sentenceScores.entrySet());

        ranked.sort((a, b) -> b.getValue() - a.getValue());

        StringBuilder summary = new StringBuilder();

        int limit = Math.min(3, ranked.size());

        for (int i = 0; i < limit; i++) {
            summary.append(ranked.get(i).getKey()).append("\n\n");
        }

        outputArea.setText(summary.toString());
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(Main::new);
    }
}