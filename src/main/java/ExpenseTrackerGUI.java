import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.Month;
import java.util.*;
import java.util.List;
import java.util.Arrays;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

// Renderer to color Income/Expense rows
class TypeColorRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable table,
                                                   Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        String type = (String) table.getValueAt(row, 1);
        if ("Income".equalsIgnoreCase(type)) c.setForeground(Color.GREEN.darker());
        else if ("Expense".equalsIgnoreCase(type)) c.setForeground(Color.RED);
        else c.setForeground(Color.BLACK);
        if (isSelected) c.setBackground(new Color(184, 207, 229));
        else c.setBackground(Color.WHITE);
        return c;
    }
}

class MonthlyChartPanel extends JPanel {
    private Map<String, Double> incomeMap = new LinkedHashMap<>();
    private Map<String, Double> expenseMap = new LinkedHashMap<>();
    private boolean isSingleMonth = false;

    public void setData(List<Transaction> transactions, LocalDate start, LocalDate end) {
        incomeMap.clear();
        expenseMap.clear();

        isSingleMonth = start.getMonth() == end.getMonth() && start.getYear() == end.getYear();

        if (isSingleMonth) {
            // Split month into weeks
            LocalDate iter = start.withDayOfMonth(1);
            while (!iter.isAfter(end)) {
                int week = ((iter.getDayOfMonth() - 1) / 7) + 1;
                String key = "W" + week;
                incomeMap.putIfAbsent(key, 0.0);
                expenseMap.putIfAbsent(key, 0.0);
                iter = iter.plusDays(1);
            }

            // Aggregate by week
            for (Transaction t : transactions) {
                if (!t.getDate().isBefore(start) && !t.getDate().isAfter(end)) {
                    int week = ((t.getDate().getDayOfMonth() - 1) / 7) + 1;
                    String key = "W" + week;
                    if (t.getType().equalsIgnoreCase("Income"))
                        incomeMap.put(key, incomeMap.get(key) + t.getAmount());
                    else
                        expenseMap.put(key, expenseMap.get(key) + t.getAmount());
                }
            }
        } else {
            // Aggregate by month as before
            LocalDate iter = start.withDayOfMonth(1);
            while (!iter.isAfter(end)) {
                String key = iter.getMonth().toString().substring(0, 3);
                incomeMap.put(key, 0.0);
                expenseMap.put(key, 0.0);
                iter = iter.plusMonths(1);
            }
            for (Transaction t : transactions) {
                if (!t.getDate().isBefore(start) && !t.getDate().isAfter(end)) {
                    String key = t.getDate().getMonth().toString().substring(0, 3);
                    if (t.getType().equalsIgnoreCase("Income"))
                        incomeMap.put(key, incomeMap.get(key) + t.getAmount());
                    else
                        expenseMap.put(key, expenseMap.get(key) + t.getAmount());
                }
            }
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int width = getWidth(), height = getHeight();
        int numBars = incomeMap.size();
        if (numBars == 0) return;

        int margin = 30;
        int barWidth = (width - 2 * margin) / (numBars * 3);
        int gap = barWidth;

        double maxAmount = 0;
        for (String k : incomeMap.keySet())
            maxAmount = Math.max(maxAmount, Math.max(incomeMap.get(k), expenseMap.get(k)));
        if (maxAmount == 0) maxAmount = 1;

        int i = 0;
        for (String k : incomeMap.keySet()) {
            int x = margin + i * 3 * barWidth;
            int incomeHeight = (int) ((incomeMap.get(k) / maxAmount) * (height - 50));
            int expenseHeight = (int) ((expenseMap.get(k) / maxAmount) * (height - 50));

            g.setColor(Color.GREEN.darker());
            g.fillRect(x, height - incomeHeight - 20, barWidth, incomeHeight);

            g.setColor(Color.RED);
            g.fillRect(x + barWidth + gap / 2, height - expenseHeight - 20, barWidth, expenseHeight);

            g.setColor(Color.BLACK);
            g.drawString(k, x, height - 5);
            i++;
        }

        // Legend
        g.setColor(Color.GREEN.darker());
        g.fillRect(width - 150, 10, 20, 10);
        g.setColor(Color.BLACK);
        g.drawString("Income", width - 120, 20);

        g.setColor(Color.RED);
        g.fillRect(width - 150, 30, 20, 10);
        g.setColor(Color.BLACK);
        g.drawString("Expense", width - 120, 40);
    }
}


// Yearly chart panel (12 months)
class YearlyChartPanel extends JPanel {
    private double[] income = new double[12];
    private double[] expense = new double[12];

    public void setData(List<Transaction> transactions, int year) {
        Arrays.fill(income,0);
        Arrays.fill(expense,0);
        for(Transaction t : transactions){
            if(t.getDate().getYear()!=year) continue;
            int idx = t.getDate().getMonthValue()-1;
            if(t.getType().equalsIgnoreCase("Income")) income[idx]+=t.getAmount();
            else if(t.getType().equalsIgnoreCase("Expense")) expense[idx]+=t.getAmount();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        int width = getWidth(), height = getHeight(), margin = 30;
        int barWidth = (width - 2*margin)/12/3;
        int gap = barWidth;

        double maxAmount = 0;
        for(int i=0;i<12;i++) maxAmount=Math.max(maxAmount,Math.max(income[i],expense[i]));
        if(maxAmount==0) maxAmount=1;

        for(int i=0;i<12;i++){
            int x=margin+i*3*barWidth;
            int incomeHeight=(int)((income[i]/maxAmount)*(height-50));
            int expenseHeight=(int)((expense[i]/maxAmount)*(height-50));

            g.setColor(Color.GREEN.darker());
            g.fillRect(x,height-incomeHeight-20,barWidth,incomeHeight);

            g.setColor(Color.RED);
            g.fillRect(x+barWidth+gap/2,height-expenseHeight-20,barWidth,expenseHeight);

            g.setColor(Color.BLACK);
            g.drawString(Month.of(i+1).toString().substring(0,3),x,height-5);
        }

        g.setColor(Color.GREEN.darker());
        g.fillRect(width-150,10,20,10);
        g.setColor(Color.BLACK);
        g.drawString("Income",width-120,20);

        g.setColor(Color.RED);
        g.fillRect(width-150,30,20,10);
        g.setColor(Color.BLACK);
        g.drawString("Expense",width-120,40);
    }
}

public class ExpenseTrackerGUI {
    private Account account;
    private JFrame frame;
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> monthComboBox;
    private JComboBox<Integer> yearComboBox;
    private JComboBox<String> viewComboBox;
    private JLabel summaryLabel;
    private MonthlyChartPanel monthlyChart;
    private YearlyChartPanel yearlyChart;
    private JPanel chartContainer;
    private DataFileManager dataFileManager;
    private JLabel filePathLabel;
    private List<String> expenseCategories;
    private List<String> incomeCategories;

    public ExpenseTrackerGUI(){
        account=new Account();
        expenseCategories=new ArrayList<>(Arrays.asList("Food","Travel","Bills","Entertainment","Other"));
        incomeCategories=new ArrayList<>(Arrays.asList("Paycheck","Gift","Profit"));

        frame=new JFrame("Personal Expense Tracker");
        dataFileManager=new DataFileManager(frame);
        loadData();
        createGUI();
    }

    private void createGUI() {
        frame.setSize(1100, 600);
        frame.setLayout(new BorderLayout());

        // -----------------------------
        // NORTH PANEL (Top controls + File panel)
        // -----------------------------
        JPanel northPanel = new JPanel(new BorderLayout());

        // Top controls: view, year, month
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.add(new JLabel("View:"));
        viewComboBox = new JComboBox<>(new String[]{"Monthly", "Last 3 Months", "Last 6 Months", "Yearly"});
        topPanel.add(viewComboBox);

        topPanel.add(new JLabel("Year:"));
        yearComboBox = new JComboBox<>();
        int currentYear = LocalDate.now().getYear();
        for (int y = currentYear - 10; y <= currentYear + 10; y++) yearComboBox.addItem(y);
        yearComboBox.setSelectedItem(currentYear);
        topPanel.add(yearComboBox);

        topPanel.add(new JLabel("Month:"));
        monthComboBox = new JComboBox<>();
        monthComboBox.addItem("All Months");
        for (Month m : Month.values()) monthComboBox.addItem(m.toString());
        Month currentMonth = LocalDate.now().getMonth();
        monthComboBox.setSelectedItem(currentMonth.toString());

        topPanel.add(monthComboBox);

// Also ensure Monthly view is selected
        viewComboBox.setSelectedItem("Monthly");
        // File panel: data file info + change button
        JPanel filePanel = new JPanel(new BorderLayout());
        filePanel.setBorder(BorderFactory.createTitledBorder("Data File"));
        filePathLabel = new JLabel("Current file: " + dataFileManager.getDataFile().getAbsolutePath());
        JButton changeFileButton = new JButton("Change File");
        filePanel.add(filePathLabel, BorderLayout.CENTER);
        filePanel.add(changeFileButton, BorderLayout.EAST);

        // Combine topPanel + filePanel
        northPanel.add(topPanel, BorderLayout.NORTH);
        northPanel.add(filePanel, BorderLayout.SOUTH);

        frame.add(northPanel, BorderLayout.NORTH);

        // -----------------------------
        // CENTER TABLE
        // -----------------------------
        String[] columns = {"Date", "Type", "Category", "Amount"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // Date sorting
        sorter.setComparator(0, (o1, o2) -> LocalDate.parse(o1.toString()).compareTo(LocalDate.parse(o2.toString())));

        TypeColorRenderer renderer = new TypeColorRenderer();
        for (int i = 0; i < columns.length; i++)
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);

        JScrollPane scrollPane = new JScrollPane(table);
        frame.add(scrollPane, BorderLayout.CENTER);

        // -----------------------------
        // EAST SIDE PANEL (Summary + Charts)
        // -----------------------------
        JPanel sidePanel = new JPanel(new BorderLayout());
        sidePanel.setPreferredSize(new Dimension(350, 0));
        summaryLabel = new JLabel("<html><h3>Summary</h3></html>");
        sidePanel.add(summaryLabel, BorderLayout.NORTH);

        chartContainer = new JPanel(new BorderLayout());
        monthlyChart = new MonthlyChartPanel();
        yearlyChart = new YearlyChartPanel();
        chartContainer.add(monthlyChart, BorderLayout.CENTER);
        sidePanel.add(chartContainer, BorderLayout.CENTER);

        frame.add(sidePanel, BorderLayout.EAST);

        // -----------------------------
        // SOUTH BUTTON PANEL
        // -----------------------------
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton addButton = new JButton("Add Transaction");
        JButton removeButton = new JButton("Remove Transaction");
        JButton addCategoryButton = new JButton("Add Category");
        JButton removeCategoryButton = new JButton("Remove Category");
        JButton balanceButton = new JButton("View Balance");
        JButton exportButton = new JButton("Export CSV");

        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(addCategoryButton);
        buttonPanel.add(removeCategoryButton);
        buttonPanel.add(balanceButton);
        buttonPanel.add(exportButton);

        frame.add(buttonPanel, BorderLayout.SOUTH);

        // -----------------------------
        // LISTENERS
        // -----------------------------
        changeFileButton.addActionListener(e -> changeDataFile());
        addButton.addActionListener(e -> addTransaction());
        removeButton.addActionListener(e -> removeTransaction());
        addCategoryButton.addActionListener(e -> addCategory());
        removeCategoryButton.addActionListener(e -> removeCategory());
        balanceButton.addActionListener(e -> JOptionPane.showMessageDialog(frame, "Balance: $" + account.getBalance()));
        exportButton.addActionListener(e -> exportCSV());

        monthComboBox.addActionListener(e -> refreshTable());
        yearComboBox.addActionListener(e -> refreshTable());
        viewComboBox.addActionListener(e -> switchView());

        // -----------------------------
        // WINDOW CLOSE EVENT
        // -----------------------------
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                saveData();
                System.exit(0);
            }
        });

        // -----------------------------
        // INITIAL REFRESH
        // -----------------------------
        refreshTable();
        switchView();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }


    private void switchView(){
        chartContainer.removeAll();
        String view = (String)viewComboBox.getSelectedItem();
        if(view.equals("Monthly") || view.equals("Last 3 Months") || view.equals("Last 6 Months")){
            chartContainer.add(monthlyChart,BorderLayout.CENTER);
            monthComboBox.setEnabled(true);
        }else{
            chartContainer.add(yearlyChart,BorderLayout.CENTER);
            monthComboBox.setEnabled(false);
        }
        refreshTable();
        chartContainer.revalidate();
        chartContainer.repaint();
    }

    private void refreshTable(){
        tableModel.setRowCount(0);
        int selectedYear = (Integer)yearComboBox.getSelectedItem();
        String selectedMonth = (String)monthComboBox.getSelectedItem();
        String view = (String)viewComboBox.getSelectedItem();

        double totalIncome=0, totalExpense=0;

        LocalDate now = LocalDate.now();
        LocalDate rangeStart = now;
        LocalDate rangeEnd = now;

        switch(view){
            case "Monthly":
                if(selectedMonth.equals("All Months")){
                    rangeStart = LocalDate.of(selectedYear,1,1);
                    rangeEnd = LocalDate.of(selectedYear,12,31);
                }else{
                    Month m = Month.valueOf(selectedMonth.toUpperCase());
                    rangeStart = LocalDate.of(selectedYear,m,1);
                    rangeEnd = rangeStart.withDayOfMonth(rangeStart.lengthOfMonth());
                }
                break;
            case "Last 3 Months":
                rangeStart = now.minusMonths(3).withDayOfMonth(1);
                rangeEnd = now;
                break;
            case "Last 6 Months":
                rangeStart = now.minusMonths(6).withDayOfMonth(1);
                rangeEnd = now;
                break;
            case "Yearly":
                rangeStart = LocalDate.of(selectedYear,1,1);
                rangeEnd = LocalDate.of(selectedYear,12,31);
                break;
        }

        for(Transaction t : account.getTransactions()){
            if(!t.getDate().isBefore(rangeStart) && !t.getDate().isAfter(rangeEnd)){
                tableModel.addRow(new Object[]{t.getDateString(),t.getType(),t.getCategory(),t.getAmount()});
                if(t.getType().equalsIgnoreCase("Income")) totalIncome+=t.getAmount();
                else totalExpense+=t.getAmount();
            }
        }

        if(view.equals("Monthly") || view.equals("Last 3 Months") || view.equals("Last 6 Months")){
            summaryLabel.setText("<html><h3>"+view+" Summary</h3><p>Income: $"+totalIncome+"</p><p>Expense: $"+totalExpense+"</p><p>Net: $"+(totalIncome-totalExpense)+"</p></html>");
            monthlyChart.setData(account.getTransactions(),rangeStart,rangeEnd);
        }else{
            summaryLabel.setText("<html><h3>Yearly Summary</h3></html>");
            yearlyChart.setData(account.getTransactions(), selectedYear);
        }
    }

    private void addTransaction(){
        String[] types = {"Income","Expense"};
        String type = (String) JOptionPane.showInputDialog(frame,"Select type:","Type",JOptionPane.QUESTION_MESSAGE,null,types,types[0]);
        if(type==null) return;

        List<String> relevantCategories = type.equals("Income") ? incomeCategories : expenseCategories;
        if(relevantCategories.isEmpty()){
            JOptionPane.showMessageDialog(frame,"No categories available for "+type+". Add some first.");
            return;
        }

        String category = (String) JOptionPane.showInputDialog(frame,"Select category:","Category",JOptionPane.QUESTION_MESSAGE,null,relevantCategories.toArray(),relevantCategories.get(0));
        if(category==null) return;

        String amountStr = JOptionPane.showInputDialog(frame,"Enter amount:");
        if(amountStr==null) return;

        JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner,"yyyy-MM-dd"));
        dateSpinner.setValue(new java.util.Date());
        int option = JOptionPane.showConfirmDialog(frame,dateSpinner,"Select Date",JOptionPane.OK_CANCEL_OPTION);
        if(option != JOptionPane.OK_OPTION) return;

        try{
            double amount=Double.parseDouble(amountStr);
            java.util.Date selected=(java.util.Date)dateSpinner.getValue();
            LocalDate date=new java.sql.Date(selected.getTime()).toLocalDate();
            account.addTransaction(new Transaction(category,amount,type,date));
            saveData();
            refreshTable();
        }catch(Exception e){ JOptionPane.showMessageDialog(frame,"Invalid input!");}
    }

    private void removeTransaction(){
        int row = table.getSelectedRow();
        if(row>=0){
            account.removeTransaction(row);
            saveData();
            refreshTable();
        }else JOptionPane.showMessageDialog(frame,"Select a row to remove!");
    }

    private void addCategory(){
        String[] types = {"Income","Expense"};
        String type = (String) JOptionPane.showInputDialog(frame,"Select type:","Type",JOptionPane.QUESTION_MESSAGE,null,types,types[0]);
        if(type==null) return;

        String newCat = JOptionPane.showInputDialog(frame,"Enter new category for "+type+":");
        if(newCat==null || newCat.trim().isEmpty()) return;

        List<String> targetList = type.equals("Income") ? incomeCategories : expenseCategories;
        if(targetList.contains(newCat)) JOptionPane.showMessageDialog(frame,"Category already exists in "+type+"!");
        else{
            targetList.add(newCat);
            saveData();
            JOptionPane.showMessageDialog(frame,"Category added to "+type+"!");
        }
    }

    private void removeCategory(){
        String[] types = {"Income","Expense"};
        String type = (String) JOptionPane.showInputDialog(frame,"Select type:","Type",JOptionPane.QUESTION_MESSAGE,null,types,types[0]);
        if(type==null) return;

        List<String> targetList = type.equals("Income") ? incomeCategories : expenseCategories;
        if(targetList.isEmpty()){ JOptionPane.showMessageDialog(frame,"No categories to remove in "+type); return; }

        String cat = (String) JOptionPane.showInputDialog(frame,"Select category to remove:","Remove Category",JOptionPane.QUESTION_MESSAGE,null,targetList.toArray(),targetList.get(0));
        if(cat!=null){
            targetList.remove(cat);
            saveData();
            JOptionPane.showMessageDialog(frame,type+" category removed!");
        }
    }

    private void exportCSV(){
        JFileChooser fc = new JFileChooser();
        if(fc.showSaveDialog(frame)==JFileChooser.APPROVE_OPTION){
            try(PrintWriter writer = new PrintWriter(new FileWriter(fc.getSelectedFile()))){
                writer.println("Date,Type,Category,Amount");
                for(int i=0;i<tableModel.getRowCount();i++){
                    writer.printf("%s,%s,%s,%s%n",
                            tableModel.getValueAt(i,0),
                            tableModel.getValueAt(i,1),
                            tableModel.getValueAt(i,2),
                            tableModel.getValueAt(i,3));
                }
                JOptionPane.showMessageDialog(frame,"CSV saved!");
            }catch(Exception e){ JOptionPane.showMessageDialog(frame,"Error saving CSV!");}
        }
    }

    private void changeDataFile(){
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(dataFileManager.getDataFile());
        if(fc.showSaveDialog(frame)==JFileChooser.APPROVE_OPTION){
            File chosen = fc.getSelectedFile();
            File appFolder = new File(System.getProperty("user.dir"));
            if(chosen.getAbsolutePath().startsWith(appFolder.getAbsolutePath())){
                String rel = appFolder.toPath().relativize(chosen.toPath()).toString();
                dataFileManager.setDataFile(new File(appFolder,rel));
            }else dataFileManager.setDataFile(chosen);

            filePathLabel.setText("Current file: "+dataFileManager.getDataFile().getPath());
            JOptionPane.showMessageDialog(frame,"Data file updated!");
            saveData();
        }
    }

    private void saveData(){
        try{
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.enable(SerializationFeature.INDENT_OUTPUT);

            DataContainer container = new DataContainer();
            container.setTransactions(account.getTransactions());
            container.setExpenseCategories(expenseCategories);
            container.setIncomeCategories(incomeCategories);

            mapper.writeValue(dataFileManager.getDataFile(),container);
        }catch(Exception e){ e.printStackTrace();}
    }

    private void loadData(){
        try{
            File file = dataFileManager.getDataFile();
            if(!file.exists() || file.length()==0) return;

            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());

            DataContainer container = mapper.readValue(file,DataContainer.class);

            if(container.getTransactions()!=null) account.setTransactions(container.getTransactions());
            if(container.getExpenseCategories()!=null){
                expenseCategories.clear();
                expenseCategories.addAll(container.getExpenseCategories());
            }
            if(container.getIncomeCategories()!=null){
                incomeCategories.clear();
                incomeCategories.addAll(container.getIncomeCategories());
            }
        }catch(Exception e){ e.printStackTrace(); JOptionPane.showMessageDialog(frame,"Error loading data: "+e.getMessage());}
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(ExpenseTrackerGUI::new);
    }
}

