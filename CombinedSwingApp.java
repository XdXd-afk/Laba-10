import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;

public class CombinedSwingApp extends JFrame {
    private JTabbedPane tabbedPane;

    public CombinedSwingApp() {
        setTitle("Многофункциональное приложение");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Перекидыватель слов", createWordSwitcher());
        tabbedPane.addTab("Скрытие виджетов", createWidgetHider());
        tabbedPane.addTab("Ресторан", createRestaurant());
        tabbedPane.addTab("Калькулятор", createCalculator());
        tabbedPane.addTab("Текстовый флаг", createFlag());

        add(tabbedPane);
    }

    private JPanel createWordSwitcher() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField leftField = new JTextField(20);
        leftField.setText("Введите текст здесь...");

        JTextField rightField = new JTextField(20);
        rightField.setEditable(false);

        JButton switchButton = new JButton("→");
        switchButton.setFont(new Font("Arial", Font.BOLD, 20));

        JPanel fieldsPanel = new JPanel();
        fieldsPanel.add(leftField);
        fieldsPanel.add(switchButton);
        fieldsPanel.add(rightField);

        panel.add(fieldsPanel, BorderLayout.CENTER);

        switchButton.addActionListener(e -> {
            if (switchButton.getText().equals("→")) {
                rightField.setText(leftField.getText());
                leftField.setText("");
                switchButton.setText("←");
            } else {
                leftField.setText(rightField.getText());
                rightField.setText("");
                switchButton.setText("→");
            }
        });

        return panel;
    }

    private JPanel createWidgetHider() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel label = new JLabel("Пример текста");
        label.setFont(new Font("Arial", Font.BOLD, 16));

        JProgressBar progressBar = new JProgressBar();
        progressBar.setValue(70);
        progressBar.setPreferredSize(new Dimension(150, 20));

        JSlider slider = new JSlider(0, 100, 50);
        slider.setPreferredSize(new Dimension(150, 50));

        JPanel coloredPanel = new JPanel();
        coloredPanel.setBackground(Color.RED);
        coloredPanel.setPreferredSize(new Dimension(80, 60));

        JCheckBox labelCheck = new JCheckBox("Показать текст", true);
        JCheckBox progressCheck = new JCheckBox("Показать прогресс-бар", true);
        JCheckBox sliderCheck = new JCheckBox("Показать слайдер", true);
        JCheckBox shapeCheck = new JCheckBox("Показать цветной блок", true);

        labelCheck.addActionListener(e -> label.setVisible(labelCheck.isSelected()));
        progressCheck.addActionListener(e -> progressBar.setVisible(progressCheck.isSelected()));
        sliderCheck.addActionListener(e -> slider.setVisible(sliderCheck.isSelected()));
        shapeCheck.addActionListener(e -> coloredPanel.setVisible(shapeCheck.isSelected()));

        JPanel widgetsPanel = new JPanel();
        widgetsPanel.setLayout(new BoxLayout(widgetsPanel, BoxLayout.Y_AXIS));
        widgetsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        widgetsPanel.add(label);
        widgetsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        widgetsPanel.add(progressBar);
        widgetsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        widgetsPanel.add(slider);
        widgetsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        widgetsPanel.add(coloredPanel);

        JPanel checksPanel = new JPanel();
        checksPanel.setLayout(new BoxLayout(checksPanel, BoxLayout.Y_AXIS));
        checksPanel.setBorder(BorderFactory.createTitledBorder("Управление видимостью"));
        checksPanel.add(labelCheck);
        checksPanel.add(progressCheck);
        checksPanel.add(sliderCheck);
        checksPanel.add(shapeCheck);

        panel.add(widgetsPanel, BorderLayout.CENTER);
        panel.add(checksPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createRestaurant() {
        JPanel panel = new JPanel(new BorderLayout());

        String[][] menuItems = {
                {"Салат Цезарь", "450"},
                {"Борщ", "350"},
                {"Стейк", "1200"},
                {"Паста Карбонара", "650"},
                {"Рыба на гриле", "850"}
        };

        DefaultTableModel orderModel = new DefaultTableModel(
                new String[]{"Блюдо", "Количество", "Цена", "Итого"}, 0
        );

        JTable orderTable = new JTable(orderModel);
        JLabel totalLabel = new JLabel("Общая сумма: 0₽");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(BorderFactory.createTitledBorder("Меню"));

        for (String[] item : menuItems) {
            JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JCheckBox checkBox = new JCheckBox(item[0] + " - " + item[1] + "₽");

            JSpinner spinner = new JSpinner(new SpinnerNumberModel(0, 0, 10, 1));
            spinner.setEnabled(false);
            spinner.setPreferredSize(new Dimension(60, 25));

            checkBox.addActionListener(e -> {
                spinner.setEnabled(checkBox.isSelected());
                if (checkBox.isSelected()) {
                    spinner.setValue(1);
                    updateOrder(orderModel, item[0], Double.parseDouble(item[1]), 1);
                } else {
                    removeOrderItem(orderModel, item[0]);
                }
                updateTotal(orderModel, totalLabel);
            });

            spinner.addChangeListener(e -> {
                if (checkBox.isSelected()) {
                    updateOrder(orderModel, item[0], Double.parseDouble(item[1]), (Integer) spinner.getValue());
                    updateTotal(orderModel, totalLabel);
                }
            });

            itemPanel.add(checkBox);
            itemPanel.add(spinner);
            menuPanel.add(itemPanel);
        }

        JPanel orderPanel = new JPanel(new BorderLayout());
        orderPanel.setBorder(BorderFactory.createTitledBorder("Ваш заказ"));
        orderPanel.add(new JScrollPane(orderTable), BorderLayout.CENTER);
        orderPanel.add(totalLabel, BorderLayout.SOUTH);

        panel.add(menuPanel, BorderLayout.WEST);
        panel.add(orderPanel, BorderLayout.CENTER);

        return panel;
    }

    private void updateOrder(DefaultTableModel model, String name, double price, int quantity) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 0).equals(name)) {
                model.removeRow(i);
                break;
            }
        }

        if (quantity > 0) {
            double total = price * quantity;
            model.addRow(new Object[]{name, quantity, price + "₽", String.format("%.2f₽", total)});
        }
    }

    private void removeOrderItem(DefaultTableModel model, String name) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 0).equals(name)) {
                model.removeRow(i);
                break;
            }
        }
    }

    private void updateTotal(DefaultTableModel model, JLabel totalLabel) {
        double total = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            String totalStr = model.getValueAt(i, 3).toString().replace("₽", "");
            total += Double.parseDouble(totalStr);
        }
        totalLabel.setText(String.format("Общая сумма: %.2f₽", total));
    }

    private JPanel createCalculator() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTextField display = new JTextField("0");
        display.setFont(new Font("Arial", Font.BOLD, 24));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);

        JLabel statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setForeground(Color.RED);

        JPanel buttonPanel = new JPanel(new GridLayout(5, 4, 5, 5));

        String[][] buttons = {
                {"C", "±", "%", "/"},
                {"7", "8", "9", "*"},
                {"4", "5", "6", "-"},
                {"1", "2", "3", "+"},
                {"0", "", ".", "="}
        };

        CalculatorLogic calc = new CalculatorLogic(display, statusLabel);

        for (String[] row : buttons) {
            for (String text : row) {
                if (!text.isEmpty()) {
                    JButton button = new JButton(text);
                    button.setFont(new Font("Arial", Font.BOLD, 18));
                    button.addActionListener(e -> calc.buttonClicked(text));
                    buttonPanel.add(button);
                } else {
                    buttonPanel.add(new JLabel(""));
                }
            }
        }

        panel.add(display, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(statusLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createFlag() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Конструктор текстового флага");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        String[] colors = {"Красный", "Синий", "Зеленый", "Белый", "Желтый", "Черный"};

        JPanel stripesPanel = new JPanel();
        stripesPanel.setLayout(new BoxLayout(stripesPanel, BoxLayout.Y_AXIS));

        ButtonGroup[] groups = new ButtonGroup[3];
        JPanel[] stripePanels = new JPanel[3];

        for (int i = 0; i < 3; i++) {
            groups[i] = new ButtonGroup();
            stripePanels[i] = new JPanel(new FlowLayout(FlowLayout.LEFT));
            stripePanels[i].setBorder(BorderFactory.createTitledBorder("Полоса " + (i + 1)));

            for (int j = 0; j < colors.length; j++) {
                JRadioButton radio = new JRadioButton(colors[j]);
                groups[i].add(radio);
                stripePanels[i].add(radio);

                if (j == i) {
                    radio.setSelected(true);
                }
            }
            stripesPanel.add(stripePanels[i]);
            stripesPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        JButton drawButton = new JButton("Нарисовать флаг");
        drawButton.setFont(new Font("Arial", Font.BOLD, 16));
        drawButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel resultLabel = new JLabel(" ");
        resultLabel.setFont(new Font("Arial", Font.BOLD, 16));
        resultLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        drawButton.addActionListener(e -> {
            StringBuilder result = new StringBuilder("Флаг: ");
            for (int i = 0; i < 3; i++) {
                for (Component comp : stripePanels[i].getComponents()) {
                    if (comp instanceof JRadioButton) {
                        JRadioButton radio = (JRadioButton) comp;
                        if (radio.isSelected()) {
                            if (i > 0) result.append(" - ");
                            result.append(radio.getText());
                            break;
                        }
                    }
                }
            }
            resultLabel.setText(result.toString());
        });

        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(stripesPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(drawButton);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(resultLabel);

        return panel;
    }

    static class CalculatorLogic {
        private JTextField display;
        private JLabel statusLabel;
        private double firstNumber = 0;
        private String operator = "";
        private boolean startNewNumber = true;
        private DecimalFormat df = new DecimalFormat("#.#####");

        public CalculatorLogic(JTextField display, JLabel statusLabel) {
            this.display = display;
            this.statusLabel = statusLabel;
        }

        public void buttonClicked(String text) {
            switch (text) {
                case "0": case "1": case "2": case "3": case "4":
                case "5": case "6": case "7": case "8": case "9":
                    inputNumber(text);
                    break;
                case ".":
                    inputDecimal();
                    break;
                case "±":
                    changeSign();
                    break;
                case "%":
                    calculatePercent();
                    break;
                case "+": case "-": case "*": case "/":
                    setOperator(text);
                    break;
                case "=":
                    calculate();
                    break;
                case "C":
                    clear();
                    break;
            }
        }

        private void inputNumber(String number) {
            if (startNewNumber) {
                display.setText(number);
                startNewNumber = false;
            } else {
                display.setText(display.getText() + number);
            }
            statusLabel.setText(" ");
        }

        private void inputDecimal() {
            if (startNewNumber) {
                display.setText("0.");
                startNewNumber = false;
            } else if (!display.getText().contains(".")) {
                display.setText(display.getText() + ".");
            }
        }

        private void changeSign() {
            String currentText = display.getText();
            if (!currentText.equals("0")) {
                if (currentText.startsWith("-")) {
                    display.setText(currentText.substring(1));
                } else {
                    display.setText("-" + currentText);
                }
            }
        }

        private void calculatePercent() {
            try {
                double number = Double.parseDouble(display.getText());
                display.setText(df.format(number / 100));
                startNewNumber = true;
            } catch (NumberFormatException e) {
                statusLabel.setText("Ошибка ввода числа");
            }
        }

        private void setOperator(String op) {
            if (!operator.isEmpty()) {
                calculate();
            }
            try {
                firstNumber = Double.parseDouble(display.getText());
                operator = op;
                startNewNumber = true;
                statusLabel.setText(firstNumber + " " + operator);
            } catch (NumberFormatException e) {
                statusLabel.setText("Ошибка ввода числа");
            }
        }

        private void calculate() {
            if (operator.isEmpty()) return;

            try {
                double secondNumber = Double.parseDouble(display.getText());
                double result = 0;

                switch (operator) {
                    case "+":
                        result = firstNumber + secondNumber;
                        break;
                    case "-":
                        result = firstNumber - secondNumber;
                        break;
                    case "*":
                        result = firstNumber * secondNumber;
                        break;
                    case "/":
                        if (secondNumber == 0) {
                            statusLabel.setText("Ошибка: деление на ноль!");
                            return;
                        }
                        result = firstNumber / secondNumber;
                        break;
                }

                display.setText(df.format(result));
                operator = "";
                startNewNumber = true;
                statusLabel.setText(" ");

            } catch (NumberFormatException e) {
                statusLabel.setText("Ошибка ввода числа");
            }
        }

        private void clear() {
            display.setText("0");
            operator = "";
            firstNumber = 0;
            startNewNumber = true;
            statusLabel.setText(" ");
        }
    }
}