package classes.gui;

import javax.swing.*;
import java.awt.*;

/**
 * Главное меню приложения для запуска лабораторных работ
 */
public class MainMenu extends JFrame {

    /**
     * Конструктор главного меню
     */
    public MainMenu() {
        initializeUI();
    }

    /**
     * Инициализация пользовательского интерфейса
     */
    private void initializeUI() {
        setTitle("Главное меню");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setResizable(false);
        createMenuInterface();
    }

    /**
     * Создание панели с кнопками для запуска лабораторных работ
     */
    private void createMenuInterface() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 245, 245));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Выберите лабораторную работу", JLabel.CENTER);
        titleLabel.setFont(new Font("Times New Roman", Font.BOLD, 24));
        titleLabel.setForeground(new Color(60, 63, 65));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 15, 15));
        buttonPanel.setBackground(Color.WHITE);

        JButton lab1Button = createMenuButton("Приложение №1", new Color(20, 20, 80));
        lab1Button.addActionListener(e -> openLab1());

        JButton lab2Button = createMenuButton("Приложение №2", new Color(20, 20, 80));
        lab2Button.addActionListener(e -> openLab2());

        JButton lab3Button = createMenuButton("Приложение №3", new Color(20, 20, 80));
        lab3Button.addActionListener(e -> openLab3());

        JButton lab4Button = createMenuButton("Приложение №4", new Color(20, 20, 80));
        lab4Button.addActionListener(e -> openLab4());

        buttonPanel.add(lab1Button);
        buttonPanel.add(lab2Button);
        buttonPanel.add(lab3Button);
        buttonPanel.add(lab4Button);

        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    /**
     * Создание кнопки для меню
     *
     * @param text  текст кнопки
     * @param color цвет кнопки
     * @return JButton объект кнопки
     */
    private JButton createMenuButton(String text, Color color) {
        JButton button = new JButton("<html><center>" + text + "</center></html>");
        button.setFont(new Font("Times New Roman", Font.BOLD, 18));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 2),
                BorderFactory.createEmptyBorder(20, 10, 20, 10)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        return button;
    }

    /**
     * Открыть окно лабораторной работы №1
     */
    private void openLab1() {
        this.dispose();
        Lab1Window lab1 = new Lab1Window();
        lab1.setVisible(true);
    }

    /**
     * Открыть окно лабораторной работы №2
     */
    private void openLab2() {
        this.dispose();
        Lab2Window lab2 = new Lab2Window();
        lab2.setVisible(true);
    }

    /**
     * Открыть окно лабораторной работы №3
     */
    private void openLab3() {
        this.dispose();
        Lab3Window lab3 = new Lab3Window();
        lab3.setVisible(true);
    }

    /**
     * Открыть окно лабораторной работы №4
     */
    private void openLab4() {
        this.dispose();
        Lab4Window lab4 = new Lab4Window();
        lab4.setVisible(true);
    }

    /**
     * Точка входа для тестирования меню
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainMenu menu = new MainMenu();
            menu.setVisible(true);
        });
    }
}
