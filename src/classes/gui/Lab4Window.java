package classes.gui;

import classes.lab4.AverageValueFunction;
import classes.lab4.UpperCaseFunction;
import classes.lab4.UniqueSquaresFunction;
import classes.lab4.LastElementFunction;
import classes.lab4.EvenSumFunction;
import classes.lab4.StringMapFunction;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * Окно лабораторной №4 — Stream API.
 *
 * Использует классы из пакета functions:
 *  - AverageValueFunction
 *  - UpperCaseFunction
 *  - UniqueSquaresFunction
 *  - LastElementFunction
 *  - EvenSumFunction
 *  - StringMapFunction
 *
 * Интерфейс позволяет выбрать метод, ввести входные данные и выполнить выбранную операцию.
 */
public class Lab4Window extends JFrame {

    private final JTextArea outputArea = new JTextArea();
    private final JTextField inputField1 = new JTextField();
    private final JTextField inputField2 = new JTextField();
    private final JComboBox<String> methodComboBox;
    private final JLabel inputLabel2 = new JLabel("Доп. параметры:");

    // Функции (инициализированы один раз)
    private final AverageValueFunction avgFunc = new AverageValueFunction();
    private final UpperCaseFunction upperFunc = new UpperCaseFunction();
    private final UniqueSquaresFunction uniqFunc = new UniqueSquaresFunction();
    private final LastElementFunction lastFunc = new LastElementFunction();
    private final EvenSumFunction evenFunc = new EvenSumFunction();
    private final StringMapFunction mapFunc = new StringMapFunction();

    /**
     * Конструктор — создаёт UI.
     */
    public Lab4Window() {
        setTitle("Stream API — Лабораторная №4");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1000, 900);
        setLocationRelativeTo(null);
        setResizable(true);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                returnToMainMenu();
            }
        });

        String[] methods = {
                "Среднее значение списка чисел",
                "Трансформация строк (+префикс, верхний регистр)",
                "Квадраты уникальных элементов",
                "Последний элемент коллекции",
                "Сумма четных чисел массива",
                "Преобразование строк в Map"
        };
        methodComboBox = new JComboBox<>(methods);
        initializeUI();
    }

    /**
     * Инициализация интерфейса и компоновки.
     */
    private void initializeUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 245, 245));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titleLabel = new JLabel("Stream API", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Times New Roman", Font.BOLD, 26));
        titleLabel.setForeground(new Color(60, 63, 65));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout(12, 12));
        contentPanel.setBackground(new Color(245, 245, 245));
        contentPanel.add(createControlPanel(), BorderLayout.NORTH);

        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        outputArea.setBackground(new Color(253, 253, 253));
        outputArea.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)),
                        "Результаты выполнения"),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        scrollPane.setPreferredSize(new Dimension(960, 480));
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(createBottomPanel(), BorderLayout.SOUTH);

        add(mainPanel);

        appendOutput("Добро пожаловать в лабораторную работу по Stream API!");
        appendOutput("Выберите метод и введите входные данные.");
        appendOutput("Форматы ввода:");
        appendOutput("- Числа (через запятую): 1,2,3,4,5");
        appendOutput("- Строки (через запятую): apple,banana,cherry");
        appendOutput("- Массив (через пробел): 1 2 3 4 5");
    }

    /**
     * Создаёт панель управления (combo + поля ввода + кнопки).
     *
     * @return JPanel
     */
    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel(new GridBagLayout());
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)),
                        "Управление операциями Stream API"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel methodLabel = new JLabel("Выберите метод:");
        methodLabel.setFont(new Font("Times New Roman", Font.BOLD, 14));
        controlPanel.add(methodLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        methodComboBox.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        methodComboBox.addActionListener(e -> updateInputFields());
        controlPanel.add(methodComboBox, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel inputLabel1 = new JLabel("Входные данные:");
        inputLabel1.setFont(new Font("Times New Roman", Font.BOLD, 14));
        controlPanel.add(inputLabel1, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        inputField1.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        inputField1.setToolTipText("Введите данные через запятую или пробел");
        controlPanel.add(inputField1, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        inputLabel2.setFont(new Font("Times New Roman", Font.BOLD, 14));
        inputLabel2.setVisible(false);
        controlPanel.add(inputLabel2, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        inputField2.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        inputField2.setVisible(false);
        controlPanel.add(inputField2, gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        JButton executeButton = createExecuteButton();
        executeButton.addActionListener(e -> executeSelectedMethod());
        controlPanel.add(executeButton, gbc);

        gbc.gridx = 2;
        gbc.gridy = 3;
        JButton clearInputButton = createSimpleButton("Очистить ввод");
        clearInputButton.addActionListener(e -> {
            inputField1.setText("");
            inputField2.setText("");
        });
        controlPanel.add(clearInputButton, gbc);

        return controlPanel;
    }

    /**
     * Обновляет подсказки/видимость дополнительных полей в зависимости от выбранного метода.
     */
    private void updateInputFields() {
        int selectedIndex = methodComboBox.getSelectedIndex();
        inputField2.setVisible(false);
        inputLabel2.setVisible(false);
        switch (selectedIndex) {
            case 0:
                inputField1.setToolTipText("Введите числа через запятую: 1,2,3,4");
                break;
            case 1:
                inputField1.setToolTipText("Введите строки через запятую: apple,banana");
                break;
            case 2:
                inputField1.setToolTipText("Введите числа через запятую: 1,2,2,3,4");
                break;
            case 3:
                inputField1.setToolTipText("Введите элементы через запятую: a,b,c");
                break;
            case 4:
                inputField1.setToolTipText("Введите числа через пробел: 1 2 3 4 5");
                break;
            case 5:
                inputField1.setToolTipText("Введите строки через запятую: apple,banana,avocado");
                break;
            default:
                inputField1.setToolTipText("");
        }
    }

    /**
     * Создаёт кнопку "Выполнить метод" 
     */
    private JButton createExecuteButton() {
        JButton btn = new JButton("Выполнить метод");
        btn.setFont(new Font("Times New Roman", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBackground(new Color(20, 20, 80));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 50, 120), 2),
                BorderFactory.createEmptyBorder(12, 8, 12, 8)
        ));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(65, 105, 225));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(20, 20, 80));
            }
        });
        return btn;
    }

    /**
     * Создаёт простую кнопку (например, очистка ввода)
     */
    private JButton createSimpleButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Times New Roman", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBackground(new Color(20, 20, 80));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 50, 120), 2),
                BorderFactory.createEmptyBorder(12, 8, 12, 8)
        ));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(65, 105, 225));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(20, 20, 80));
            }
        });
        return btn;
    }

    /**
     * Нижняя панель с кнопками, копия Lab2Window (Clear log + Back)
     */
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        panel.setBackground(new Color(245, 245, 245));

        JButton clearButton = createSimpleButton("Очистка лога");
        clearButton.addActionListener(e -> clearOutput());
        panel.add(clearButton);

        JButton backButton = createSimpleButton("Назад в меню");
        backButton.addActionListener(e -> returnToMainMenu());
        panel.add(backButton);

        return panel;
    }

    /**
     * Выполняет выбранный метод, парсит входные данные и обрабатывает ошибки.
     */
    private void executeSelectedMethod() {
        String input = inputField1.getText().trim();
        if (input.isEmpty()) {
            showWarning("Пустой ввод", "Введите данные для обработки");
            return;
        }
        int selectedIndex = methodComboBox.getSelectedIndex();
        appendOutput("\nМЕТОД: " + methodComboBox.getSelectedItem());
        appendOutput("Входные данные: " + input);
        appendOutput("Результат:");
        try {
            switch (selectedIndex) {
                case 0:
                    executeAverageCalculation(input);
                    break;
                case 1:
                    executeStringTransformation(input);
                    break;
                case 2:
                    executeUniqueSquares(input);
                    break;
                case 3:
                    executeLastElement(input);
                    break;
                case 4:
                    executeEvenSum(input);
                    break;
                case 5:
                    executeStringToMap(input);
                    break;
                default:
                    appendOutput("Неизвестный метод");
            }
        } catch (IllegalArgumentException ex) {
            appendOutput("ОШИБКА: " + ex.getMessage());
        } catch (Exception ex) {
            appendOutput("ОШИБКА (непредвиденное): " + ex.getMessage());
        }
    }

    /**
     * Вычисление среднего значения списка целых чисел.
     *
     * @param input строка с числами через запятую
     */
    private void executeAverageCalculation(String input) {
        List<Integer> numbers = parseIntegerList(input);
        double result = avgFunc.calculateAverage(numbers);
        appendOutput("Среднее значение: " + result);
        appendOutput("Обработанные числа: " + numbers);
    }

    /**
     * Преобразование строк: верхний регистр + префикс.
     *
     * @param input строка со значениями через запятую
     */
    private void executeStringTransformation(String input) {
        List<String> strings = parseStringList(input);
        List<String> result = upperFunc.transform(strings);
        appendOutput("Исходные строки: " + strings);
        appendOutput("Преобразованные строки: " + result);
    }

    /**
     * Квадраты уникальных элементов.
     *
     * @param input строка с числами через запятую
     */
    private void executeUniqueSquares(String input) {
        List<Integer> numbers = parseIntegerList(input);
        List<Integer> result = uniqFunc.getUniqueSquares(numbers);
        appendOutput("Исходный список: " + numbers);
        appendOutput("Квадраты уникальных элементов: " + result);
    }

    /**
     * Получение последнего элемента коллекции.
     *
     * @param input строка элементов через запятую
     */
    private void executeLastElement(String input) {
        List<String> collection = parseStringList(input);
        try {
            String result = lastFunc.getLast(collection);
            appendOutput("Коллекция: " + collection);
            appendOutput("Последний элемент: " + result);
        } catch (IllegalArgumentException ex) {
            appendOutput("ОШИБКА: " + ex.getMessage());
        }
    }

    /**
     * Сумма чётных чисел массива.
     *
     * @param input строка чисел через пробел
     */
    private void executeEvenSum(String input) {
        int[] numbers = parseIntArray(input);
        int result = evenFunc.getEvenSum(numbers);
        appendOutput("Массив: " + Arrays.toString(numbers));
        appendOutput("Сумма четных чисел: " + result);
    }

    /**
     * Преобразование списка строк в Map (ключ — первый символ).
     *
     * @param input строка со словами через запятую
     */
    private void executeStringToMap(String input) {
        List<String> strings = parseStringList(input);
        Map<Character, String> result = mapFunc.convertToMap(strings);
        appendOutput("Исходные строки: " + strings);
        appendOutput("Результирующая Map: " + result);
    }

    /**
     * Парсинг строки чисел, разделённых запятой или пробелом, в список Integer.
     *
     * @param input строка
     * @return список чисел
     */
    private List<Integer> parseIntegerList(String input) {
        String[] parts = input.split("[,\\s]+");
        List<Integer> numbers = new ArrayList<>();
        for (String part : parts) {
            if (part.trim().isEmpty()) continue;
            try {
                numbers.add(Integer.parseInt(part.trim()));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Неверный формат числа: " + part);
            }
        }
        return numbers;
    }

    /**
     * Парсинг строки в список строк (разделитель — запятая).
     *
     * @param input строка
     * @return список строк (trim)
     */
    private List<String> parseStringList(String input) {
        String[] parts = input.split(",");
        List<String> strings = new ArrayList<>();
        for (String part : parts) {
            String s = part.trim();
            if (!s.isEmpty()) strings.add(s);
        }
        return strings;
    }

    /**
     * Парсинг строки в массив int (разделитель — пробел).
     *
     * @param input строка
     * @return массив int
     */
    private int[] parseIntArray(String input) {
        String[] parts = input.split("\\s+");
        List<Integer> tmp = new ArrayList<>();
        for (String p : parts) {
            if (p.trim().isEmpty()) continue;
            try {
                tmp.add(Integer.parseInt(p.trim()));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Неверный формат числа: " + p);
            }
        }
        int[] arr = new int[tmp.size()];
        for (int i = 0; i < tmp.size(); i++) arr[i] = tmp.get(i);
        return arr;
    }

    /**
     * Добавляет строку в лог (в EDT).
     *
     * @param text строка
     */
    private void appendOutput(String text) {
        SwingUtilities.invokeLater(() -> {
            outputArea.append(text + "\n");
            outputArea.setCaretPosition(outputArea.getDocument().getLength());
        });
    }

    /**
     * Очищает лог и выводит подсказки.
     */
    private void clearOutput() {
        outputArea.setText("");
        appendOutput("Лог очищен.");
        appendOutput("Выберите метод и введите входные данные.");
        appendOutput("Форматы ввода:");
        appendOutput("- Числа (через запятую): 1,2,3");
        appendOutput("- Строки (через запятую): apple,banana");
        appendOutput("- Массив (через пробел): 1 2 3 4");
    }

    /**
     * Показывает предупреждение (диалог).
     *
     * @param title   заголовок
     * @param message сообщение
     */
    private void showWarning(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Возврат в главное меню.
     */
    private void returnToMainMenu() {
        this.dispose();
        MainMenu mainMenu = new MainMenu();
        mainMenu.setVisible(true);
    }
}
