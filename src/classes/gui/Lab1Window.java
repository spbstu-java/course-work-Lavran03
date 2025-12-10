package classes.gui;

import javax.swing.*;

import classes.lab1.hero.Hero;
import classes.lab1.strategy.*;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Графическое окно для демонстрации стратегии перемещения героя.
 * Позволяет выбирать тип перемещения, делать шаги и отслеживать
 * оставшееся расстояние до цели.
 */
public class Lab1Window extends JFrame {

    /** Поле для вывода текстового лога */
    private JTextArea outputArea;

    /** Поле для ввода полного расстояния */
    private JTextField distanceField;

    /** Текущее расстояние до цели */
    private int totalDistance = 0;

    /** Экземпляр героя */
    private final Hero hero;

    /**
     * Конструктор окна лабораторной №1.
     * Инициализирует интерфейс и объект героя.
     */
    public Lab1Window() {
        this.hero = new Hero(null);
        initializeUI();
    }

    /**
     * Инициализирует параметры окна и подключает обработчики событий.
     */
    private void initializeUI() {
        setTitle("Лабораторная работа №1 — Паттерн 'Стратегия'");
        setSize(900, 800);
        setLocationRelativeTo(null);
        setResizable(true);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                returnToMainMenu();
            }
        });

        createInterface();
    }

    /**
     * Создаёт и размещает элементы интерфейса окна.
     */
    private void createInterface() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Стратегии перемещения героя", SwingConstants.CENTER);
        title.setFont(new Font("Times New Roman", Font.BOLD, 26));
        mainPanel.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(15, 15));

        JPanel topPanel = createTopPanel();
        content.add(topPanel, BorderLayout.NORTH);

        JScrollPane scrollPane = createOutputArea();
        content.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomButtons = createBottomButtons();
        content.add(bottomButtons, BorderLayout.SOUTH);

        mainPanel.add(content, BorderLayout.CENTER);

        add(mainPanel);
    }

    /**
     * Создаёт панель для ввода расстояния и выбора стратегии.
     *
     * @return сформированная панель управления
     */
    private JPanel createTopPanel() {
        JPanel top = new JPanel(new BorderLayout(10, 10));

        JPanel distancePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        distancePanel.add(new JLabel("Введите расстояние до цели (км):"));

        distanceField = new JTextField(10);
        distancePanel.add(distanceField);

        JButton setDistanceButton = new JButton("Установить");
        setDistanceButton.addActionListener(e -> setDistance());
        distancePanel.add(setDistanceButton);

        top.add(distancePanel, BorderLayout.NORTH);

        JPanel strategyPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        strategyPanel.setBorder(BorderFactory.createTitledBorder("Выбор стратегии"));

        strategyPanel.add(createStrategyButton("Пешком", new WalkStrategy()));
        strategyPanel.add(createStrategyButton("Вплавь", new SwimStrategy()));
        strategyPanel.add(createStrategyButton("Летя", new FlyStrategy()));
        strategyPanel.add(createStrategyButton("Верхом", new RideStrategy()));

        top.add(strategyPanel, BorderLayout.CENTER);

        return top;
    }

    /**
     * Создаёт кнопку выбора стратегии и привязывает обработчик.
     *
     * @param text     текст на кнопке
     * @param strategy стратегия перемещения
     * @return кнопка для вставки в интерфейс
     */
    private JButton createStrategyButton(String text, MoveStrategy strategy) {
        JButton button = new JButton(text);
        button.addActionListener(e -> {
            hero.setStrategy(strategy);
            appendOutput("Стратегия изменена на: " + strategy.getName());
        });
        return button;
    }

    /**
     * Создаёт область для вывода текстовых сообщений.
     *
     * @return прокручиваемая панель с текстом
     */
    private JScrollPane createOutputArea() {
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);

        return new JScrollPane(outputArea);
    }

    /**
     * Создаёт нижнюю панель с кнопками "Сделать шаг", "Очистить лог" и "Назад".
     *
     * @return панель кнопок
     */
    private JPanel createBottomButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton stepButton = new JButton("Сделать шаг");
        stepButton.addActionListener(e -> makeStep());
        panel.add(stepButton);

        JButton clearButton = new JButton("Очистить лог");
        clearButton.addActionListener(e -> clearOutput());
        panel.add(clearButton);

        JButton backButton = new JButton("Назад в меню");
        backButton.addActionListener(e -> returnToMainMenu());
        panel.add(backButton);

        return panel;
    }

    /**
     * Устанавливает расстояние до цели из текстового поля.
     */
    private void setDistance() {
        try {
            int value = Integer.parseInt(distanceField.getText());
            if (value <= 0) {
                appendOutput("Ошибка: расстояние должно быть положительным.");
                return;
            }
            totalDistance = value;
            appendOutput("Установлено расстояние: " + totalDistance + " км");
        } catch (NumberFormatException ex) {
            appendOutput("Ошибка: введите корректное число.");
        }
    }

    /**
     * Выполняет один шаг в соответствии с выбранной стратегией.
     */
    private void makeStep() {
        if (totalDistance <= 0) {
            appendOutput("Ошибка: сначала установите расстояние.");
            return;
        }

        int moved = hero.step();
        totalDistance -= Math.min(moved, totalDistance);

        appendOutput("Герой прошёл: " + moved + " км. Осталось: " + totalDistance + " км");

        if (totalDistance == 0) {
            appendOutput("Герой достиг цели!");
        }
    }

    /**
     * Добавляет строку в текстовый вывод.
     *
     * @param text текст для добавления
     */
    private void appendOutput(String text) {
        outputArea.append(text + "\n");
        outputArea.setCaretPosition(outputArea.getDocument().getLength());
    }

    /**
     * Очищает текстовый вывод.
     */
    private void clearOutput() {
        outputArea.setText("");
    }

    /**
     * Возвращает пользователя в главное меню.
     */
    private void returnToMainMenu() {
        dispose();
        MainMenu menu = new MainMenu();
        menu.setVisible(true);
    }
}
