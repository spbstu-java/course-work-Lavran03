package classes.gui;

import classes.lab3.Translator;
import classes.lab3.exceptions.FileReadException;
import classes.lab3.exceptions.InvalidFileFormatException;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

/**
 * Окно ЛР3 — переводчик текста.
 * 
 * Поведение:
 *  - регистр игнорируется при поиске ключей (в словаре хранятся ключи в lower-case)
 *  - если найдено несколько совпадений — выбирается вариант с максимальным количеством слов в ключе
 *  - при совпадении сохраняется пунктуация, стоящая в конце последнего слова фразы
 *  - неизвестные "чистые" слова собираются в множество unknownWords (в нижнем регистре)
 */
public class Lab3Window extends JFrame {

    /** Экземпляр Translator (null, пока словарь не загружен) */
    private Translator translator;

    /** Поле для ручного ввода текста */
    private final JTextArea inputArea = new JTextArea();

    /** Поле для вывода результата перевода / логов */
    private final JTextArea outputArea = new JTextArea();

    /** Кнопки управления (только 3 + очистка) */
    private final JButton loadDictBtn = new JButton("Загрузить файл словаря");
    private final JButton translateBtn = new JButton("Выполнить перевод");
    private final JButton clearBtn = new JButton("Очистить");

    /** Статусная строка */
    private final JLabel statusLabel = new JLabel("Статус: словарь не загружен");

    /**
     * Конструктор — создаёт GUI и инициализирует Translator по умолчанию.
     */
    public Lab3Window() {
        initializeUI();
        initDefaultTranslator();
        updateControls();
    }

    /**
     * Инициализация интерфейса.
     */
    private void initializeUI() {
        setTitle("Переводчик текста (ЛР3)");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setResizable(true);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                onClose();
                returnToMainMenu();
            }
        });

        JPanel root = new JPanel(new BorderLayout(10,10));
        root.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        root.setBackground(new Color(245,245,245));

        JLabel title = new JLabel("Переводчик текста", SwingConstants.CENTER);
        title.setFont(new Font("Times New Roman", Font.BOLD, 24));
        root.add(title, BorderLayout.NORTH);

        root.add(createControlPanel(), BorderLayout.NORTH);
        root.add(createIOPanel(), BorderLayout.CENTER);
        root.add(createBottomPanel(), BorderLayout.SOUTH);

        add(root);
    }

    /**
     * Создаёт панель с тремя основными кнопками.
     *
     * @return JPanel панель управления
     */
    private JPanel createControlPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        p.setBackground(new Color(245,245,245));

        styleButton(loadDictBtn);
        styleButton(translateBtn);
        styleButton(clearBtn);

        loadDictBtn.addActionListener(e -> onLoadDictionary());
        translateBtn.addActionListener(e -> onTranslate());
        clearBtn.addActionListener(e -> onClear());

        p.add(loadDictBtn);
        p.add(translateBtn);
        p.add(clearBtn);
        return p;
    }

    /**
     * Создаёт панель ввода и вывода.
     *
     * @return JPanel
     */
    private JPanel createIOPanel() {
        JPanel io = new JPanel(new GridLayout(2,1,8,8));
        io.setBackground(new Color(245,245,245));

        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Ввод текста (вручную)"),
                BorderFactory.createEmptyBorder(8,8,8,8)
        ));
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputPanel.add(new JScrollPane(inputArea), BorderLayout.CENTER);

        JPanel outputPanel = new JPanel(new BorderLayout());
        outputPanel.setBackground(Color.WHITE);
        outputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Результат перевода / лог"),
                BorderFactory.createEmptyBorder(8,8,8,8)
        ));
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputPanel.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        outputPanel.add(statusLabel, BorderLayout.SOUTH);

        io.add(inputPanel);
        io.add(outputPanel);
        return io;
    }

    /**
     * Нижняя панель (пустая — управляем кнопками сверху).
     *
     * @return JPanel
     */
    private JPanel createBottomPanel() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(new Color(245,245,245));
        return bottom;
    }

    /**
     * Применяет общий стиль к кнопке.
     *
     * @param b кнопка для стилизации
     */
    private void styleButton(JButton b) {
        b.setFont(new Font("Times New Roman", Font.BOLD, 14));
        b.setBackground(new Color(20,20,80));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50,50,120),2),
                BorderFactory.createEmptyBorder(8,12,8,12)
        ));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { b.setBackground(new Color(65,105,225)); }
            public void mouseExited(java.awt.event.MouseEvent evt) { b.setBackground(new Color(20,20,80)); }
        });
    }

    /**
     * Инициализирует Translator по умолчанию из файла:
     * сначала пытаем classes/lab3/dictionary.txt, затем src/classes/lab3/dictionary.txt.
     * Ошибки перехватываются и логируются.
     */
    private void initDefaultTranslator() {
        String[] candidates = new String[] {
                "classes" + File.separator + "lab3" + File.separator + "dictionary.txt",
                "src" + File.separator + "classes" + File.separator + "lab3" + File.separator + "dictionary.txt"
        };

        for (String p : candidates) {
            File f = new File(p);
            if (f.exists() && f.isFile()) {
                try {
                    translator = new Translator(f.getAbsolutePath());
                    appendOutput("Словарь загружен по умолчанию: " + f.getPath());
                    updateControls();
                    return;
                } catch (FileReadException fre) {
                    appendOutput("Ошибка чтения словаря по пути " + f.getPath() + " : " + fre.getMessage());
                } catch (InvalidFileFormatException iffe) {
                    appendOutput("Неверный формат словаря по пути " + f.getPath() + " : " + iffe.getMessage());
                } catch (Throwable t) {
                    appendOutput("Ошибка при инициализации словаря: " + t.getMessage());
                }
            }
        }
        appendOutput("Файл словаря по умолчанию не найден. Загрузите словарь вручную.");
        updateControls();
    }

    /**
     * Обновляет доступность кнопки перевод (требуется translator != null).
     */
    private void updateControls() {
        translateBtn.setEnabled(translator != null);
        // loadDictBtn всегда доступна
        statusLabel.setText("Статус: " + (translator != null ? "словарь загружен" : "словарь не загружен"));
    }

    /**
     * Обработчик кнопки «Загрузить файл словаря» — выбирает файл и создаёт новый Translator(path).
     */
    private void onLoadDictionary() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Выберите файл словаря");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        int res = chooser.showOpenDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        try {
            Translator t = new Translator(file.getAbsolutePath());
            this.translator = t; // заменяем текущий экземпляр
            appendOutput("Словарь загружен: " + file.getName());
        } catch (FileReadException fre) {
            showError("Ошибка чтения словаря", fre.getMessage());
            appendOutput("Ошибка чтения словаря: " + fre.getMessage());
        } catch (InvalidFileFormatException iffe) {
            showError("Неверный формат словаря", iffe.getMessage());
            appendOutput("Неверный формат словаря: " + iffe.getMessage());
        } catch (Throwable t) {
            showError("Ошибка", t.getMessage());
            appendOutput("Неожиданная ошибка при загрузке словаря: " + t.getMessage());
        } finally {
            updateControls();
        }
    }

    /**
     * Обработчик кнопки «Выполнить перевод» — переводит текст из inputArea с помощью translator.translate(...)
     */
    private void onTranslate() {
        if (translator == null) {
            showWarning("Словарь не загружен", "Сначала загрузите файл словаря (кнопка \"Загрузить файл словаря\").");
            return;
        }
        String text = inputArea.getText();
        if (text == null || text.trim().isEmpty()) {
            showWarning("Пустой ввод", "Введите текст для перевода.");
            return;
        }

        try {
            String result = translator.translate(text);
            outputArea.setText("");
            appendOutput("Исходный текст:");
            appendOutput(text);
            appendOutput("");
            appendOutput("Результат перевода:");
            appendOutput(result);
        } catch (Throwable t) {
            showError("Ошибка перевода", t.getMessage());
            appendOutput("Ошибка перевода: " + t.getMessage());
        }
    }

    /**
     * Обработчик кнопки «Очистить» — очищает поля ввода и вывода.
     */
    private void onClear() {
        inputArea.setText("");
        outputArea.setText("");
        appendOutput("Поля очищены.");
    }

    /**
     * При закрытии окна сохраняем unknown words (если есть) и завершаем.
     */
    private void onClose() {
        if (translator != null) {
            try {
                translator.saveUnknownWords();
                appendOutput("Unknown words сохранены (если были).");
            } catch (Throwable t) {
                appendOutput("Не удалось сохранить unknown words: " + t.getMessage());
            }
        }
    }

    /**
     * Добавляет строку в лог (outputArea).
     *
     * @param text строка для добавления
     */
    private void appendOutput(String text) {
        SwingUtilities.invokeLater(() -> {
            outputArea.append(text + "\n");
            outputArea.setCaretPosition(outputArea.getDocument().getLength());
        });
    }

    /**
     * Показать диалог ошибки и записать в лог.
     *
     * @param title   заголовок диалога
     * @param message текст ошибки
     */
    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Показать предупреждающий диалог.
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
