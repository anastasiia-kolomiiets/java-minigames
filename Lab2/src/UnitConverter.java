import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

public class UnitConverter extends JFrame {
    private JComboBox<String> categoryComboBox;
    private JComboBox<String> fromUnitComboBox;
    private JComboBox<String> toUnitComboBox;
    private JTextField inputField;
    private JLabel resultLabel;
    private JButton convertButton;

    // Мапи для одиниць і коефіцієнтів конвертації
    private final Map<String, String[]> unitsMap = new HashMap<>();
    private final Map<String, Map<String, Double>> conversionFactors = new HashMap<>();

    public UnitConverter() {
        setTitle("Конвертер одиниць вимірювання");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 300);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Ініціалізація одиниць і коефіцієнтів
        initUnitsAndFactors();

        // Категорія
        JLabel categoryLabel = new JLabel("Величина:");
        gbc.gridx = 0; gbc.gridy = 0;
        add(categoryLabel, gbc);

        categoryComboBox = new JComboBox<>(unitsMap.keySet().toArray(new String[0]));
        gbc.gridx = 1; gbc.gridy = 0;
        add(categoryComboBox, gbc);

        // З одиниці
        JLabel fromLabel = new JLabel("З:");
        gbc.gridx = 0; gbc.gridy = 1;
        add(fromLabel, gbc);

        fromUnitComboBox = new JComboBox<>();
        gbc.gridx = 1; gbc.gridy = 1;
        add(fromUnitComboBox, gbc);

        // В одиницю
        JLabel toLabel = new JLabel("В:");
        gbc.gridx = 0; gbc.gridy = 2;
        add(toLabel, gbc);

        toUnitComboBox = new JComboBox<>();
        gbc.gridx = 1; gbc.gridy = 2;
        add(toUnitComboBox, gbc);

        // Ввід
        JLabel inputLabel = new JLabel("Значення:");
        gbc.gridx = 0; gbc.gridy = 3;
        add(inputLabel, gbc);

        inputField = new JTextField(15);
        gbc.gridx = 1; gbc.gridy = 3;
        add(inputField, gbc);

        // Кнопка
        convertButton = new JButton("Конвертувати");
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        add(convertButton, gbc);

        // Результат
        resultLabel = new JLabel("Результат: ");
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        add(resultLabel, gbc);

        // Обробники
        categoryComboBox.addActionListener(e -> updateUnits());
        convertButton.addActionListener(e -> convert());
        updateUnits(); // Початкове оновлення

        setVisible(true);
    }

    private void initUnitsAndFactors() {
        // Час: SI - секунди
        unitsMap.put("Час", new String[]{"секунди (SI)", "хвилини", "години", "дні"});
        Map<String, Double> timeFactors = new HashMap<>();
        timeFactors.put("секунди (SI)", 1.0);
        timeFactors.put("хвилини", 60.0);
        timeFactors.put("години", 3600.0);
        timeFactors.put("дні", 86400.0);
        conversionFactors.put("Час", timeFactors);

        // Відстань: SI - метри
        unitsMap.put("Відстань", new String[]{"метри (SI)", "фути", "милі", "ярди"});
        Map<String, Double> distanceFactors = new HashMap<>();
        distanceFactors.put("метри (SI)", 1.0);
        distanceFactors.put("фути", 0.3048);
        distanceFactors.put("милі", 1609.34);
        distanceFactors.put("ярди", 0.9144);
        conversionFactors.put("Відстань", distanceFactors);

        // Швидкість: SI - м/с
        unitsMap.put("Швидкість", new String[]{"м/с (SI)", "км/год", "милі/год"});
        Map<String, Double> speedFactors = new HashMap<>();
        speedFactors.put("м/с (SI)", 1.0);
        speedFactors.put("км/год", 1.0 / 3.6);
        speedFactors.put("милі/год", 1.0 / 2.23694);
        conversionFactors.put("Швидкість", speedFactors);

        // Маса: SI - кг
        unitsMap.put("Маса", new String[]{"кілограми (SI)", "фунти", "унції"});
        Map<String, Double> massFactors = new HashMap<>();
        massFactors.put("кілограми (SI)", 1.0);
        massFactors.put("фунти", 0.453592);
        massFactors.put("унції", 0.0283495);
        conversionFactors.put("Маса", massFactors);

        // Площа: SI - м²
        unitsMap.put("Площа", new String[]{"м² (SI)", "акри", "кв. фути"});
        Map<String, Double> areaFactors = new HashMap<>();
        areaFactors.put("м² (SI)", 1.0);
        areaFactors.put("акри", 4046.86);
        areaFactors.put("кв. фути", 0.092903);
        conversionFactors.put("Площа", areaFactors);

        // Температура: SI - Кельвін (конвертація спеціальна, не мультиплікативна)
        unitsMap.put("Температура", new String[]{"Кельвін (SI)", "Цельсій", "Фаренгейт"});

        // Тиск: SI - Паскаль
        unitsMap.put("Тиск", new String[]{"Паскаль (SI)", "атмосфери", "бар"});
        Map<String, Double> pressureFactors = new HashMap<>();
        pressureFactors.put("Паскаль (SI)", 1.0);
        pressureFactors.put("атмосфери", 101325.0);
        pressureFactors.put("бар", 100000.0);
        conversionFactors.put("Тиск", pressureFactors);

        // Об’єм: SI - м³
        unitsMap.put("Об’єм", new String[]{"м³ (SI)", "літри", "галлони"});
        Map<String, Double> volumeFactors = new HashMap<>();
        volumeFactors.put("м³ (SI)", 1.0);
        volumeFactors.put("літри", 0.001);
        volumeFactors.put("галлони", 0.00378541);
        conversionFactors.put("Об’єм", volumeFactors);

        // Енергія: SI - Джоулі
        unitsMap.put("Енергія", new String[]{"Джоулі (SI)", "калорії", "кВт·год"});
        Map<String, Double> energyFactors = new HashMap<>();
        energyFactors.put("Джоулі (SI)", 1.0);
        energyFactors.put("калорії", 4.184);
        energyFactors.put("кВт·год", 3600000.0);
        conversionFactors.put("Енергія", energyFactors);
    }

    private void updateUnits() {
        String category = (String) categoryComboBox.getSelectedItem();
        String[] units = unitsMap.get(category);
        fromUnitComboBox.removeAllItems();
        toUnitComboBox.removeAllItems();
        for (String unit : units) {
            fromUnitComboBox.addItem(unit);
            toUnitComboBox.addItem(unit);
        }
    }

    private void convert() {
        String category = (String) categoryComboBox.getSelectedItem();
        String fromUnit = (String) fromUnitComboBox.getSelectedItem();
        String toUnit = (String) toUnitComboBox.getSelectedItem();
        String inputText = inputField.getText();

        if (inputText.isEmpty()) {
            resultLabel.setText("Результат: Введіть значення!");
            return;
        }

        try {
            double value = Double.parseDouble(inputText);

            double result;
            if (value < 0 && !category.equals("Температура")) {
                resultLabel.setText("Результат: значення не може бути від'ємним");
                inputField.selectAll();
                inputField.requestFocusInWindow();
                return;
            }
            if (category.equals("Температура")) {
                result = convertTemperature(value, fromUnit, toUnit);
            } else {
                Map<String, Double> factors = conversionFactors.get(category);
                double fromFactor = factors.get(fromUnit);
                double toFactor = factors.get(toUnit);
                result = (value * fromFactor) / toFactor;
            }

            resultLabel.setText(String.format("Результат: %.4f %s", result, toUnit));
        } catch (NumberFormatException e) {
            resultLabel.setText("Результат: Некоректне значення!");
        }
    }

    private double convertTemperature(double value, String fromUnit, String toUnit) {
        double kelvin;
        switch (fromUnit) {
            case "Кельвін (SI)":
                kelvin = value;
                break;
            case "Цельсій":
                kelvin = value + 273.15;
                break;
            case "Фаренгейт":
                kelvin = (value + 459.67) * 5 / 9;
                break;
            default:
                throw new IllegalArgumentException("Невідома одиниця");
        }

        switch (toUnit) {
            case "Кельвін (SI)":
                return kelvin;
            case "Цельсій":
                return kelvin - 273.15;
            case "Фаренгейт":
                return kelvin * 9 / 5 - 459.67;
            default:
                throw new IllegalArgumentException("Невідома одиниця");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new UnitConverter();
        });
    }
}