package classes.gui;

import classes.lab2.ReflectionExecutor;
import classes.lab2.Welder;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;

/**
 * Окно лабораторной №2 — Аннотации и рефлексия.
 *
 * Кнопки вызывают группы методов (все public / protected / private / аннотированные / все).
 * Результат выполнения методов и вывод из ReflectionExecutor перенаправляется в JTextArea.
 */
public class Lab2Window extends JFrame {

    /** Класс для демонстрации */
    private final Welder welder = new Welder();

    /** Область вывода */
    private final JTextArea outputArea = new JTextArea();

    /**
     * Конструктор.
     */
    public Lab2Window() {
        initializeUI();
    }

    /**
     * Инициализация окна.
     */
    private void initializeUI() {
        setTitle("Лабораторная №2 — Аннотации и рефлексия");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(960, 720);
        setLocationRelativeTo(null);
        setResizable(true);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                returnToMainMenu();
            }
        });

        buildLayout();
        appendOutput("Окно загружено. Объект для демонстрации: Welder (встроенно).");
    }

    /**
     * Метод для построения интерфейс.
     */
    private void buildLayout() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.setBackground(new Color(245, 245, 245));

        JLabel title = new JLabel("Аннотации и рефлексия", SwingConstants.CENTER);
        title.setFont(new Font("Times New Roman", Font.BOLD, 24));
        title.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        root.add(title, BorderLayout.NORTH);

        root.add(createControlsPanel(), BorderLayout.CENTER);
        root.add(createBottomPanel(), BorderLayout.SOUTH);

        add(root);
    }

    /**
     * Панель с кнопками управления и логом.
     *
     * @return панель
     */
    private JPanel createControlsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(245, 245, 245));

        JPanel topButtons = new JPanel(new GridLayout(2, 3, 12, 12));
        topButtons.setBorder(BorderFactory.createTitledBorder("Вызовы методов"));
        topButtons.setBackground(Color.WHITE);

        topButtons.add(createActionButton("Public — все методы", e -> callMethodsByModifier(Modifier.PUBLIC)));
        topButtons.add(createActionButton("Protected — все методы", e -> callMethodsByModifier(Modifier.PROTECTED)));
        topButtons.add(createActionButton("Private — все методы", e -> callMethodsByModifier(Modifier.PRIVATE)));
        topButtons.add(createActionButton("Аннотированные (protected/private)", e -> callAnnotated()));
        topButtons.add(createActionButton("Вызвать все", e -> callAllGroups()));

        panel.add(topButtons, BorderLayout.NORTH);

        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        outputArea.setBackground(new Color(253, 253, 253));

        JScrollPane scroll = new JScrollPane(outputArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Результаты выполнения"));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Нижняя панель с очисткой и возвратом.
     *
     * @return панель
     */
    private JPanel createBottomPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        p.setBackground(new Color(245, 245, 245));

        JButton clear = new JButton("Очистить лог");
        clear.addActionListener(e -> clearOutput());
        p.add(clear);

        JButton back = new JButton("Назад в меню");
        back.addActionListener(e -> returnToMainMenu());
        p.add(back);

        return p;
    }

    /**     *
     * @param text     текст
     * @param listener слушатель
     * @return JButton
     */
    private JButton createActionButton(String text, ActionListener listener) {
        JButton btn = new JButton("<html><center>" + text + "</center></html>");
        btn.setFont(new Font("Times New Roman", Font.BOLD, 14));
        btn.setBackground(new Color(20, 20, 80));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 50, 120), 2),
                BorderFactory.createEmptyBorder(12, 8, 12, 8)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(listener);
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
     * Вызывает все declared методы класса, отфильтрованные по модификатору.
     *
     * @param modifierMask Modifier.PRIVATE / Modifier.PROTECTED / Modifier.PUBLIC
     */
    private void callMethodsByModifier(int modifierMask) {
        runWithCapturedOutput(() -> {
            Class<?> cls = welder.getClass();
            Method[] methods = cls.getDeclaredMethods();
            System.out.println("=== ВЫЗОВ МЕТОДОВ С МОДИФИКАТОРОМ: " + modifierString(modifierMask) + " ===");
            for (Method m : methods) {
                int mod = m.getModifiers();
                boolean match = ((modifierMask == Modifier.PUBLIC) && Modifier.isPublic(mod))
                        || ((modifierMask == Modifier.PROTECTED) && Modifier.isProtected(mod))
                        || ((modifierMask == Modifier.PRIVATE) && Modifier.isPrivate(mod));
                if (!match) continue;
                if (isFromObject(m)) continue;
                invokeMethodSafely(welder, m);
            }
            System.out.println();
        });
    }

    /**
     * Вызывает аннотированные protected/private методы через ReflectionExecutor
     */
    private void callAnnotated() {
        runWithCapturedOutput(() -> {
            System.out.println("=== ReflectionExecutor: protected/private @Repeat ===");
            ReflectionExecutor.executeProtectedAndPrivateAnnotatedMethods(welder);
            System.out.println();
        });
    }

    /**
     * Последовательный вызов всех групп: public -> protected -> private -> annotated.
     * Аннотированные методы дополнительно вызываются ReflectionExecutor'ом в конце.
     */
    private void callAllGroups() {
        runWithCapturedOutput(() -> {
            System.out.println("=== ВЫЗОВ ВСЕХ МЕТОДОВ: public -> protected -> private ===");
            callMethodsByModifierDirect(Modifier.PUBLIC);
            callMethodsByModifierDirect(Modifier.PROTECTED);
            callMethodsByModifierDirect(Modifier.PRIVATE);
            System.out.println("=== АННОТИРОВАННЫЕ (через ReflectionExecutor) ===");
            ReflectionExecutor.executeProtectedAndPrivateAnnotatedMethods(welder);
            System.out.println();
        });
    }

    /**
     * Вспомогательный вызов группы без дополнительной оболочки runWithCapturedOutput.
     *
     * @param modifierMask модификатор
     */
    private void callMethodsByModifierDirect(int modifierMask) {
        Class<?> cls = welder.getClass();
        Method[] methods = cls.getDeclaredMethods();
        System.out.println(">>> Группа: " + modifierString(modifierMask));
        for (Method m : methods) {
            int mod = m.getModifiers();
            boolean match = ((modifierMask == Modifier.PUBLIC) && Modifier.isPublic(mod))
                    || ((modifierMask == Modifier.PROTECTED) && Modifier.isProtected(mod))
                    || ((modifierMask == Modifier.PRIVATE) && Modifier.isPrivate(mod));
            if (!match) continue;
            if (isFromObject(m)) continue;
            invokeMethodSafely(welder, m);
        }
    }

    /**
     * Вызывает конкретный метод и печатает результат/исключение.
     *
     * @param target объект
     * @param m      метод
     */
    private void invokeMethodSafely(Object target, Method m) {
        try {
            if (!m.canAccess(target)) m.setAccessible(true);
            Object[] args = defaultArgsFor(m.getParameterTypes());
            System.out.print("Вызов " + m.getName() + signature(m) + " -> ");
            try {
                Object res = m.invoke(target, args);
                if (m.getReturnType() != Void.TYPE) {
                    System.out.println("Возвращено: " + String.valueOf(res));
                } else {
                    System.out.println("(void)");
                }
            } catch (InvocationTargetException ite) {
                Throwable cause = ite.getCause();
                System.err.println("Исключение: " + (cause != null ? cause : ite));
            }
        } catch (IllegalAccessException | IllegalArgumentException e) {
            System.err.println("Ошибка при вызове " + m.getName() + ": " + e.getMessage());
        }
    }

    /**
     * Построение массива дефолтных аргументов (копия логики из ReflectionExecutor).
     *
     * @param paramTypes типы параметров
     * @return массив аргументов
     */
    private Object[] defaultArgsFor(Class<?>[] paramTypes) {
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            Class<?> t = paramTypes[i];
            if (t == String.class) args[i] = "default";
            else if (t == int.class || t == Integer.class) args[i] = 1;
            else if (t == double.class || t == Double.class) args[i] = 1.0;
            else if (t == boolean.class || t == Boolean.class) args[i] = true;
            else args[i] = null;
        }
        return args;
    }

    /**
     * Запускает задачу, перенаправляя System.out/System.err в textarea.
     *
     * @param task задача
     */
    private void runWithCapturedOutput(Runnable task) {
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;

        try (TextAreaOutputStream taos = new TextAreaOutputStream(outputArea)) {
            PrintStream ps = new PrintStream(taos, true, StandardCharsets.UTF_8.name());
            System.setOut(ps);
            System.setErr(ps);

            task.run();

        } catch (UnsupportedEncodingException e) {
            appendOutput("Ошибка внутреннего перенаправления вывода: " + e.getMessage());
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
    }

    /**
     * Формирует сигнатуру метода в виде (Type, Type)
     *
     * @param m метод
     * @return подпись
     */
    private String signature(Method m) {
        StringBuilder sb = new StringBuilder("(");
        Class<?>[] pts = m.getParameterTypes();
        for (int i = 0; i < pts.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(pts[i].getSimpleName());
        }
        sb.append(")");
        return sb.toString();
    }

    /**
     * Возвращает строковое имя модификатора (для логов).
     *
     * @param modifierMask модификатор
     * @return строка
     */
    private String modifierString(int modifierMask) {
        if (modifierMask == Modifier.PUBLIC) return "public";
        if (modifierMask == Modifier.PROTECTED) return "protected";
        if (modifierMask == Modifier.PRIVATE) return "private";
        return "unknown";
    }

    /**
     * Проверяет, что метод не унаследован из Object.
     *
     * @param m метод
     * @return true если метод из Object
     */
    private boolean isFromObject(Method m) {
        return m.getDeclaringClass() == Object.class;
    }

    /**
     * Добавляет строку в текстовую область (в EDT).
     *
     * @param line строка
     */
    private void appendOutput(String line) {
        SwingUtilities.invokeLater(() -> {
            outputArea.append(line + "\n");
            outputArea.setCaretPosition(outputArea.getDocument().getLength());
        });
    }

    /**
     * Очищает лог.
     */
    private void clearOutput() {
        outputArea.setText("");
        appendOutput("Лог очищен.");
    }

    /**
     * Закрывает окно и возвращает в главное меню.
     */
    private void returnToMainMenu() {
        this.dispose();
        MainMenu menu = new MainMenu();
        menu.setVisible(true);
    }

    /**
     * OutputStream, направляющий байты в JTextArea.
     */
    private static class TextAreaOutputStream extends OutputStream implements AutoCloseable {
        private final JTextArea area;
        private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        TextAreaOutputStream(JTextArea area) {
            this.area = area;
        }

        @Override
        public void write(int b) {
            buffer.write(b);
            if (b == '\n') flushBuffer();
        }

        @Override
        public void write(byte[] b, int off, int len) {
            buffer.write(b, off, len);
            for (int i = off; i < off + len; i++) {
                if (b[i] == '\n') flushBuffer();
            }
        }

        private void flushBuffer() {
            final String s = buffer.toString(StandardCharsets.UTF_8);
            buffer.reset();
            SwingUtilities.invokeLater(() -> {
                area.append(s);
                area.setCaretPosition(area.getDocument().getLength());
            });
        }

        @Override
        public void flush() {
            if (buffer.size() > 0) flushBuffer();
        }

        @Override
        public void close() {
            flush();
        }
    }
}
