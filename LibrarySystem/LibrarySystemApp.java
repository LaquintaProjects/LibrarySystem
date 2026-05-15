import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class LibrarySystemApp extends JFrame implements Serializable {
    private static final long serialVersionUID = 1L;

   
    private ArrayList<User> users;
    private User loggedInUser;

   
    private ArrayList<BorrowRecord> borrowRecords;

 
    private JPanel authPanel;
    private CardLayout authCardLayout;
    private JTextField regNameField, regUsernameField, regAgeField;
    private JComboBox<String> regGenderCombo, regCourseCombo, regYearCombo, regSemesterCombo; 
    private JPasswordField regPasswordField, regConfirmPasswordField;  
    private JCheckBox regShowPasswordCheck;
    private JButton regSubmitButton, regSwitchToLoginButton;

    private JTextField loginUsernameField;
    private JPasswordField loginPasswordField;
    private JCheckBox loginShowPasswordCheck;
    private JButton loginSubmitButton, loginSwitchToRegisterButton;

    
    private JPanel libraryPanel;

    private ArrayList<Book> books;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JComboBox<String> searchTypeCombo;
    private JComboBox<String> availabilityFilterCombo;
    private JTextField titleField, authorField, yearField, genreField;
    private JButton addBookButton;
    private JButton borrowReturnButton;
    private JButton viewBorrowedBooksButton;
    private JButton logoutButton;
    private JLabel welcomeLabel;

    private JButton userInfoButton;
    private JButton adminPanelButton;

    
    private JDialog adminDialog;
    private JTable adminBookTable;
    private DefaultTableModel adminBookTableModel;
    private JButton adminEditBookButton, adminDeleteBookButton, adminExportBooksButton, adminExportUsersButton;

    private JTable userManagementTable;
    private DefaultTableModel userManagementTableModel;
    private JButton promoteUserButton, demoteUserButton;

    private JTextArea logTextArea;
    private JButton refreshLogButton, clearLogButton;

    
    private JDialog statisticsDialog;
    private JLabel totalUsersLabel, totalBooksLabel, borrowedBooksLabel, overdueBooksLabel;

   
    private JDialog userProfileDialog;
    private JTextField profileNameField;
    private JComboBox<String> profileCourseCombo;
    private JComboBox<String> profileYearCombo;
    private JComboBox<String> profileSemesterCombo;
    private JTextField profileAgeField;
    private JComboBox<String> profileGenderCombo;
    private JPasswordField profileOldPasswordField, profileNewPasswordField, profileConfirmPasswordField;
    private JButton profileSaveButton, profileCancelButton;

   
    private JLabel statusBar;

   
    private static final String USERS_FILE = "users.dat";
    private static final String BOOKS_FILE = "books.dat";
    private static final String BORROW_FILE = "borrow.dat";
    private static final String LOG_FILE = "app.log";
    private static final String PROFILE_PICS_DIR = "profile_pictures";
    private static final String BOOK_COVERS_DIR = "book_covers";

    
    private static final int MAX_BORROW_LIMIT = 5;

   
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_DATE;

  
    public static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");

    private JPanel sidebarPanel;
    private JLabel profileImageLabel; 
    private ImageIcon profileImage;
    private static final int PROFILE_IMAGE_SIZE = 80; 
    private static final Color SIDEBAR_BG = new Color(33, 37, 41);      
    private static final Color SIDEBAR_HOVER = new Color(52, 58, 64);   
    private static final Color SIDEBAR_TEXT = new Color(248, 249, 250); 
    private static final Color SIDEBAR_ACCENT = new Color(47, 128, 237); 
    private static final Color SIDEBAR_SEPARATOR = new Color(73, 80, 87);
    private static final Font SIDEBAR_TITLE_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font SIDEBAR_TEXT_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font SIDEBAR_SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    private static final int SIDEBAR_WIDTH = 240; 
    
   
    private static final Color STATUS_ONLINE = new Color(40, 167, 69); 
    private static final Color STATUS_OFFLINE = new Color(108, 117, 125); 
    private String lastLoginTime;

  
    private javax.swing.Timer slideTimer;
    private boolean isSidebarVisible = false;
    private JButton toggleSidebarButton;
    private int ANIMATION_STEPS = 10; 
    private int ANIMATION_INTERVAL = 10;  

  
    private JPanel mainContentPanel;

 
    private JLabel booksValueLabel, membersValueLabel;
    private JLabel issuedValueLabel, returnedValueLabel, notReturnedValueLabel;
    private JLabel dateValueLabel;
    private JLabel borrowBooksValueLabel, returnBooksValueLabel;

   
    private Map<String, Integer> monthlyRegistrations;
    private Map<Integer, Integer> yearlyRegistrations;
    private Map<String, Map<Book, Integer>> monthlyBorrowedBooks;
    private Map<Integer, Map<Book, Integer>> yearlyBorrowedBooks;

    private static final int BOOKS_PER_PAGE = 10;
    private int currentPage = 1;

    public LibrarySystemApp() {
        setLookAndFeel();

        users = loadUsers();
        books = loadBooks();
        borrowRecords = loadBorrowRecords();

     
        if (books.isEmpty()) {
            addSampleBooks();
        }

        
        String[] columns = {"Cover", "Title", "Author", "Year", "Genre", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;  
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(100); 
        
       
        table.getColumnModel().getColumn(0).setCellRenderer(new BookCoverRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(80);

setTitle("LibraHub");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

       
        JPanel mainContainer = new JPanel(new BorderLayout());
        
       
        JPanel mainContentPanel = new JPanel(new AnimatedCardLayout());
        
       
        authCardLayout = new CardLayout();
        authPanel = new JPanel(authCardLayout);
        authPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        authPanel.add(buildRegisterPanel(), "register");
        authPanel.add(buildLoginPanel(), "login");
        authCardLayout.show(authPanel, "login");

        
        libraryPanel = buildLibraryPanel();

        
        mainContentPanel.add(authPanel, "auth");
        mainContentPanel.add(libraryPanel, "library");

      
        setupSidebarMenu();

       
        mainContainer.add(sidebarPanel, BorderLayout.WEST);
        mainContainer.add(mainContentPanel, BorderLayout.CENTER);

      
        getContentPane().add(mainContainer);

      
        statusBar = new JLabel(" ");
        statusBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        statusBar.setFont(new Font("Arial", Font.ITALIC, 12));
        getContentPane().add(statusBar, BorderLayout.SOUTH);

        
        sidebarPanel.setVisible(false);
        toggleSidebarButton.setVisible(false);
        ((CardLayout) mainContentPanel.getLayout()).show(mainContentPanel, "auth");

       
        this.mainContentPanel = mainContentPanel;

      
        refreshTable();

       
        monthlyRegistrations = new HashMap<>();
        yearlyRegistrations = new HashMap<>();
        monthlyBorrowedBooks = new HashMap<>();
        yearlyBorrowedBooks = new HashMap<>();
        
      
        loadStatistics();
    }

    private void setLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            log("Error setting Look and Feel: " + ex.getMessage());
        }
    }

    private void setupMenuBar() {
       
    }

    private void showStatisticsDialog() {
        if (statisticsDialog == null) {
            statisticsDialog = new AnimatedDialog(this, "Statistics Dashboard", false);
            statisticsDialog.setSize(900, 700);
            statisticsDialog.setLocationRelativeTo(this);

       
            JPanel titlePanel = new JPanel(new BorderLayout());
            titlePanel.setBackground(new Color(248, 249, 250));
            titlePanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

            JLabel titleLabel = new JLabel("Statistics Dashboard");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            titlePanel.add(titleLabel, BorderLayout.WEST);

            JButton closeButton = new JButton("×");
            closeButton.setFont(new Font("Arial", Font.BOLD, 16));
            closeButton.setForeground(new Color(108, 117, 125));
            closeButton.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            closeButton.setFocusPainted(false);
            closeButton.setContentAreaFilled(false);
            closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            closeButton.addActionListener(e -> statisticsDialog.dispose());
            closeButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    closeButton.setForeground(new Color(33, 37, 41));
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    closeButton.setForeground(new Color(108, 117, 125));
                }
            });
            titlePanel.add(closeButton, BorderLayout.EAST);

            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.add(titlePanel, BorderLayout.NORTH);

            JPanel contentPanel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weightx = 1.0;
            gbc.weighty = 1.0;
            gbc.insets = new Insets(10, 10, 10, 10);

           
            SwingWorker<Map<String, Integer>, Void> monthlyWorker = new SwingWorker<>() {
                @Override
                protected Map<String, Integer> doInBackground() {
                    return getMonthlyTopBooks();
                }
                
                @Override
                protected void done() {
                    try {
                        Map<String, Integer> monthlyData = get();
                        ChartPanel monthlyChart = new ChartPanel(monthlyData, 
                            "Most Borrowed Books This Month", "Book", "Borrows", 
                            true, new Color(47, 128, 237));
                        gbc.gridx = 0;
                        gbc.gridy = 0;
                        contentPanel.add(monthlyChart, gbc);
                        contentPanel.revalidate();
                        contentPanel.repaint();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            monthlyWorker.execute();

          
            SwingWorker<Map<String, Integer>, Void> yearlyWorker = new SwingWorker<>() {
                @Override
                protected Map<String, Integer> doInBackground() {
                    return getYearlyTopBooks();
                }
                
                @Override
                protected void done() {
                    try {
                        Map<String, Integer> yearlyData = get();
                        ChartPanel yearlyChart = new ChartPanel(yearlyData,
                            "Most Borrowed Books This Year", "Book", "Borrows",
                            true, new Color(40, 167, 69));
                        gbc.gridx = 0;
                        gbc.gridy = 1;
                        contentPanel.add(yearlyChart, gbc);
                        contentPanel.revalidate();
                        contentPanel.repaint();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            yearlyWorker.execute();

          
            if (loggedInUser != null && "admin".equalsIgnoreCase(loggedInUser.getRole())) {
                JPanel summaryPanel = new JPanel(new GridLayout(2, 2, 10, 10));
                summaryPanel.setBorder(BorderFactory.createTitledBorder("Summary"));
                
                totalUsersLabel = new JLabel("Total Users: " + users.size());
                totalBooksLabel = new JLabel("Total Books: " + books.size());
                borrowedBooksLabel = new JLabel("Currently Borrowed: " + 
                    borrowRecords.stream().filter(r -> !r.isReturned()).count());
                overdueBooksLabel = new JLabel("Overdue Books: " + 
                    borrowRecords.stream().filter(r -> !r.isReturned() && 
                        r.getDueDate().isBefore(LocalDate.now())).count());
                
                summaryPanel.add(totalUsersLabel);
                summaryPanel.add(totalBooksLabel);
                summaryPanel.add(borrowedBooksLabel);
                summaryPanel.add(overdueBooksLabel);

                gbc.gridx = 0;
                gbc.gridy = 2;
                gbc.weighty = 0.2;
                contentPanel.add(summaryPanel, gbc);
            }

            mainPanel.add(new JScrollPane(contentPanel), BorderLayout.CENTER);
            statisticsDialog.add(mainPanel);
        }

        refreshStatistics();
        statisticsDialog.setVisible(true);
    }

    private Map<String, Integer> getLast12MonthsData() {
        Map<String, Integer> data = new LinkedHashMap<>();
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM yyyy");
        
        for (int i = 11; i >= 0; i--) {
            LocalDate date = now.minusMonths(i);
            String month = date.format(formatter);
            data.put(month, monthlyRegistrations.getOrDefault(month, 0));
        }
        return data;
    }

    private Map<String, Integer> getLast5YearsData() {
        Map<String, Integer> data = new LinkedHashMap<>();
        int currentYear = LocalDate.now().getYear();
        
        for (int i = 4; i >= 0; i--) {
            int year = currentYear - i;
            data.put(String.valueOf(year), yearlyRegistrations.getOrDefault(year, 0));
        }
        return data;
    }

    private Map<String, Integer> getMonthlyTopBooks() {
        String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM yyyy"));
        Map<Book, Integer> books = monthlyBorrowedBooks.getOrDefault(currentMonth, new HashMap<>());
        return getTopBooks(books);
    }

    private Map<String, Integer> getYearlyTopBooks() {
        int currentYear = LocalDate.now().getYear();
        Map<Book, Integer> books = yearlyBorrowedBooks.getOrDefault(currentYear, new HashMap<>());
        return getTopBooks(books);
    }

    private Map<String, Integer> getTopBooks(Map<Book, Integer> books) {
        return books.entrySet().stream()
                   .sorted(Map.Entry.<Book, Integer>comparingByValue().reversed())
                   .limit(5)
                   .collect(Collectors.toMap(
                       e -> e.getKey().getTitle().length() > 15 ? 
                           e.getKey().getTitle().substring(0, 12) + "..." : 
                           e.getKey().getTitle(),
                       Map.Entry::getValue,
                       (v1, v2) -> v1,
                       LinkedHashMap::new
                   ));
    }

    private void refreshStatistics() {
        if (totalUsersLabel == null)
            return;
        totalUsersLabel.setText("Total Registered Users: " + users.size());
        totalBooksLabel.setText("Total Books in Library: " + books.size());
        long borrowedCount = borrowRecords.stream().filter(r -> !r.isReturned()).count();
        borrowedBooksLabel.setText("Currently Borrowed Books: " + borrowedCount);
        LocalDate today = LocalDate.now();
        long overdueCount = borrowRecords.stream()
                .filter(r -> !r.isReturned() && r.getDueDate().isBefore(today)).count();
        overdueBooksLabel.setText("Overdue Books: " + overdueCount);
    }

    private void showAboutDialog() {
        String message = "<html><h2>Library System App</h2>" +
                "<p>Version 1.2</p>" +
                "<p>Developed by GROUP 1</p>" +
                "<p>This application supports user management, book lending, admin management, profiles, and statistics.</p></html>";
        JOptionPane.showMessageDialog(this, message, "About", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel buildRegisterPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                try {
                    URL imageUrl = getClass().getResource("/library_background.jpg");
                    if (imageUrl != null) {
                        BufferedImage bgImage = ImageIO.read(imageUrl);
                        g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                    } else {
                        setBackground(new Color(245, 245, 245)); 
                    }
                } catch (IOException e) {
                    setBackground(new Color(245, 245, 245)); 
                }
            }
        };
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

      
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(255, 255, 255, 240)); 
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));

     
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setOpaque(false);
        try {
           
            URL iconUrl = getClass().getResource("/book_icon.png");
            if (iconUrl != null) {
                BufferedImage iconImage = ImageIO.read(iconUrl);
                Image scaledIcon = iconImage.getScaledInstance(32, 32, Image.SCALE_SMOOTH);
                JLabel iconLabel = new JLabel(new ImageIcon(scaledIcon));
                titlePanel.add(iconLabel);
            }
        } catch (IOException e) {
           
        }

        JLabel titleLabel = new JLabel("Create New Account");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(47, 128, 237)); 
        titlePanel.add(titleLabel);

        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        formGbc.insets = new Insets(8, 8, 8, 8);
        formGbc.gridwidth = 2;
        formGbc.gridx = 0;
        formGbc.gridy = 0;
        formPanel.add(titlePanel, formGbc);
        formGbc.gridwidth = 1;

       
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 14);
        Color labelColor = new Color(60, 60, 60);

    
        formGbc.gridx = 0;
        formGbc.gridy = 1;
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(labelFont);
        nameLabel.setForeground(labelColor);
        formPanel.add(nameLabel, formGbc);
        formGbc.gridx = 1;
        regNameField = createStyledTextField(20);
        formPanel.add(regNameField, formGbc);

      
        formGbc.gridx = 0;
        formGbc.gridy = 2;
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(labelFont);
        usernameLabel.setForeground(labelColor);
        formPanel.add(usernameLabel, formGbc);
        formGbc.gridx = 1;
        regUsernameField = createStyledTextField(20);
        formPanel.add(regUsernameField, formGbc);

      
        formGbc.gridx = 0;
        formGbc.gridy = 3;
        JLabel courseLabel = new JLabel("Course:");
        courseLabel.setFont(labelFont);
        courseLabel.setForeground(labelColor);
        formPanel.add(courseLabel, formGbc);
        formGbc.gridx = 1;
        String[] courses = {"BSIT", "BSCPE", "BSTM", "BSBA", "BSPSCHY"};
        regCourseCombo = createStyledComboBox(courses);
        formPanel.add(regCourseCombo, formGbc);

       
        formGbc.gridx = 0;
        formGbc.gridy = 4;
        JLabel yearLabel = new JLabel("Year Level:");
        yearLabel.setFont(labelFont);
        yearLabel.setForeground(labelColor);
        formPanel.add(yearLabel, formGbc);
        formGbc.gridx = 1;
        String[] years = {"1st Year", "2nd Year", "3rd Year", "4th Year"};
        regYearCombo = createStyledComboBox(years);
        regYearCombo.setBackground(Color.WHITE);
        regYearCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (isSelected) {
                    setBackground(new Color(200, 200, 200));
                } else {
                    setBackground(Color.WHITE);
                }
                return c;
            }
        });
        formPanel.add(regYearCombo, formGbc);

       
        formGbc.gridx = 0;
        formGbc.gridy = 5;
        JLabel semesterLabel = new JLabel("Semester:");
        semesterLabel.setFont(labelFont);
        semesterLabel.setForeground(labelColor);
        formPanel.add(semesterLabel, formGbc);
        formGbc.gridx = 1;
        String[] semesters = {"1st Semester", "2nd Semester"};
        regSemesterCombo = createStyledComboBox(semesters);
        regSemesterCombo.setBackground(Color.WHITE);
        regSemesterCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (isSelected) {
                    setBackground(new Color(200, 200, 200));
                } else {
                    setBackground(Color.WHITE);
                }
                return c;
            }
        });
        formPanel.add(regSemesterCombo, formGbc);

    
        formGbc.gridx = 0;
        formGbc.gridy = 6;
        JLabel ageLabel = new JLabel("Age:");
        ageLabel.setFont(labelFont);
        ageLabel.setForeground(labelColor);
        formPanel.add(ageLabel, formGbc);
        formGbc.gridx = 1;
        regAgeField = createStyledTextField(20);
        formPanel.add(regAgeField, formGbc);

     
        formGbc.gridx = 0;
        formGbc.gridy = 7;
        JLabel genderLabel = new JLabel("Gender:");
        genderLabel.setFont(labelFont);
        genderLabel.setForeground(labelColor);
        formPanel.add(genderLabel, formGbc);
        formGbc.gridx = 1;
        regGenderCombo = createStyledComboBox(new String[]{"Male", "Female", "Other"});
        formPanel.add(regGenderCombo, formGbc);

      
        formGbc.gridx = 0;
        formGbc.gridy = 8;
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(labelFont);
        passwordLabel.setForeground(labelColor);
        formPanel.add(passwordLabel, formGbc);
        formGbc.gridx = 1;
        regPasswordField = createStyledPasswordField(25);
        formPanel.add(regPasswordField, formGbc);

       
        formGbc.gridx = 0;
        formGbc.gridy = 9;
        JLabel confirmPasswordLabel = new JLabel("Confirm Password:");
        confirmPasswordLabel.setFont(labelFont);
        confirmPasswordLabel.setForeground(labelColor);
        formPanel.add(confirmPasswordLabel, formGbc);
        formGbc.gridx = 1;
        regConfirmPasswordField = createStyledPasswordField(25);
        formPanel.add(regConfirmPasswordField, formGbc);

        
        formGbc.gridx = 1;
        formGbc.gridy = 10;
        regShowPasswordCheck = new JCheckBox("Show Password");
        regShowPasswordCheck.setFont(labelFont);
        regShowPasswordCheck.setForeground(labelColor);
        regShowPasswordCheck.setFocusable(false);
        regShowPasswordCheck.setOpaque(false);
        regShowPasswordCheck.addActionListener(e -> {
            char echo = regShowPasswordCheck.isSelected() ? 0 : '*';
            regPasswordField.setEchoChar(echo);
            regConfirmPasswordField.setEchoChar(echo);
        });
        formPanel.add(regShowPasswordCheck, formGbc);

      
        formGbc.gridx = 0;
        formGbc.gridy = 11;
        formGbc.gridwidth = 2;
        regSubmitButton = new JButton("Register");
        regSubmitButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        regSubmitButton.setBackground(new Color(240, 240, 240));  
        regSubmitButton.setForeground(Color.BLACK); 
        regSubmitButton.setFocusPainted(false);
        regSubmitButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1), 
            BorderFactory.createEmptyBorder(9, 19, 9, 19)
        ));
        regSubmitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        formPanel.add(regSubmitButton, formGbc);

        
        formGbc.gridy = 12;
        regSwitchToLoginButton = new JButton("Already have an account? Login");
        regSwitchToLoginButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        regSwitchToLoginButton.setForeground(new Color(51, 51, 153));
        regSwitchToLoginButton.setBorderPainted(false);
        regSwitchToLoginButton.setContentAreaFilled(false);
        regSwitchToLoginButton.setFocusPainted(false);
        regSwitchToLoginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        formPanel.add(regSwitchToLoginButton, formGbc);

        
        regSubmitButton.addActionListener(e -> registerUser());
        regSwitchToLoginButton.addActionListener(e -> authCardLayout.show(authPanel, "login"));

       
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(formPanel, gbc);

        return panel;
    }

    
    private JTextField createStyledTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    
    private JPasswordField createStyledPasswordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

   
    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return comboBox;
    }

    private JPanel buildLoginPanel() {
       
        JPanel loginPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
              
                try {
                   
                    URL imageUrl = getClass().getResource("/library_background.jpg");
                    if (imageUrl != null) {
                        BufferedImage bgImage = ImageIO.read(imageUrl);
                        g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                    } else {
                        setBackground(new Color(245, 245, 245)); 
                    }
                } catch (IOException e) {
                    setBackground(new Color(245, 245, 245)); 
                }
            }
        };
        loginPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

       
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(255, 255, 255, 220));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));

      
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setOpaque(false);
        try {
           
            URL iconUrl = getClass().getResource("/book_icon.png");
            if (iconUrl != null) {
                BufferedImage iconImage = ImageIO.read(iconUrl);
                Image scaledIcon = iconImage.getScaledInstance(32, 32, Image.SCALE_SMOOTH);
                JLabel iconLabel = new JLabel(new ImageIcon(scaledIcon));
                titlePanel.add(iconLabel);
            }
        } catch (IOException e) {
            
        }

        JLabel titleLabel = new JLabel("Library Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(51, 51, 153)); 
        titlePanel.add(titleLabel);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 0, 20, 0);
        formPanel.add(titlePanel, gbc);

      
        gbc.gridy++;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        JLabel usernameLabel = new JLabel("Login ID");
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(usernameLabel, gbc);

        gbc.gridy++;
        loginUsernameField = new JTextField(20);
        loginUsernameField.setPreferredSize(new Dimension(200, 30));
        formPanel.add(loginUsernameField, gbc);

      
        gbc.gridy++;
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(passwordLabel, gbc);

        gbc.gridy++;
        loginPasswordField = new JPasswordField(20);
        loginPasswordField.setPreferredSize(new Dimension(200, 30));
        formPanel.add(loginPasswordField, gbc);

        
        gbc.gridy++;
        loginShowPasswordCheck = new JCheckBox("Show Password");
        loginShowPasswordCheck.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        loginShowPasswordCheck.setOpaque(false);
        loginShowPasswordCheck.setFocusPainted(false);
        formPanel.add(loginShowPasswordCheck, gbc);
        loginShowPasswordCheck.addActionListener(e -> {
            if (loginShowPasswordCheck.isSelected()) {
                loginPasswordField.setEchoChar((char) 0);
            } else {
                loginPasswordField.setEchoChar('•');
            }
        });

      
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);

   
        loginSubmitButton = new JButton("Login");
        loginSubmitButton.setPreferredSize(new Dimension(100, 35));
        loginSubmitButton.setBackground(new Color(51, 51, 153));
        loginSubmitButton.setForeground(Color.WHITE);
        loginSubmitButton.setFocusPainted(false);
        loginSubmitButton.setBorderPainted(false);
        buttonPanel.add(loginSubmitButton);

       
        JButton forgotPasswordButton = new JButton("Forgot Password?");
        forgotPasswordButton.setPreferredSize(new Dimension(130, 35));
        forgotPasswordButton.setContentAreaFilled(false);
        forgotPasswordButton.setBorderPainted(false);
        forgotPasswordButton.setForeground(new Color(51, 51, 153));
        forgotPasswordButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        buttonPanel.add(forgotPasswordButton);

        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 0, 10, 0);
        formPanel.add(buttonPanel, gbc);


        gbc.gridy++;
        loginSwitchToRegisterButton = new JButton("Don't have an account? Register");
        loginSwitchToRegisterButton.setContentAreaFilled(false);
        loginSwitchToRegisterButton.setBorderPainted(false);
        loginSwitchToRegisterButton.setForeground(new Color(51, 51, 153));
        loginSwitchToRegisterButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        formPanel.add(loginSwitchToRegisterButton, gbc);

       
        loginPanel.add(formPanel);

       
        loginSubmitButton.addActionListener(e -> loginUser());
        loginSwitchToRegisterButton.addActionListener(e -> {
            authCardLayout.show(authPanel, "register");
            clearStatusBar();
        });
        forgotPasswordButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                "Please contact your system administrator to reset your password.",
                "Forgot Password",
                JOptionPane.INFORMATION_MESSAGE);
        });

        return loginPanel;
    }

    private JPanel buildLibraryPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                try {
                    URL imageUrl = getClass().getResource("/library_main_background.jpg");
                    if (imageUrl != null) {
                        BufferedImage bgImage = ImageIO.read(imageUrl);
                       
                        BufferedImage blurredImage = new BufferedImage(
                            bgImage.getWidth(), bgImage.getHeight(), BufferedImage.TYPE_INT_RGB);
                        Graphics2D g2d = blurredImage.createGraphics();
                        g2d.drawImage(bgImage, 0, 0, null);
                        g2d.dispose();
                        
                       
                        for (int i = 0; i < 3; i++) {
                            blurredImage = applyBoxBlur(blurredImage, 3);
                        }
                        
                       
                        g.drawImage(blurredImage, 0, 0, getWidth(), getHeight(), this);
                        
                        
                        g.setColor(new Color(0, 0, 0, 64));
                        g.fillRect(0, 0, getWidth(), getHeight());
                    } else {
                        setBackground(new Color(245, 245, 245));
                    }
                } catch (IOException e) {
                    setBackground(new Color(245, 245, 245));
                }
            }
            
            private BufferedImage applyBoxBlur(BufferedImage source, int radius) {
                BufferedImage result = new BufferedImage(
                    source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_RGB);
                
                int[] pixels = source.getRGB(0, 0, source.getWidth(), source.getHeight(), null, 0, source.getWidth());
                int[] outputPixels = new int[pixels.length];
                
               
                for (int y = 0; y < source.getHeight(); y++) {
                    for (int x = 0; x < source.getWidth(); x++) {
                        int r = 0, g = 0, b = 0, count = 0;
                        for (int i = -radius; i <= radius; i++) {
                            int px = x + i;
                            if (px >= 0 && px < source.getWidth()) {
                                int rgb = pixels[y * source.getWidth() + px];
                                r += (rgb >> 16) & 0xff;
                                g += (rgb >> 8) & 0xff;
                                b += rgb & 0xff;
                                count++;
                            }
                        }
                        outputPixels[y * source.getWidth() + x] = 
                            ((r / count) << 16) | ((g / count) << 8) | (b / count);
                    }
                }
                
               
                pixels = outputPixels.clone();
                for (int x = 0; x < source.getWidth(); x++) {
                    for (int y = 0; y < source.getHeight(); y++) {
                        int r = 0, g = 0, b = 0, count = 0;
                        for (int i = -radius; i <= radius; i++) {
                            int py = y + i;
                            if (py >= 0 && py < source.getHeight()) {
                                int rgb = pixels[py * source.getWidth() + x];
                                r += (rgb >> 16) & 0xff;
                                g += (rgb >> 8) & 0xff;
                                b += rgb & 0xff;
                                count++;
                            }
                        }
                        outputPixels[y * source.getWidth() + x] = 
                            ((r / count) << 16) | ((g / count) << 8) | (b / count);
                    }
                }
                
                result.setRGB(0, 0, source.getWidth(), source.getHeight(), outputPixels, 0, source.getWidth());
                return result;
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

       
        JPanel contentPanel = new JPanel(new BorderLayout(10, 20));
        contentPanel.setBackground(new Color(255, 255, 255, 230)); // Increased opacity
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 100), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        leftHeader.setOpaque(false);
        JLabel dashboardLabel = new JLabel("Dashboard");
        dashboardLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        dashboardLabel.setForeground(Color.WHITE);
        leftHeader.add(dashboardLabel);
        
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        rightHeader.setOpaque(false);
        
        
        String userRole = (loggedInUser != null && "admin".equalsIgnoreCase(loggedInUser.getRole())) ? "Admin" : "User";
        JLabel roleLabel = new JLabel(userRole);
        roleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        if ("Admin".equals(userRole)) {
            roleLabel.setForeground(new Color(220, 53, 69)); 
        } else {
            roleLabel.setForeground(new Color(40, 167, 69)); 
        }
        
        
        if (loggedInUser != null) {
            JLabel welcomeLabel = new JLabel("Welcome, " + loggedInUser.getName());
            welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            welcomeLabel.setForeground(Color.WHITE);
            rightHeader.add(welcomeLabel);
            rightHeader.add(new JLabel(" | ") {{ setForeground(Color.WHITE); }});  // Separator
        }
        
        rightHeader.add(roleLabel);
        
        headerPanel.add(leftHeader, BorderLayout.WEST);
        headerPanel.add(rightHeader, BorderLayout.EAST);
        
       
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        boolean isAdmin = loggedInUser != null && "admin".equalsIgnoreCase(loggedInUser.getRole());

        statsPanel.add(createInfoCard("Books", "3", new Color(0, 192, 239), "B"));
        
        if (isAdmin) {
            statsPanel.add(createInfoCard("Members", "2", new Color(0, 166, 90), "M"));
        } else {
            statsPanel.add(createInfoCard("Borrow Books", "2", new Color(0, 166, 90), "B"));
        }

        if (isAdmin) {
            statsPanel.add(createInfoCard("Add Books", "0", new Color(243, 156, 18), "+"));
        } else {
            statsPanel.add(createInfoCard("Return Books", "0", new Color(243, 156, 18), "R"));
        }

       
        JPanel statusPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statusPanel.setOpaque(false);

        statusPanel.add(createStatusCard("Borrowed Books", "2", new Color(0, 192, 239), "📚"));
        statusPanel.add(createStatusCard("Returned Books", "1", new Color(0, 166, 90), "✓"));
        if (loggedInUser != null && "admin".equalsIgnoreCase(loggedInUser.getRole())) {
            statusPanel.add(createStatusCard("Not Returned Books", "3", new Color(243, 156, 18), "⚠️"));
        } else {
            statusPanel.add(createStatusCard("Recommended Books", "3", new Color(243, 156, 18), "⭐"));
        }

        
        JPanel datePanel = createDatePanel(LocalDate.now().format(DATE_FORMATTER), new Color(221, 75, 57));
        statusPanel.add(datePanel);

        contentPanel.add(statsPanel, BorderLayout.NORTH);
        contentPanel.add(statusPanel, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        return mainPanel;
    }

    private JPanel createInfoCard(String title, String value, Color color, String icon) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

    
        JPanel leftContent = new JPanel(new GridLayout(2, 1, 5, 5));
        leftContent.setBackground(color);
        
      
        String realValue = calculateCardValue(title);
        
        JLabel valueLabel = new JLabel(realValue);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 36));
        valueLabel.setForeground(Color.WHITE);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        titleLabel.setForeground(Color.WHITE);
        
        leftContent.add(valueLabel);
        leftContent.add(titleLabel);

      
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Arial", Font.BOLD, 48));
        iconLabel.setForeground(new Color(255, 255, 255, 128));
        
      
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(color);
        JButton moreInfoBtn = new JButton("More info >");
        moreInfoBtn.setBorderPainted(false);
        moreInfoBtn.setContentAreaFilled(false);
        moreInfoBtn.setForeground(Color.WHITE);
        moreInfoBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        bottomPanel.add(moreInfoBtn, BorderLayout.WEST);

        card.add(leftContent, BorderLayout.WEST);
        card.add(iconLabel, BorderLayout.EAST);
        card.add(bottomPanel, BorderLayout.SOUTH);

      
        if ("Books".equals(title)) {
            booksValueLabel = valueLabel;
        } else if ("Members".equals(title)) {
            membersValueLabel = valueLabel;
        } else if ("Borrow Books".equals(title) || "Return Books".equals(title)) {
          
            if (title.equals("Borrow Books")) {
                borrowBooksValueLabel = valueLabel;
            } else {
                returnBooksValueLabel = valueLabel;
            }
        }

        
        MouseAdapter cardClickListener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if ("Books".equals(title)) {
                    showAllBooksDialog();
                } else if ("Members".equals(title) && loggedInUser != null && "admin".equalsIgnoreCase(loggedInUser.getRole())) {
                    showMembersManagementDialog();
                } else if ("Add Books".equals(title) && loggedInUser != null && "admin".equalsIgnoreCase(loggedInUser.getRole())) {
                    showBookManagementDialog();
                } else if ("Borrow Books".equals(title)) {
                    showBorrowBooksDialog();
                } else if ("Return Books".equals(title)) {
                    showReturnBooksDialog();
                }
            }
        };

        
        card.addMouseListener(cardClickListener);
        leftContent.addMouseListener(cardClickListener);
        valueLabel.addMouseListener(cardClickListener);
        titleLabel.addMouseListener(cardClickListener);
        iconLabel.addMouseListener(cardClickListener);

        return card;
    }

    private void showBorrowBooksDialog() {
        JDialog dialog = new JDialog(this, "Borrow Books", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(900, 600);
        dialog.setLocationRelativeTo(this);

    
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(20);
        JComboBox<String> searchTypeCombo = new JComboBox<>(new String[]{"Title", "Author", "Genre"});
        JButton searchButton = new JButton("Search");

        searchPanel.add(new JLabel("Search by:"));
        searchPanel.add(searchTypeCombo);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

     
        String[] columns = {"Cover", "Title", "Author", "Genre", "Year", "Status", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; 
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 6 ? JButton.class : String.class;
            }
        };

        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(35); 

     
       
        table.getColumnModel().getColumn(0).setCellRenderer(new BookCoverRenderer());
        table.setRowHeight(100);
        table.getColumnModel().getColumn(0).setPreferredWidth(80);

        
        table.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox()));

      
        ActionListener refreshTableListener = e -> {
            model.setRowCount(0);
            String searchText = searchField.getText().toLowerCase().trim();
            String searchType = (String) searchTypeCombo.getSelectedItem();

            books.stream()
                .filter(book -> "Available".equalsIgnoreCase(book.getStatus()))
                .filter(book -> {
                    if (searchText.isEmpty()) return true;
                    switch (searchType) {
                        case "Title": return book.getTitle().toLowerCase().contains(searchText);
                        case "Author": return book.getAuthor().toLowerCase().contains(searchText);
                        case "Genre": return book.getGenre().toLowerCase().contains(searchText);
                        default: return true;
                    }
                })
                .forEach(book -> model.addRow(new Object[]{
                    book,
                    book.getTitle(),
                    book.getAuthor(),
                    book.getGenre(),
                    book.getPublicationYear(),
                    book.getStatus(),
                    "Borrow"  
                }));
        };

        searchButton.addActionListener(refreshTableListener);
        searchField.addActionListener(refreshTableListener);

       
        refreshTableListener.actionPerformed(null);

       
        dialog.add(searchPanel, BorderLayout.NORTH);
        dialog.add(new JScrollPane(table), BorderLayout.CENTER);

      
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(closeButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    
    private class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setFont(new Font("Arial", Font.BOLD, 12));
            setForeground(Color.WHITE);
            setBackground(new Color(40, 167, 69)); 
            setBorderPainted(false);
            setFocusPainted(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText(value.toString());
            return this;
        }
    }

   
    private class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        protected String label;
        protected boolean isPushed;
        protected int currentRow;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.setForeground(Color.WHITE);
            button.setBackground(new Color(40, 167, 69)); 
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            
            button.addActionListener(e -> {
                fireEditingStopped();
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = value.toString();
            button.setText(label);
            currentRow = row;
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                try {
                   
                    JTable table = (JTable) button.getParent();
                    if (table != null && currentRow >= 0 && currentRow < table.getModel().getRowCount()) {
                        String title = (String) table.getModel().getValueAt(currentRow, 1);
                        
                        Book selectedBook = books.stream()
                            .filter(b -> b.getTitle().equals(title))
                            .findFirst()
                            .orElse(null);

                        if (selectedBook != null) {
                            if (borrowReturnBookWithConfirmation(selectedBook)) {
                                SwingUtilities.invokeLater(() -> {
                                    DefaultTableModel model = (DefaultTableModel) table.getModel();
                                    if (currentRow >= 0 && currentRow < model.getRowCount()) {
                                        model.removeRow(currentRow);
                                    }
                                   
                                    if (borrowBooksValueLabel != null) {
                                        borrowBooksValueLabel.setText(calculateCardValue("Borrow Books"));
                                    }
                                });
                            }
                        }
                    }
                } catch (Exception ex) {
                   
                    log("Error in ButtonEditor: " + ex.getMessage());
                }
            }
            isPushed = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }

    private void showReturnBooksDialog() {
        List<BorrowRecord> userBorrowedBooks = borrowRecords.stream()
            .filter(r -> r.getUser().equals(loggedInUser) && !r.isReturned())
            .collect(Collectors.toList());

        if (userBorrowedBooks.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "You have no books to return.",
                "No Borrowed Books",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "Return Books", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(900, 600);
        dialog.setLocationRelativeTo(this);

        String[] columns = {"Cover", "Title", "Author", "Borrow Date", "Due Date", "Status", "Late Fee", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 7 ? JButton.class : String.class;
            }
        };

        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(100); 

       
        table.getColumnModel().getColumn(0).setCellRenderer(new BookCoverRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
       
        
        class OrangeButtonRenderer extends JButton implements TableCellRenderer {
            public OrangeButtonRenderer() {
                setOpaque(true);
                setFont(new Font("Arial", Font.BOLD, 12));
                setForeground(Color.WHITE);
                setBackground(new Color(243, 156, 18));
                setBorderPainted(false);
                setFocusPainted(false);
            }

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                setText(value.toString());
                return this;
            }
        }

       
        table.getColumnModel().getColumn(7).setCellRenderer(new OrangeButtonRenderer());
        table.getColumnModel().getColumn(7).setCellEditor(new ButtonEditor(new JCheckBox()) {
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                    boolean isSelected, int row, int column) {
                button.setBackground(new Color(243, 156, 18)); 
                return super.getTableCellEditorComponent(table, value, isSelected, row, column);
            }

            @Override
            public Object getCellEditorValue() {
                if (isPushed) {
                    try {
                        JTable table = (JTable) button.getParent();
                        if (table != null && currentRow >= 0 && currentRow < table.getModel().getRowCount()) {
                            String title = (String) table.getModel().getValueAt(currentRow, 1);
                            
                            Book selectedBook = books.stream()
                                .filter(b -> b.getTitle().equals(title))
                                .findFirst()
                                .orElse(null);

                            if (selectedBook != null) {
                                handleBookReturn(selectedBook);
                               
                                SwingUtilities.invokeLater(() -> {
                                    DefaultTableModel model = (DefaultTableModel) table.getModel();
                                    if (currentRow >= 0 && currentRow < model.getRowCount()) {
                                        model.removeRow(currentRow);
                                    }
                                    
                                    if (returnBooksValueLabel != null) {
                                        returnBooksValueLabel.setText(calculateCardValue("Return Books"));
                                    }
                                   
                                    if (model.getRowCount() == 0) {
                                        Window win = SwingUtilities.getWindowAncestor(table);
                                        if (win != null) win.dispose();
                                    }
                                });
                            }
                        }
                    } catch (Exception ex) {
                        log("Error in Return ButtonEditor: " + ex.getMessage());
                    }
                }
                isPushed = false;
                return label;
            }
        });
        
        for (BorrowRecord record : userBorrowedBooks) {
            record.updateStatus();
            model.addRow(new Object[]{
                record.getBook(),
                record.getBook().getTitle(),
                record.getBook().getAuthor(),
                record.getDateBorrowed().format(DATE_FORMATTER),
                record.getDueDate().format(DATE_FORMATTER),
                record.getStatus(),
                String.format("$%.2f", record.getLateFee()),
                "Return"  
            });
        }
      
        dialog.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(closeButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private boolean borrowReturnBookWithConfirmation(Book book) {
        if (book == null) return false;
        if ("Available".equalsIgnoreCase(book.getStatus())) {
            return handleBookIssue(book);
        } else {
            handleBookReturn(book);
            return true;
        }
    }

    private void showBookManagementDialog() {
        JDialog bookDialog = new JDialog(this, "Book Management", true);
        bookDialog.setSize(1000, 700);
        bookDialog.setLocationRelativeTo(this);
        bookDialog.setLayout(new BorderLayout(10, 10));

       
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        contentPanel.setBackground(Color.WHITE);

        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBackground(Color.WHITE);
        JTextField searchField = new JTextField(20);
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        JComboBox<String> searchTypeCombo = new JComboBox<>(new String[]{"Title", "Author", "Genre", "Year"});
        searchTypeCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        JButton searchButton = new JButton("Search");
        searchButton.setFont(new Font("Arial", Font.BOLD, 14));
        searchButton.setBackground(new Color(0, 123, 255));
        searchButton.setForeground(Color.BLACK);

        searchPanel.add(new JLabel("Search by:"));
        searchPanel.add(searchTypeCombo);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

       
        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBackground(Color.WHITE);

       
        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Cover", "Title", "Author", "Year", "Genre", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable bookTable = new JTable(model);
        bookTable.setRowHeight(100);
        bookTable.setFont(new Font("Arial", Font.PLAIN, 14));
        bookTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

       
        bookTable.getColumnModel().getColumn(0).setPreferredWidth(100); // Cover
        bookTable.getColumnModel().getColumn(1).setPreferredWidth(250); // Title
        bookTable.getColumnModel().getColumn(2).setPreferredWidth(200); // Author
        bookTable.getColumnModel().getColumn(3).setPreferredWidth(80);  // Year
        bookTable.getColumnModel().getColumn(4).setPreferredWidth(150); // Genre
        bookTable.getColumnModel().getColumn(5).setPreferredWidth(100); // Status

       
        bookTable.getColumnModel().getColumn(0).setCellRenderer(new BookCoverRenderer());
        
        
        JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        paginationPanel.setBackground(Color.WHITE);
        
        JButton firstPageButton = new JButton("<<");
        JButton prevPageButton = new JButton("<");
        JLabel pageLabel = new JLabel("Page 1 of 1");
        JButton nextPageButton = new JButton(">");
        JButton lastPageButton = new JButton(">>");
        
        JComboBox<Integer> itemsPerPageCombo = new JComboBox<>(new Integer[]{10, 20, 50, 100});
        itemsPerPageCombo.setSelectedItem(BOOKS_PER_PAGE);
        
       
        for (JButton button : new JButton[]{firstPageButton, prevPageButton, nextPageButton, lastPageButton}) {
            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.setBackground(new Color(0, 123, 255));
            button.setForeground(Color.BLACK);
            button.setFocusPainted(false);
        }
        
        pageLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        itemsPerPageCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        
        paginationPanel.add(new JLabel("Items per page:"));
        paginationPanel.add(itemsPerPageCombo);
        paginationPanel.add(firstPageButton);
        paginationPanel.add(prevPageButton);
        paginationPanel.add(pageLabel);
        paginationPanel.add(nextPageButton);
        paginationPanel.add(lastPageButton);

       
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        buttonPanel.setBackground(Color.WHITE);

        JButton addButton = new JButton("Add Book");
        JButton editButton = new JButton("Edit Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton refreshButton = new JButton("Refresh");

      
        for (JButton button : new JButton[]{addButton, editButton, deleteButton, refreshButton}) {
            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.setFocusPainted(false);
        }

        addButton.setBackground(new Color(40, 167, 69));
        addButton.setForeground(Color.BLACK);
        editButton.setBackground(new Color(0, 123, 255));
        editButton.setForeground(Color.BLACK);
        deleteButton.setBackground(new Color(220, 53, 69));
        deleteButton.setForeground(Color.BLACK);
        refreshButton.setBackground(new Color(108, 117, 125));
        refreshButton.setForeground(Color.BLACK);

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

       
        tablePanel.add(new JScrollPane(bookTable), BorderLayout.CENTER);
        tablePanel.add(paginationPanel, BorderLayout.SOUTH);

        contentPanel.add(searchPanel, BorderLayout.NORTH);
        contentPanel.add(tablePanel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        bookDialog.add(contentPanel);

       
        AtomicInteger currentPage = new AtomicInteger(1);
        AtomicInteger totalPages = new AtomicInteger(1);
        AtomicInteger itemsPerPage = new AtomicInteger(BOOKS_PER_PAGE);
        
      
        List<Book> displayedBooks = new ArrayList<>(books);

       
        Consumer<Integer> updateTable = page -> {
            model.setRowCount(0);
            int start = (page - 1) * itemsPerPage.get();
            int end = Math.min(start + itemsPerPage.get(), displayedBooks.size());
            
            for (int i = start; i < end; i++) {
                Book book = displayedBooks.get(i);
                model.addRow(new Object[]{
                    book,
                        book.getTitle(),
                        book.getAuthor(),
                        book.getPublicationYear(),
                        book.getGenre(),
                        book.getStatus()
                    });
            }
            
            totalPages.set((int) Math.ceil((double) displayedBooks.size() / itemsPerPage.get()));
            pageLabel.setText(String.format("Page %d of %d", page, totalPages.get()));
            
           
            firstPageButton.setEnabled(page > 1);
            prevPageButton.setEnabled(page > 1);
            nextPageButton.setEnabled(page < totalPages.get());
            lastPageButton.setEnabled(page < totalPages.get());
        };

       
        firstPageButton.addActionListener(e -> {
            currentPage.set(1);
            updateTable.accept(1);
        });

        prevPageButton.addActionListener(e -> {
            if (currentPage.get() > 1) {
                currentPage.decrementAndGet();
                updateTable.accept(currentPage.get());
            }
        });

        nextPageButton.addActionListener(e -> {
            if (currentPage.get() < totalPages.get()) {
                currentPage.incrementAndGet();
                updateTable.accept(currentPage.get());
            }
        });

        lastPageButton.addActionListener(e -> {
            currentPage.set(totalPages.get());
            updateTable.accept(totalPages.get());
        });

        itemsPerPageCombo.addActionListener(e -> {
            itemsPerPage.set((Integer) itemsPerPageCombo.getSelectedItem());
            currentPage.set(1);
            updateTable.accept(1);
        });

        
        searchButton.addActionListener(e -> {
            String searchText = searchField.getText().trim().toLowerCase();
            String searchType = (String) searchTypeCombo.getSelectedItem();
            
            displayedBooks.clear();
            displayedBooks.addAll(books.stream()
                .filter(book -> {
                    String value = switch (searchType) {
                        case "Title" -> book.getTitle();
                        case "Author" -> book.getAuthor();
                        case "Genre" -> book.getGenre();
                        case "Year" -> book.getPublicationYear();
                        default -> "";
                    };
                    return value.toLowerCase().contains(searchText);
                })
                .collect(Collectors.toList()));
            
            currentPage.set(1);
            updateTable.accept(1);
        });

       
        addButton.addActionListener(e -> {
            addBook();
            displayedBooks.clear();
            displayedBooks.addAll(books);
            updateTable.accept(currentPage.get());
        });

       
        editButton.addActionListener(e -> {
            int selectedRow = bookTable.getSelectedRow();
            if (selectedRow != -1) {
                Book selectedBook = displayedBooks.get((currentPage.get() - 1) * itemsPerPage.get() + selectedRow);
                BookEditDialog dialog = new BookEditDialog(this, selectedBook);
                dialog.setVisible(true);
                if (dialog.isSaved()) {
                    displayedBooks.clear();
                    displayedBooks.addAll(books);
                    updateTable.accept(currentPage.get());
                }
                } else {
                JOptionPane.showMessageDialog(bookDialog, 
                    "Please select a book to edit.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            }
        });

       
        deleteButton.addActionListener(e -> {
            int selectedRow = bookTable.getSelectedRow();
            if (selectedRow != -1) {
            int confirm = JOptionPane.showConfirmDialog(bookDialog,
                    "Are you sure you want to delete this book?",
                    "Confirm Deletion",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                    Book selectedBook = displayedBooks.get((currentPage.get() - 1) * itemsPerPage.get() + selectedRow);
                    books.remove(selectedBook);
                    displayedBooks.remove(selectedBook);
                saveBooks();
                    
                 
                updateDashboardStats();
                
                   
                    int currentPageStartIndex = (currentPage.get() - 1) * itemsPerPage.get();
                    if (currentPageStartIndex >= displayedBooks.size() && currentPage.get() > 1) {
                        currentPage.decrementAndGet();
                    }
                    
                    updateTable.accept(currentPage.get());
                }
            } else {
                JOptionPane.showMessageDialog(bookDialog, 
                    "Please select a book to delete.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            }
        });

      
        refreshButton.addActionListener(e -> {
            books = loadBooks();
            displayedBooks.clear();
            displayedBooks.addAll(books);
            currentPage.set(1);
            updateTable.accept(1);
        });

       
        updateTable.accept(1);

       
        bookDialog.setVisible(true);
    }

    
    private JFormattedTextField createYearField() {
        JFormattedTextField field = new JFormattedTextField();
        field.setColumns(4);
        
        AbstractDocument doc = (AbstractDocument) field.getDocument();
        doc.setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (!string.matches("\\d+")) {
                    return;
                }
                
                String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                String resultingText = currentText.substring(0, offset) + string + currentText.substring(offset);
                
                if (resultingText.length() <= 4) {
                    try {
                        int year = Integer.parseInt(resultingText);
                        if (resultingText.length() == 4 && (year < 1000 || year > LocalDate.now().getYear())) {
                            return;
                        }
                        super.insertString(fb, offset, string, attr);
                    } catch (NumberFormatException e) {
                        return;
                    }
                }
            }
            
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (!text.isEmpty() && !text.matches("\\d+")) {
                    return;
                }
                
                String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                String resultingText = currentText.substring(0, offset) + text + currentText.substring(offset + length);
                
                if (resultingText.length() <= 4) {
                    try {
                        int year = Integer.parseInt(resultingText);
                        if (resultingText.length() == 4 && (year < 1000 || year > LocalDate.now().getYear())) {
                            return;
                        }
                        super.replace(fb, offset, length, text, attrs);
                    } catch (NumberFormatException e) {
                        return;
                    }
                }
            }
        });
        
        return field;
    }

    private void showAllBooksDialog() {
        JDialog booksDialog = new JDialog(this, "All Books", true);
        booksDialog.setLayout(new BorderLayout(10, 10));
        booksDialog.setSize(900, 600);
        booksDialog.setLocationRelativeTo(this);

        
        String[] columns = {"Cover", "Title", "Author", "Year", "Genre", "Status"};
        DefaultTableModel dialogTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable booksTable = new JTable(dialogTableModel);
        booksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        booksTable.setAutoCreateRowSorter(true);

     
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(20);
        setupSearchField(searchField);
        JComboBox<String> searchTypeCombo = new JComboBox<>(new String[]{"Title", "Author", "Genre", "Year"});
        JButton searchButton = new JButton("Search");

        searchPanel.add(new JLabel("Search by:"));
        searchPanel.add(searchTypeCombo);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

     
        JComboBox<String> availabilityFilter = new JComboBox<>(new String[]{"All", "Available", "Borrowed"});
        searchPanel.add(new JLabel("Status:"));
        searchPanel.add(availabilityFilter);

       
        for (Book book : books) {
            dialogTableModel.addRow(new Object[]{
                book,
                book.getTitle(),
                book.getAuthor(),
                book.getPublicationYear(),
                book.getGenre(),
                book.getStatus()
            });
        }

       
        booksTable.getColumnModel().getColumn(0).setCellRenderer(new BookCoverRenderer());
        booksTable.setRowHeight(100);
        booksTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        
        ActionListener searchListener = e -> {
            String searchText = searchField.getText().toLowerCase().trim();
            String searchType = (String) searchTypeCombo.getSelectedItem();
            String availability = (String) availabilityFilter.getSelectedItem();

            dialogTableModel.setRowCount(0);
            for (Book book : books) {
                boolean matchesSearch = searchText.isEmpty() ||
                    (searchType.equals("Title") && book.getTitle().toLowerCase().contains(searchText)) ||
                    (searchType.equals("Author") && book.getAuthor().toLowerCase().contains(searchText)) ||
                    (searchType.equals("Genre") && book.getGenre().toLowerCase().contains(searchText)) ||
                    (searchType.equals("Year") && book.getPublicationYear().toLowerCase().contains(searchText));

                boolean matchesAvailability = availability.equals("All") ||
                    (availability.equals("Available") && book.getStatus().equals("Available")) ||
                    (availability.equals("Borrowed") && !book.getStatus().equals("Available"));

                if (matchesSearch && matchesAvailability) {
                    dialogTableModel.addRow(new Object[]{
                        book,
                        book.getTitle(),
                        book.getAuthor(),
                        book.getPublicationYear(),
                        book.getGenre(),
                        book.getStatus()
                    });
                }
            }
        };

        searchButton.addActionListener(searchListener);
        searchField.addActionListener(searchListener); 
        availabilityFilter.addActionListener(searchListener);

       
        booksTable.setRowHeight(100);
        booksTable.getTableHeader().setReorderingAllowed(false);
        
       
        booksDialog.add(searchPanel, BorderLayout.NORTH);
        booksDialog.add(new JScrollPane(booksTable), BorderLayout.CENTER);

       
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> booksDialog.dispose());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(closeButton);
        booksDialog.add(buttonPanel, BorderLayout.SOUTH);

 
        booksDialog.setVisible(true);
    }

    private JPanel createStatusCard(String title, String value, Color color, String icon) {
        JPanel card = new JPanel(new BorderLayout(10, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(color, 2));

      
        JPanel iconPanel = new JPanel();
        iconPanel.setBackground(color);
        iconPanel.setPreferredSize(new Dimension(80, 80));
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Arial", Font.BOLD, 32));
        iconLabel.setForeground(Color.WHITE);
        iconPanel.add(iconLabel);

        JPanel contentPanel = new JPanel(new GridLayout(2, 1));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(new Color(73, 80, 87));
        
        String realValue = "0";
        switch (title) {
            case "Borrowed Books":
                realValue = String.valueOf(borrowRecords.stream()
                    .filter(r -> !r.isReturned())
                    .count());
                break;
            case "Returned Books":
                realValue = String.valueOf(borrowRecords.stream()
                    .filter(r -> r.isReturned())
                    .count());
                break;
            case "Recommended Books":
                // Get 3 random available books as recommendations
                realValue = String.valueOf(books.stream()
                    .filter(b -> "Available".equalsIgnoreCase(b.getStatus()))
                    .limit(3)
                    .count());
                break;
            case "Not Returned Books":
                realValue = String.valueOf(borrowRecords.stream()
                    .filter(r -> !r.isReturned() && r.getDueDate().isBefore(LocalDate.now()))
                    .count());
                break;
        }
        
        JLabel valueLabel = new JLabel(realValue);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        
        contentPanel.add(titleLabel);
        contentPanel.add(valueLabel);

        card.add(iconPanel, BorderLayout.WEST);
        card.add(contentPanel, BorderLayout.CENTER);

       
        switch (title) {
            case "ISSUED": issuedValueLabel = valueLabel; break;
            case "RETURNED": returnedValueLabel = valueLabel; break;
            case "NOT RETURNED": notReturnedValueLabel = valueLabel; break;
        }

      
        if (loggedInUser != null) {
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));
            MouseAdapter cardClickListener = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    switch (title) {
                        case "Borrowed Books":
                            if ("admin".equalsIgnoreCase(loggedInUser.getRole())) {
                                showIssuedBooksDialog();
                            } else {
                                showUserIssuedBooks();
                            }
                            break;
                        case "Returned Books":
                            if ("admin".equalsIgnoreCase(loggedInUser.getRole())) {
                                showReturnedBooksDialog();
                            } else {
                                showUserReturnedBooks();
                            }
                            break;
                        case "Recommended Books":
                            showRecommendedBooksDialog();
                            break;
                        case "Not Returned Books":
                            showNotReturnedBooksDialog();
                            break;
                    }
                }
                @Override
                public void mouseEntered(MouseEvent e) {
                    card.setBackground(new Color(245, 245, 245));
                    contentPanel.setBackground(new Color(245, 245, 245));
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    card.setBackground(Color.WHITE);
                    contentPanel.setBackground(Color.WHITE);
                }
            };
            card.addMouseListener(cardClickListener);
            contentPanel.addMouseListener(cardClickListener);
            titleLabel.addMouseListener(cardClickListener);
            valueLabel.addMouseListener(cardClickListener);
        }

        return card;
    }

   
    private void showUserIssuedBooks() {
        List<BorrowRecord> userRecords = borrowRecords.stream()
            .filter(r -> r.getUser().equals(loggedInUser) && !r.isReturned())
            .collect(Collectors.toList());
        
        if (userRecords.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "You currently have no borrowed books.", 
                "My Borrowed Books", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        showUserBorrowRecordsDialog("My Borrowed Books", userRecords);
    }

    private void showUserReturnedBooks() {
        List<BorrowRecord> userRecords = borrowRecords.stream()
            .filter(r -> r.getUser().equals(loggedInUser) && r.isReturned())
            .collect(Collectors.toList());
        
        if (userRecords.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "You have no return history yet.", 
                "My Return History", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        showUserBorrowRecordsDialog("My Return History", userRecords);
    }

    private void showUserOverdueBooks() {
        List<BorrowRecord> userRecords = borrowRecords.stream()
            .filter(r -> r.getUser().equals(loggedInUser) && 
                   !r.isReturned() && 
                   LocalDate.now().isAfter(r.getDueDate()))
            .collect(Collectors.toList());
        
        if (userRecords.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "You have no overdue books.", 
                "My Overdue Books", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        showUserBorrowRecordsDialog("My Overdue Books", userRecords);
    }

    private void showUserBorrowRecordsDialog(String title, List<BorrowRecord> records) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(1000, 600);
        dialog.setLocationRelativeTo(this);

        String[] columns = {"Cover", "Book Title", "Borrow Date", "Due Date", "Return Date", "Status", "Late Fee"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(100);
        table.getTableHeader().setReorderingAllowed(false);

       
        table.getColumnModel().getColumn(0).setCellRenderer(new BookCoverRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
       
        for (BorrowRecord record : records) {
            record.updateStatus(); // Update status and late fees
            model.addRow(new Object[]{
                record.getBook(),
                record.getBook().getTitle(),
                record.getDateBorrowed().format(DATE_FORMATTER),
                record.getDueDate().format(DATE_FORMATTER),
                record.isReturned() ? record.getDateReturned().format(DATE_FORMATTER) : "Not Returned",
                record.getStatus(),
                String.format("$%.2f", record.getLateFee())
            });
        }
        
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
       
        if (records.stream().anyMatch(r -> !r.isReturned())) {
            JButton renewButton = new JButton("Renew Selected");
            renewButton.addActionListener(e -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow != -1) {
                    int modelRow = table.convertRowIndexToModel(selectedRow);
                    BorrowRecord record = records.get(modelRow);
                    if (!record.isReturned()) {
                        renewBook(record);
                       
                        model.setValueAt(record.getDueDate().format(DATE_FORMATTER), modelRow, 3);
                        model.setValueAt(record.getStatus(), modelRow, 4);
                        model.setValueAt(String.format("$%.2f", record.getLateFee()), modelRow, 5);
                    }
                } else {
                    JOptionPane.showMessageDialog(dialog, 
                        "Please select a book to renew.", 
                        "Selection Required", 
                        JOptionPane.WARNING_MESSAGE);
                }
            });
            actionPanel.add(renewButton);
        }

        JButton printButton = new JButton("Print Receipt");
        printButton.addActionListener(e -> printBorrowingReceipt(records));
        actionPanel.add(printButton);

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        actionPanel.add(closeButton);

        dialog.add(new JScrollPane(table), BorderLayout.CENTER);
        dialog.add(actionPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void renewBook(BorrowRecord record) {
        if (record.isReturned()) {
            JOptionPane.showMessageDialog(this, 
                "Cannot renew a returned book.", 
                "Renew Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        
        if (LocalDate.now().isAfter(record.getDueDate())) {
            JOptionPane.showMessageDialog(this, 
                "Cannot renew an overdue book. Please return it first.", 
                "Renew Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        
        long renewCount = borrowRecords.stream()
            .filter(r -> r.getBook().equals(record.getBook()) && 
                        r.getUser().equals(loggedInUser))
            .count();
        if (renewCount > 2) {
            JOptionPane.showMessageDialog(this, 
                "Maximum renewal limit reached for this book.", 
                "Renew Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

       
        LocalDate newDueDate = LocalDate.now().plusWeeks(2);
        record.dueDate = newDueDate;
        record.setStatus("RENEWED");
        saveBorrowRecords();

        JOptionPane.showMessageDialog(this, 
            "Book renewed successfully!\nNew due date: " + newDueDate.format(DATE_FORMATTER), 
            "Renewal Success", 
            JOptionPane.INFORMATION_MESSAGE);
        log("User renewed book: " + record.getBook().getTitle() + " New due date: " + newDueDate);
    }

    private void printBorrowingReceipt(List<BorrowRecord> records) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Receipt");
        chooser.setSelectedFile(new File("library_receipt_" + 
            LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".txt"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (PrintWriter pw = new PrintWriter(file)) {
                pw.println("=================================");
                pw.println("         LIBRARY RECEIPT         ");
                pw.println("=================================");
                pw.println("User: " + loggedInUser.getName());
                pw.println("Date: " + LocalDate.now().format(DATE_FORMATTER));
                pw.println("=================================");
                pw.println();

                double totalLateFees = 0;
                for (BorrowRecord record : records) {
                    pw.println("Book: " + record.getBook().getTitle());
                    pw.println("Status: " + record.getStatus());
                    pw.println("Borrowed: " + record.getDateBorrowed().format(DATE_FORMATTER));
                    pw.println("Due: " + record.getDueDate().format(DATE_FORMATTER));
                    if (record.isReturned()) {
                        pw.println("Returned: " + record.getDateReturned().format(DATE_FORMATTER));
                    }
                    if (record.getLateFee() > 0) {
                        pw.println("Late Fee: $" + String.format("%.2f", record.getLateFee()));
                        totalLateFees += record.getLateFee();
                    }
                    pw.println("-------------------------");
                }

                if (totalLateFees > 0) {
                    pw.println("Total Late Fees: $" + String.format("%.2f", totalLateFees));
                }
                pw.println("\nThank you for using our library!");

                JOptionPane.showMessageDialog(this, 
                    "Receipt saved successfully to " + file.getAbsolutePath(), 
                    "Receipt Saved", 
                    JOptionPane.INFORMATION_MESSAGE);
                log("User printed receipt to " + file.getAbsolutePath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, 
                    "Failed to save receipt: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showIssuedBooksDialog() {
        showBorrowRecordsDialog("Issued Books", record -> !record.isReturned());
    }

    private void showReturnedBooksDialog() {
        showBorrowRecordsDialog("Returned Books", record -> record.isReturned());
    }

    private void showNotReturnedBooksDialog() {
        showBorrowRecordsDialog("Not Returned Books", record -> 
            !record.isReturned() && LocalDate.now().isAfter(record.getDueDate()));
    }

    private void showBorrowRecordsDialog(String title, java.util.function.Predicate<BorrowRecord> filter) {
        if (loggedInUser == null || !"admin".equalsIgnoreCase(loggedInUser.getRole())) {
            JOptionPane.showMessageDialog(this, "Only administrators can view detailed records.", 
                "Access Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, title, true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(1000, 600);
        dialog.setLocationRelativeTo(this);

        String[] columns = {"Book Title", "User", "Borrow Date", "Due Date", "Return Date", "Status", "Late Fee"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(25);
        table.getTableHeader().setReorderingAllowed(false);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(20);
        JComboBox<String> searchTypeCombo = new JComboBox<>(
            new String[]{"Book Title", "User", "Status"});
        JButton searchButton = new JButton("Search");

        searchPanel.add(new JLabel("Search by:"));
        searchPanel.add(searchTypeCombo);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

       
        ActionListener refreshTableListener = e -> {
            model.setRowCount(0);
            String searchText = searchField.getText().toLowerCase().trim();
            String searchType = (String) searchTypeCombo.getSelectedItem();

            borrowRecords.stream()
                .filter(filter)
                .filter(record -> {
                    if (searchText.isEmpty()) return true;
                    switch (searchType) {
                        case "Book Title":
                            return record.getBook().getTitle().toLowerCase().contains(searchText);
                        case "User":
                            return record.getUser().getName().toLowerCase().contains(searchText) ||
                                   record.getUser().getUsername().toLowerCase().contains(searchText);
                        case "Status":
                            return record.getStatus().toLowerCase().contains(searchText);
                        default:
                            return true;
                    }
                })
                .forEach(record -> {
                    model.addRow(new Object[]{
                        record.getBook().getTitle(),
                        record.getUser().getName() + " (" + record.getUser().getUsername() + ")",
                        record.getDateBorrowed().format(DATE_FORMATTER),
                        record.getDueDate().format(DATE_FORMATTER),
                        record.isReturned() ? record.getDateReturned().format(DATE_FORMATTER) : "Not Returned",
                        record.getStatus(),
                        String.format("$%.2f", record.getLateFee())
                    });
                });
        };

      
        searchButton.addActionListener(refreshTableListener);
        searchField.addActionListener(refreshTableListener);

       
        JButton exportButton = new JButton("Export to CSV");
        exportButton.addActionListener(e -> exportRecordsToCSV(title, model));
        searchPanel.add(exportButton);

        
        refreshTableListener.actionPerformed(null);

       
        dialog.add(searchPanel, BorderLayout.NORTH);
        dialog.add(new JScrollPane(table), BorderLayout.CENTER);

      
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(closeButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void exportRecordsToCSV(String title, DefaultTableModel model) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export " + title + " to CSV");
        chooser.setSelectedFile(new File(title.replace(" ", "_") + "_" + 
            LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (PrintWriter pw = new PrintWriter(file)) {
               
                for (int i = 0; i < model.getColumnCount(); i++) {
                    pw.print(i > 0 ? "," : "");
                    pw.print("\"" + model.getColumnName(i) + "\"");
                }
                pw.println();

               
                for (int row = 0; row < model.getRowCount(); row++) {
                    for (int col = 0; col < model.getColumnCount(); col++) {
                        pw.print(col > 0 ? "," : "");
                        String value = model.getValueAt(row, col).toString();
                        pw.print("\"" + value.replace("\"", "\"\"") + "\"");
                    }
                    pw.println();
                }

                JOptionPane.showMessageDialog(this, 
                    "Records exported successfully to " + file.getAbsolutePath(),
                    "Export Successful", JOptionPane.INFORMATION_MESSAGE);
                log("Admin exported " + title + " to " + file.getAbsolutePath());
                setStatus(title + " exported to CSV.");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                    "Failed to export records: " + ex.getMessage(),
                    "Export Failed", JOptionPane.ERROR_MESSAGE);
                setStatus("Failed to export " + title + ".");
            }
        }
    }

    private JPanel createDatePanel(String date, Color color) {
        JPanel card = new JPanel(new BorderLayout(10, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(color, 2));

        
        JPanel iconPanel = new JPanel();
        iconPanel.setBackground(color);
        iconPanel.setPreferredSize(new Dimension(80, 80));
        JLabel iconLabel = new JLabel("📅");
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 32));
        iconLabel.setForeground(Color.WHITE);
        iconPanel.add(iconLabel);

       
        JPanel contentPanel = new JPanel(new GridLayout(2, 1));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("DATE TODAY");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        dateValueLabel = new JLabel(date);
        dateValueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        
        contentPanel.add(titleLabel);
        contentPanel.add(dateValueLabel);

        card.add(iconPanel, BorderLayout.WEST);
        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    private void setStatus(String message) {
        statusBar.setText(message);
    }

    private void clearStatusBar() {
        statusBar.setText(" ");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibrarySystemApp app = new LibrarySystemApp();
            app.setVisible(true);
        });
    }

    private void performLogout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Do you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            log("User logged out: " + (loggedInUser != null ? loggedInUser.getUsername() : "Unknown"));
            
           
            if (profileImageLabel != null) {
                profileImageLabel.setIcon(null);
                profileImageLabel.revalidate();
                profileImageLabel.repaint();
            }
            
            loggedInUser = null;

            
            sidebarPanel.setVisible(false);
            toggleSidebarButton.setVisible(false);
            sidebarPanel.setPreferredSize(new Dimension(0, getHeight()));
            isSidebarVisible = false;

            
            CardLayout cardLayout = (CardLayout) mainContentPanel.getLayout();
            mainContentPanel.removeAll(); // Remove all components safely
            mainContentPanel.add(authPanel, "auth");
            cardLayout.show(mainContentPanel, "auth");
            clearLoginFields();

            revalidate();
            repaint();
            setStatus("Logged out successfully.");
        }
    }

    private void clearLibraryInputs() {
        if (searchField != null) {
            searchField.setText("");
        }
        if (availabilityFilterCombo != null) {
            availabilityFilterCombo.setSelectedIndex(0);
        }
        if (titleField != null) {
            titleField.setText("");
        }
        if (authorField != null) {
            authorField.setText("");
        }
        if (yearField != null) {
            yearField.setText("");
        }
        if (genreField != null) {
            genreField.setText("");
        }
        refreshTable();
    }

    private void openAdminPanel() {
        if (adminDialog == null) {
            adminDialog = new JDialog(this, "Admin Panel - Management", true);
            adminDialog.setSize(900, 600);
            adminDialog.setLocationRelativeTo(this);
            adminDialog.setLayout(new BorderLayout());

            JTabbedPane tabbedPane = new JTabbedPane();

           
            JPanel bookManagementPanel = new JPanel(new BorderLayout());
            String[] adminColumns = { "Cover", "ID", "Title", "Author", "Year", "Genre", "Status" };
            adminBookTableModel = new DefaultTableModel(adminColumns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }

                @Override
                public Class<?> getColumnClass(int columnIndex) {
                    if (columnIndex == 0) return Book.class;
                    if (columnIndex == 1) return Integer.class;
                    return String.class;
                }
            };
            adminBookTable = new JTable(adminBookTableModel);
           
            adminBookTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
            adminBookTable.setAutoCreateRowSorter(true);
            adminBookTable.setRowHeight(100); // Increase row height for cover images
            adminBookTable.getColumnModel().getColumn(0).setCellRenderer(new BookCoverRenderer());
            adminBookTable.getColumnModel().getColumn(0).setPreferredWidth(80);
            JScrollPane adminScrollPane = new JScrollPane(adminBookTable);
            bookManagementPanel.add(adminScrollPane, BorderLayout.CENTER);

            JPanel bookButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            adminEditBookButton = new JButton("Edit Selected Book");
            adminDeleteBookButton = new JButton("Delete Selected Books");
            adminExportBooksButton = new JButton("Export Books to CSV");
            
            JButton batchImportButton = new JButton("Import Books from CSV");
            JButton batchStatusButton = new JButton("Update Status");

           
            adminDeleteBookButton.setEnabled("admin".equalsIgnoreCase(loggedInUser.getRole()));
           
            addToolTip(adminEditBookButton, "Edit details of the selected book");
            addToolTip(adminDeleteBookButton, "Delete selected book(s)");
            addToolTip(adminExportBooksButton, "Export all books to CSV file");
            addToolTip(batchImportButton, "Import books from a CSV file");
            addToolTip(batchStatusButton, "Update status of selected books");

            bookButtonPanel.add(batchImportButton);
            bookButtonPanel.add(batchStatusButton);
            bookButtonPanel.add(adminEditBookButton);
            bookButtonPanel.add(adminDeleteBookButton);
            bookButtonPanel.add(adminExportBooksButton);
            bookManagementPanel.add(bookButtonPanel, BorderLayout.SOUTH);

            
            adminEditBookButton.addActionListener(e -> editSelectedBook());
            adminDeleteBookButton.addActionListener(e -> {
                if (!"admin".equalsIgnoreCase(loggedInUser.getRole())) {
                    JOptionPane.showMessageDialog(adminDialog, 
                        "Only administrators can delete books.", 
                        "Permission Denied", 
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }
                deleteSelectedBooks();
            });
            adminExportBooksButton.addActionListener(e -> exportBooksToCSV());
            batchImportButton.addActionListener(e -> importBooksFromCSV());
            batchStatusButton.addActionListener(e -> updateSelectedBooksStatus());

            tabbedPane.addTab("Book Management", bookManagementPanel);

            JPanel userManagementPanel = new JPanel(new BorderLayout());
            String[] userColumns = { "Name", "Username", "Course", "Year", "Semester", "Age", "Gender", "Role" };
            userManagementTableModel = new DefaultTableModel(userColumns, 0) {
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            userManagementTable = new JTable(userManagementTableModel);
            userManagementTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            JScrollPane userScrollPane = new JScrollPane(userManagementTable);
            userManagementPanel.add(userScrollPane, BorderLayout.CENTER);

            JPanel userButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            promoteUserButton = new JButton("Promote to Admin");
            demoteUserButton = new JButton("Demote to User");
            adminExportUsersButton = new JButton("Export Users to CSV");

            userButtonPanel.add(promoteUserButton);
            userButtonPanel.add(demoteUserButton);
            userButtonPanel.add(adminExportUsersButton);
            userManagementPanel.add(userButtonPanel, BorderLayout.SOUTH);

            promoteUserButton.addActionListener(e -> promoteSelectedUser());
            demoteUserButton.addActionListener(e -> demoteSelectedUser());
            adminExportUsersButton.addActionListener(e -> exportUsersToCSV());

            tabbedPane.addTab("User Management", userManagementPanel);

            
            JPanel statsPanel = new JPanel(new GridLayout(4, 1, 10, 10));
            totalUsersLabel = new JLabel();
            totalBooksLabel = new JLabel();
            borrowedBooksLabel = new JLabel();
            overdueBooksLabel = new JLabel();
            statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            statsPanel.add(totalUsersLabel);
            statsPanel.add(totalBooksLabel);
            statsPanel.add(borrowedBooksLabel);
            statsPanel.add(overdueBooksLabel);

            tabbedPane.addTab("Statistics Dashboard", statsPanel);

            
            JPanel logPanel = new JPanel(new BorderLayout());
            logTextArea = new JTextArea();
            logTextArea.setEditable(false);
            JScrollPane logScrollPane = new JScrollPane(logTextArea);
            logPanel.add(logScrollPane, BorderLayout.CENTER);

            JPanel logButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            refreshLogButton = new JButton("Refresh Log");
            clearLogButton = new JButton("Clear Log");

            logButtonPanel.add(refreshLogButton);
            logButtonPanel.add(clearLogButton);
            logPanel.add(logButtonPanel, BorderLayout.SOUTH);

            refreshLogButton.addActionListener(e -> loadLogFileContent());
            clearLogButton.addActionListener(e -> clearLogFile());

            tabbedPane.addTab("Audit Log Viewer", logPanel);

            adminDialog.add(tabbedPane, BorderLayout.CENTER);
        }

        refreshAdminBookTable();
        refreshUserManagementTable();
        loadLogFileContent();
        refreshStatisticsDashboard();
        adminDialog.setVisible(true);
    }

    private void refreshStatisticsDashboard() {
        totalUsersLabel.setText("Total Registered Users: " + users.size());
        totalBooksLabel.setText("Total Books in Library: " + books.size());
        long borrowedCount = borrowRecords.stream().filter(r -> !r.isReturned()).count();
        borrowedBooksLabel.setText("Currently Borrowed Books: " + borrowedCount);
        LocalDate today = LocalDate.now();
        long overdueCount = borrowRecords.stream().filter(r -> !r.isReturned() && r.getDueDate().isBefore(today)).count();
        overdueBooksLabel.setText("Overdue Books: " + overdueCount);
    }

    private void refreshAdminBookTable() {
        adminBookTableModel.setRowCount(0);
        for (Book b : books) {
            adminBookTableModel.addRow(new Object[] { 
                b,  
                b.getId(),
                b.getTitle(), 
                b.getAuthor(), 
                b.getPublicationYear(),
                b.getGenre(), 
                b.getStatus() 
            });
        }
    }

    private void refreshUserManagementTable() {
        userManagementTableModel.setRowCount(0);
        for (User u : users) {
            userManagementTableModel.addRow(new Object[] { u.getName(), u.getUsername(), u.getCourse(), u.getYear(), u.getSemester(), u.getAge(), u.getGender(), u.getRole() });
        }
    }

    private void promoteSelectedUser() {
        int selectedRow = userManagementTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(adminDialog, "Please select a user to promote.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = userManagementTable.convertRowIndexToModel(selectedRow);
        User user = users.get(modelRow);
        if ("admin".equalsIgnoreCase(user.getRole())) {
            JOptionPane.showMessageDialog(adminDialog, "User is already an admin.", "Promotion", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        user.role = "admin";
        saveUsers();
        log("User promoted to admin: " + user.getUsername());
        refreshUserManagementTable();
        refreshStatisticsDashboard();
        JOptionPane.showMessageDialog(adminDialog, user.getUsername() + " has been promoted to admin.", "Promotion Successful", JOptionPane.INFORMATION_MESSAGE);
    }

    private void demoteSelectedUser() {
        int selectedRow = userManagementTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(adminDialog, "Please select a user to demote.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = userManagementTable.convertRowIndexToModel(selectedRow);
        User user = users.get(modelRow);
        if (!"admin".equalsIgnoreCase(user.getRole())) {
            JOptionPane.showMessageDialog(adminDialog, "User is not an admin.", "Demotion", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (user.equals(loggedInUser)) {
            JOptionPane.showMessageDialog(adminDialog, "You cannot demote yourself.", "Demotion", JOptionPane.WARNING_MESSAGE);
            return;
        }
        user.role = "user";
        saveUsers();
        log("User demoted to user: " + user.getUsername());
        refreshUserManagementTable();
        refreshStatisticsDashboard();
        JOptionPane.showMessageDialog(adminDialog, user.getUsername() + " has been demoted to user.", "Demotion Successful", JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadLogFileContent() {
        try {
            if (!Files.exists(Paths.get(LOG_FILE))) {
                logTextArea.setText("");
                return;
            }
            List<String> lines = Files.readAllLines(Paths.get(LOG_FILE));
            Collections.reverse(lines);
            StringBuilder sb = new StringBuilder();
            int displayed = 0;
            for (String line : lines) {
                sb.append(line).append("\n");
                if (++displayed >= 1000) break;
            }
            logTextArea.setText(sb.toString());
            logTextArea.setCaretPosition(0);
        } catch (IOException e) {
            logTextArea.setText("Error loading log file: " + e.getMessage());
        }
    }

    private void clearLogFile() {
        int confirm = JOptionPane.showConfirmDialog(adminDialog, "Are you sure you want to clear the log file?", "Confirm Clear Log", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Files.deleteIfExists(Paths.get(LOG_FILE));
                loadLogFileContent();
                log("Log file cleared by admin: " + loggedInUser.getUsername());
                JOptionPane.showMessageDialog(adminDialog, "Log file cleared.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(adminDialog, "Failed to clear log file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editSelectedBook() {
        int selectedRow = adminBookTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(adminDialog, "Please select a book to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = adminBookTable.convertRowIndexToModel(selectedRow);
        Book book = books.get(modelRow);
        BookEditDialog editDialog = new BookEditDialog(this, book);
        editDialog.setVisible(true);
        if (editDialog.isSaved()) {
            saveBooks();
            refreshAdminBookTable();
            refreshTable();
            log("Admin edited book id=" + book.getId());
            setStatus("Book updated successfully.");
        }
    }

    private void deleteSelectedBooks() {
       
        if (!"admin".equalsIgnoreCase(loggedInUser.getRole())) {
            JOptionPane.showMessageDialog(adminDialog, 
                "Only administrators can delete books.", 
                "Permission Denied", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int[] selectedRows = adminBookTable.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(adminDialog, "Please select at least one book to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(adminDialog, 
            String.format("Are you sure you want to delete %d selected book(s)?", selectedRows.length), 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

       
        List<Book> booksToDelete = new ArrayList<>();
        List<Book> borrowedBooks = new ArrayList<>();
        
        for (int row : selectedRows) {
            int modelRow = adminBookTable.convertRowIndexToModel(row);
            int bookId = (Integer) adminBookTableModel.getValueAt(modelRow, 1); // Get ID from second column
            Book book = books.stream()
                    .filter(b -> b.getId() == bookId)
                    .findFirst()
                    .orElse(null);

            if (book == null) continue;
            
            boolean isBorrowed = borrowRecords.stream()
                    .anyMatch(r -> r.getBook().equals(book) && !r.isReturned());
            
            if (isBorrowed) {
                borrowedBooks.add(book);
            } else {
                booksToDelete.add(book);
            }
        }
        
        if (!borrowedBooks.isEmpty()) {
            StringBuilder message = new StringBuilder();
            message.append("The following books cannot be deleted because they are currently borrowed:\n\n");
            for (Book book : borrowedBooks) {
                message.append("- ").append(book.getTitle()).append("\n");
            }
            message.append("\nWould you like to proceed with deleting the other selected books?");
            
            if (booksToDelete.isEmpty()) {
                JOptionPane.showMessageDialog(adminDialog, 
                    "Cannot delete selected books: All are currently borrowed.", 
                    "Delete Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int proceedConfirm = JOptionPane.showConfirmDialog(adminDialog, 
                message.toString(), 
                "Partial Delete Confirmation", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
                
            if (proceedConfirm != JOptionPane.YES_OPTION) {
                return;
            }
        }
        
       
        for (Book book : booksToDelete) {
            
            borrowRecords.removeIf(record -> record.getBook().equals(book) && record.isReturned());
            
           
            if (book.getCoverImagePath() != null) {
                try {
                    Files.deleteIfExists(Paths.get(book.getCoverImagePath()));
                } catch (IOException e) {
                    
                    log("Error deleting cover image for book: " + book.getTitle());
                }
            }
            
            books.remove(book);
            log("Admin deleted book: " + book.getTitle() + " (ID=" + book.getId() + ")");
        }
        
        if (!booksToDelete.isEmpty()) {
            saveBooks();
            saveBorrowRecords(); 
            refreshAdminBookTable();
            refreshTable();
            updateDashboardStats();
            
            String message = String.format("Successfully deleted %d book(s).", booksToDelete.size());
            if (!borrowedBooks.isEmpty()) {
                message += String.format("\n%d book(s) were skipped (currently borrowed).", borrowedBooks.size());
            }
            
            JOptionPane.showMessageDialog(adminDialog, message, 
                "Delete Complete", 
                borrowedBooks.isEmpty() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
            
            setStatus(String.format("Deleted %d books", booksToDelete.size()));
        }
    }

    private void exportBooksToCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Books to CSV");
        int choice = chooser.showSaveDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        try (PrintWriter pw = new PrintWriter(file)) {
            pw.println("ID,Title,Author,Year,Genre,Status");
            for (Book b : books) {
                pw.printf("\"%d\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"\n",
                        b.getId(),
                        escapeCSV(b.getTitle()),
                        escapeCSV(b.getAuthor()),
                        escapeCSV(b.getPublicationYear()),
                        escapeCSV(b.getGenre()),
                        b.getStatus());
            }
            JOptionPane.showMessageDialog(this, "Books exported successfully to " + file.getAbsolutePath(), "Export Successful", JOptionPane.INFORMATION_MESSAGE);
            log("Admin exported books to " + file.getAbsolutePath());
            setStatus("Books exported to CSV.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to export books: " + e.getMessage(), "Export Failed", JOptionPane.ERROR_MESSAGE);
            setStatus("Failed to export books.");
        }
    }

    private void exportUsersToCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Users to CSV");
        int choice = chooser.showSaveDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        try (PrintWriter pw = new PrintWriter(file)) {
            pw.println("Name,Username,Course,Age,Gender,Role");
            for (User u : users) {
                pw.printf("\"%s\",\"%s\",\"%s\",%d,\"%s\",\"%s\"\n",
                        escapeCSV(u.getName()),
                        escapeCSV(u.getUsername()),
                        escapeCSV(u.getCourse()),
                        u.getAge(),
                        escapeCSV(u.getGender()),
                        escapeCSV(u.getRole()));
            }
            JOptionPane.showMessageDialog(this, "Users exported successfully to " + file.getAbsolutePath(), "Export Successful", JOptionPane.INFORMATION_MESSAGE);
            log("Admin exported users to " + file.getAbsolutePath());
            setStatus("Users exported to CSV.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to export users: " + e.getMessage(), "Export Failed", JOptionPane.ERROR_MESSAGE);
            setStatus("Failed to export users.");
        }
    }

    private String escapeCSV(String text) {
        if (text.contains("\"")) {
            text = text.replace("\"", "\"\"");
        }
        return text;
    }

    private void showUserInfoDialog() {
        if (userProfileDialog == null) {
            userProfileDialog = new JDialog(this, "User Profile", true);
            userProfileDialog.setSize(400, 600);
            userProfileDialog.setLocationRelativeTo(this);

            JPanel mainPanel = new JPanel();
            mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

          
            JPanel picturePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            JLabel profilePicLabel = new JLabel();
            profilePicLabel.setPreferredSize(new Dimension(120, 120));
            picturePanel.add(profilePicLabel);
            mainPanel.add(picturePanel);
            mainPanel.add(Box.createVerticalStrut(20));

            
            JPanel formPanel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.weightx = 1.0;

            gbc.gridy = 0;
            formPanel.add(new JLabel("Name"), gbc);
            profileNameField = new JTextField(loggedInUser.getName());
            gbc.gridy = 1;
            formPanel.add(profileNameField, gbc);

            
            gbc.gridy = 2;
            formPanel.add(new JLabel("Course"), gbc);
            String[] courses = {"BSIT", "BSBA", "BSCPE", "BSTM", "BSPSCHY"};
            profileCourseCombo = new JComboBox<>(courses);
            profileCourseCombo.setSelectedItem(loggedInUser.getCourse());
            gbc.gridy = 3;
            formPanel.add(profileCourseCombo, gbc);

            gbc.gridy = 4;
            formPanel.add(new JLabel("Year Level"), gbc);
            String[] years = {"1st Year", "2nd Year", "3rd Year", "4th Year"};
            profileYearCombo = new JComboBox<>(years);
            profileYearCombo.setBackground(Color.WHITE);
            // Convert year number to ordinal string
            String yearString = loggedInUser.getYear() + 
                (loggedInUser.getYear() == 1 ? "st" : 
                 loggedInUser.getYear() == 2 ? "nd" : 
                 loggedInUser.getYear() == 3 ? "rd" : "th") + " Year";
            profileYearCombo.setSelectedItem(yearString);
            profileYearCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                    Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (isSelected) {
                        setBackground(new Color(200, 200, 200));
                    } else {
                        setBackground(Color.WHITE);
                    }
                    return c;
                }
            });
            gbc.gridy = 5;
            formPanel.add(profileYearCombo, gbc);

            gbc.gridy = 6;
            formPanel.add(new JLabel("Semester"), gbc);
            String[] semesters = {"1st Semester", "2nd Semester"};
            profileSemesterCombo = new JComboBox<>(semesters);
            profileSemesterCombo.setBackground(Color.WHITE);
            profileSemesterCombo.setSelectedItem(loggedInUser.getSemester());
            profileSemesterCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                    Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (isSelected) {
                        setBackground(new Color(200, 200, 200));
                    } else {
                        setBackground(Color.WHITE);
                    }
                    return c;
                }
            });
            gbc.gridy = 7;
            formPanel.add(profileSemesterCombo, gbc);

            
            gbc.gridy = 4;
            formPanel.add(new JLabel("Age"), gbc);
            profileAgeField = new JTextField(String.valueOf(loggedInUser.getAge()));
            gbc.gridy = 5;
            formPanel.add(profileAgeField, gbc);

           
            gbc.gridy = 6;
            formPanel.add(new JLabel("Gender"), gbc);
            String[] genders = {"Male", "Female", "Other"};
            profileGenderCombo = new JComboBox<>(genders);
            profileGenderCombo.setSelectedItem(loggedInUser.getGender());
            gbc.gridy = 7;
            formPanel.add(profileGenderCombo, gbc);

            
            gbc.gridy = 8;
            formPanel.add(new JLabel("Change Password (Optional)"), gbc);

            gbc.gridy = 9;
            formPanel.add(new JLabel("Current Password"), gbc);
            profileOldPasswordField = new JPasswordField();
            gbc.gridy = 10;
            formPanel.add(profileOldPasswordField, gbc);

            gbc.gridy = 11;
            formPanel.add(new JLabel("New Password"), gbc);
            profileNewPasswordField = new JPasswordField();
            gbc.gridy = 12;
            formPanel.add(profileNewPasswordField, gbc);

            gbc.gridy = 13;
            formPanel.add(new JLabel("Confirm New Password"), gbc);
            profileConfirmPasswordField = new JPasswordField();
            gbc.gridy = 14;
            formPanel.add(profileConfirmPasswordField, gbc);

            mainPanel.add(formPanel);
            mainPanel.add(Box.createVerticalStrut(20));

           
            JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            profileSaveButton = new JButton("Save Changes");
            profileCancelButton = new JButton("Cancel");

            profileSaveButton.addActionListener(e -> saveUserProfile());
            profileCancelButton.addActionListener(e -> userProfileDialog.dispose());

            buttonsPanel.add(profileSaveButton);
            buttonsPanel.add(profileCancelButton);

            mainPanel.add(buttonsPanel);
            userProfileDialog.add(new JScrollPane(mainPanel));
        } else {
            
        profileNameField.setText(loggedInUser.getName());
            profileCourseCombo.setSelectedItem(loggedInUser.getCourse());
            profileAgeField.setText(String.valueOf(loggedInUser.getAge()));
        profileGenderCombo.setSelectedItem(loggedInUser.getGender());
        profileOldPasswordField.setText("");
        profileNewPasswordField.setText("");
        profileConfirmPasswordField.setText("");
        }

        
        try {
            String picturePath = loggedInUser.getProfilePicturePath();
            JLabel profilePicLabel = (JLabel) ((JPanel) ((JPanel) ((JScrollPane) userProfileDialog.getContentPane()
                    .getComponent(0)).getViewport().getView()).getComponent(0)).getComponent(0);
            
            if (picturePath != null && !picturePath.isEmpty()) {
               
                File imageFile = new File(PROFILE_PICS_DIR, new File(picturePath).getName());
                if (!imageFile.exists()) {
                   
                    imageFile = new File(picturePath);
                }
                
                if (imageFile.exists()) {
                    BufferedImage originalImage = ImageIO.read(imageFile);
                    if (originalImage != null) {
                       
                        BufferedImage circularImage = new BufferedImage(120, 120, BufferedImage.TYPE_INT_ARGB);
                        Graphics2D g2 = circularImage.createGraphics();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        
                       
                        Ellipse2D.Double circle = new Ellipse2D.Double(0, 0, 120, 120);
                        g2.setClip(circle);
                        
                      
                        Image scaledImage = originalImage.getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                        g2.drawImage(scaledImage, 0, 0, null);
                        g2.dispose();
                        
                        profilePicLabel.setIcon(new ImageIcon(circularImage));
                    } else {
                        setDefaultProfileImage(profilePicLabel);
                    }
                } else {
                    setDefaultProfileImage(profilePicLabel);
                }
            } else {
                setDefaultProfileImage(profilePicLabel);
            }
        } catch (Exception e) {
            e.printStackTrace();
         
            JLabel profilePicLabel = (JLabel) ((JPanel) ((JPanel) ((JScrollPane) userProfileDialog.getContentPane()
                    .getComponent(0)).getViewport().getView()).getComponent(0)).getComponent(0);
            setDefaultProfileImage(profilePicLabel);
        }

        userProfileDialog.setVisible(true);
    }

    private void setDefaultProfileImage(JLabel label) {
        try {
          
            BufferedImage defaultImage = new BufferedImage(120, 120, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = defaultImage.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
           
            g2d.setColor(new Color(200, 200, 200));
            g2d.fillOval(0, 0, 120, 120);
            
            
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 40));
            String initials = String.valueOf(loggedInUser.getName().charAt(0)).toUpperCase();
            FontMetrics fm = g2d.getFontMetrics();
            int x = (120 - fm.stringWidth(initials)) / 2;
            int y = ((120 - fm.getHeight()) / 2) + fm.getAscent();
            g2d.drawString(initials, x, y);
            
            g2d.dispose();
            label.setIcon(new ImageIcon(defaultImage));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private BufferedImage createCircularImage(BufferedImage originalImage) {
        int diameter = 120;
        BufferedImage circularImage = new BufferedImage(diameter, diameter, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = circularImage.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2d.setClip(new java.awt.geom.Ellipse2D.Float(0, 0, diameter, diameter));
       
        Image scaledImage = originalImage.getScaledInstance(diameter, diameter, Image.SCALE_SMOOTH);
        g2d.drawImage(scaledImage, 0, 0, null);
        
        g2d.dispose();
        return circularImage;
    }

    private void saveUserProfile() {
        String newName = profileNameField.getText().trim();
        String newCourse = (String) profileCourseCombo.getSelectedItem();
        String yearStr = ((String) profileYearCombo.getSelectedItem()).replaceAll("[^0-9]", "");
        String newSemester = (String) profileSemesterCombo.getSelectedItem();
        String newAgeStr = profileAgeField.getText().trim();
        String newGender = (String) profileGenderCombo.getSelectedItem();

        if (newName.isEmpty() || newCourse == null || yearStr.isEmpty() || 
            newSemester == null || newAgeStr.isEmpty() || newGender == null) {
            JOptionPane.showMessageDialog(userProfileDialog, "Please fill all fields.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int newAge;
        try {
            newAge = Integer.parseInt(newAgeStr);
            if (newAge <= 0)
                throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(userProfileDialog, "Invalid age.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String oldPass = new String(profileOldPasswordField.getPassword());
        String newPass = new String(profileNewPasswordField.getPassword());
        String confirmPass = new String(profileConfirmPasswordField.getPassword());

        if (!oldPass.isEmpty() || !newPass.isEmpty() || !confirmPass.isEmpty()) {
            if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                JOptionPane.showMessageDialog(userProfileDialog, "To change password, fill all password fields.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            String hashedOldPass = hashPassword(oldPass);
            if (!hashedOldPass.equals(loggedInUser.getPassword())) {
                JOptionPane.showMessageDialog(userProfileDialog, "Old password is incorrect.", "Password Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!newPass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(userProfileDialog, "New password and confirmation do not match.", "Password Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!isPasswordStrong(newPass)) {
                JOptionPane.showMessageDialog(userProfileDialog,
                        "Password must be at least 8 characters, include uppercase, numbers, and special characters.", "Password Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            loggedInUser.password = hashPassword(newPass);
            setStatus("Password changed successfully.");
        }

        int yearLevel = Integer.parseInt(yearStr);
        loggedInUser.name = newName;
        loggedInUser.course = newCourse;
        loggedInUser.year = yearLevel;
        loggedInUser.semester = newSemester;
        loggedInUser.age = newAge;
        loggedInUser.gender = newGender;

        saveUsers();
        userProfileDialog.dispose();

        setStatus("Profile updated successfully.");
        log("User profile updated: " + loggedInUser.getUsername());
    }

    private void showUserBorrowedBooksDialog() {
        List<BorrowRecord> myRecords = borrowRecords.stream()
                .filter(r -> r.getUser().equals(loggedInUser) && !r.isReturned())
                .collect(Collectors.toList());
        if (myRecords.isEmpty()) {
            JOptionPane.showMessageDialog(this, "You have not borrowed any books currently.", "No Borrowed Books",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("<html><h3>Your Borrowed Books</h3><ul>");
        LocalDate today = LocalDate.now();
        boolean hasOverdue = false;
        for (BorrowRecord r : myRecords) {
            sb.append("<li><b>").append(r.getBook().getTitle()).append("</b> by ").append(r.getBook().getAuthor())
                    .append(" - Due: ").append(r.getDueDate().format(DATE_FORMATTER));
            if (r.getDueDate().isBefore(today)) {
                sb.append(" <span style='color:red;'>(OVERDUE)</span>");
                hasOverdue = true;
            }
            sb.append("</li>");
        }
        sb.append("</ul></html>");
        JOptionPane.showMessageDialog(this, sb.toString(), "My Borrowed Books", JOptionPane.INFORMATION_MESSAGE);
        if (hasOverdue) {
            JOptionPane.showMessageDialog(this, "You have overdue books! Please return them promptly.", "Overdue Books Alert",
                    JOptionPane.WARNING_MESSAGE);
            setStatus("You have overdue books! Please return them promptly.");
        } else {
            setStatus("Displayed your borrowed books.");
        }
    }

   
    private boolean isPasswordStrong(String password) {
        return password.length() >= 8 &&
                password.matches(".*[A-Z].*") &&
                password.matches(".*[0-9].*") &&
                password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");
    }

    private void registerUser() {
        String name = regNameField.getText().trim();
        String username = regUsernameField.getText().trim();
        String password = new String(regPasswordField.getPassword());
        String confirmPassword = new String(regConfirmPasswordField.getPassword());
        String course = (String) regCourseCombo.getSelectedItem();
        String yearStr = ((String) regYearCombo.getSelectedItem()).replaceAll("[^0-9]", "");
        String semester = (String) regSemesterCombo.getSelectedItem();
        String gender = (String) regGenderCombo.getSelectedItem();
        String ageStr = regAgeField.getText().trim();

        
        if (name.isEmpty() || username.isEmpty() || password.isEmpty() || 
            confirmPassword.isEmpty() || course == null || yearStr.isEmpty() || 
            semester == null || gender == null || ageStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Input Error", JOptionPane.ERROR_MESSAGE);
            setStatus("Registration failed: Empty fields.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Input Error", JOptionPane.ERROR_MESSAGE);
            setStatus("Password mismatch.");
            return;
        }

        if (!USERNAME_PATTERN.matcher(username).matches()) {
            JOptionPane.showMessageDialog(this,
                    "Username must be 3-20 characters, alphanumeric or underscore only.", "Input Error", JOptionPane.ERROR_MESSAGE);
            setStatus("Invalid username format.");
            return;
        }

        if (!isPasswordStrong(password)) {
            JOptionPane.showMessageDialog(this,
                    "Password must be at least 8 characters long and include uppercase letters, numbers, and special characters.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            setStatus("Weak password.");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
            if (age < 1 || age > 99) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid age between 1 and 99.", "Input Error", JOptionPane.ERROR_MESSAGE);
            setStatus("Invalid age input.");
            return;
        }

        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                JOptionPane.showMessageDialog(this, "Username already exists. Choose another username.", "Registration Error",
                        JOptionPane.ERROR_MESSAGE);
                setStatus("Username already taken.");
                return;
            }
        }

        String hashedPass = hashPassword(password);
        if (hashedPass == null) {
            JOptionPane.showMessageDialog(this, "Error processing password. Try again.", "Registration Error", JOptionPane.ERROR_MESSAGE);
            setStatus("Password hashing failure.");
            return;
        }

        String role = users.isEmpty() ? "admin" : "user";

        int yearLevel = Integer.parseInt(yearStr);
        User newUser = new User(name, username, hashedPass, course, yearLevel, semester, age, gender, role);
        users.add(newUser);
        saveUsers();

        log("New user registered: " + username + " Role: " + role);
        setStatus("User registered successfully: " + username);

        
        updateDashboardStats();

        JOptionPane.showMessageDialog(this, "Registration successful! Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);

        clearRegistrationFields();
        authCardLayout.show(authPanel, "login");

      
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM yyyy"));
        int year = LocalDate.now().getYear();
        
        monthlyRegistrations.merge(month, 1, Integer::sum);
        yearlyRegistrations.merge(year, 1, Integer::sum);
    }

    private void clearRegistrationFields() {
        regNameField.setText("");
        regUsernameField.setText("");
        regPasswordField.setText("");
        regConfirmPasswordField.setText("");
        regAgeField.setText("");
        regCourseCombo.setSelectedIndex(0);
        regGenderCombo.setSelectedIndex(0);
        regShowPasswordCheck.setSelected(false);
        regPasswordField.setEchoChar('*');
        regConfirmPasswordField.setEchoChar('*');
    }

    private void loginUser() {
        String username = loginUsernameField.getText().trim();
        String password = new String(loginPasswordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.", "Input Error", JOptionPane.ERROR_MESSAGE);
            setStatus("Empty login credentials.");
            return;
        }

        String hashedPass = hashPassword(password);
        if (hashedPass == null) {
            JOptionPane.showMessageDialog(this, "Error processing password. Try again.", "Login Error", JOptionPane.ERROR_MESSAGE);
            setStatus("Password hashing failed on login.");
            return;
        }

        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username) && u.getPassword().equals(hashedPass)) {
                loggedInUser = u;
                log("User logged in: " + username);
                setStatus("Login successful: " + username);
                JOptionPane.showMessageDialog(this, "Login successful! Welcome, " + u.getName() + " (" + u.getRole() + ")", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                switchToLibraryUI();
                clearLoginFields();
                checkOverdueBooksAlert();
                return;
            }
        }

        JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        setStatus("Login failed for user: " + username);
    }

    private void clearLoginFields() {
        loginUsernameField.setText("");
        loginPasswordField.setText("");
        loginShowPasswordCheck.setSelected(false);
        loginPasswordField.setEchoChar('*');
    }

    private void switchToLibraryUI() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                libraryPanel = buildLibraryPanel();
                return null;
            }

            @Override
            protected void done() {
               
                toggleSidebarButton.setVisible(true);
                sidebarPanel.setVisible(true);
                sidebarPanel.setPreferredSize(new Dimension(0, getHeight()));
                isSidebarVisible = false;
                toggleSidebarButton.setText("☰");
                
                
                CardLayout cardLayout = (CardLayout) mainContentPanel.getLayout();
                mainContentPanel.removeAll(); 
                mainContentPanel.add(libraryPanel, "library");
                cardLayout.show(mainContentPanel, "library");

                boolean isAdmin = "admin".equalsIgnoreCase(loggedInUser.getRole());
                if (adminPanelButton != null) {
                    adminPanelButton.setVisible(isAdmin);
                }
                if (addBookButton != null) {
                    addBookButton.setEnabled(isAdmin);
                }
                if (userInfoButton != null) {
                    userInfoButton.setVisible(true);
                    userInfoButton.setEnabled(true);
                }

               
                setupSidebarMenu();
                loadUserProfilePicture();

                revalidate();
                repaint();
                updateDashboardStats();
            }
        };
        worker.execute();
    }

    private void checkOverdueBooksAlert() {
        LocalDate today = LocalDate.now();
        boolean hasOverdue = borrowRecords.stream()
                .anyMatch(r -> r.getUser().equals(loggedInUser) && !r.isReturned() && r.getDueDate().isBefore(today));
        
       
        List<BorrowRecord> nearingDueDate = borrowRecords.stream()
                .filter(r -> r.getUser().equals(loggedInUser) && 
                           !r.isReturned() && 
                           !r.getDueDate().isBefore(today) &&
                           r.getDueDate().minusDays(3).isBefore(today))
                .collect(Collectors.toList());

        if (hasOverdue) {
            JOptionPane.showMessageDialog(this, "You have overdue books! Please return them promptly.", 
                "Overdue Books Alert", JOptionPane.WARNING_MESSAGE);
            setStatus("Overdue books detected.");
        }

        if (!nearingDueDate.isEmpty()) {
            StringBuilder message = new StringBuilder();
            message.append("The following books are due soon:\n\n");
            for (BorrowRecord record : nearingDueDate) {
                message.append("• ").append(record.getBook().getTitle())
                       .append(" - Due on: ").append(record.getDueDate().format(DATE_FORMATTER))
                       .append("\n");
            }
            message.append("\nPlease return them before the due date to avoid late fees.");
            
            JOptionPane.showMessageDialog(this, message.toString(), 
                "Books Due Soon", JOptionPane.INFORMATION_MESSAGE);
            setStatus("Books nearing due date detected.");
        }
    }

    
    private void startDueDateChecker() {
        javax.swing.Timer dueDateTimer = new javax.swing.Timer(1800000, e -> { 
            if (loggedInUser != null) {
                checkOverdueBooksAlert();
            }
        });
        dueDateTimer.start();
    }

    private void addBook() {
        if (!"admin".equalsIgnoreCase(loggedInUser.getRole())) {
            JOptionPane.showMessageDialog(this, "Only administrators can add books.", "Access Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog addBookDialog = new JDialog(this, "Add New Book", true);
        addBookDialog.setLayout(new BorderLayout(10, 10));
        addBookDialog.setSize(500, 600);
        addBookDialog.setLocationRelativeTo(this);

       
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

       
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

       
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1;
        JLabel titleLabel = new JLabel("Title:");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(titleLabel, gbc);

        gbc.gridx = 1; gbc.gridwidth = 1;
        JTextField titleField = new JTextField(25);
        titleField.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(titleField, gbc);

       
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        JLabel authorLabel = new JLabel("Author:");
        authorLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(authorLabel, gbc);

        gbc.gridx = 1;
        JTextField authorField = new JTextField(25);
        authorField.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(authorField, gbc);

       
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel yearLabel = new JLabel("Year:");
        yearLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(yearLabel, gbc);

        gbc.gridx = 1;
        JTextField yearField = createYearField();
        yearField.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(yearField, gbc);

       
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel genreLabel = new JLabel("Genre:");
        genreLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(genreLabel, gbc);

        gbc.gridx = 1;
        String[] genres = {
            "Fiction", "Non-Fiction", "Mystery", "Science Fiction", "Fantasy", 
            "Romance", "Thriller", "Horror", "Biography", "History", 
            "Science", "Technology", "Art", "Poetry", "Drama",
            "Educational", "Children's", "Young Adult", "Classic Fiction",
            "Self-Help", "Business", "Philosophy", "Religion"
        };
        JComboBox<String> genreCombo = new JComboBox<>(genres);
        genreCombo.setEditable(true);
        genreCombo.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(genreCombo, gbc);

       
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel coverLabel = new JLabel("Cover:");
        coverLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(coverLabel, gbc);

       
        JPanel coverPanel = new JPanel(new BorderLayout(5, 5));
        coverPanel.setBackground(Color.WHITE);

        JLabel coverPreviewLabel = new JLabel();
        coverPreviewLabel.setPreferredSize(new Dimension(120, 160));
        coverPreviewLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        coverPreviewLabel.setHorizontalAlignment(JLabel.CENTER);

        JPanel coverButtonsPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        coverButtonsPanel.setBackground(Color.WHITE);

        JButton uploadCoverButton = new JButton("Upload Cover");
        uploadCoverButton.setBackground(new Color(0, 123, 255));
        uploadCoverButton.setForeground(Color.BLACK);
        uploadCoverButton.setFont(new Font("Arial", Font.BOLD, 12));

        JButton removeCoverButton = new JButton("Remove Cover");
        removeCoverButton.setBackground(new Color(220, 53, 69));
        removeCoverButton.setForeground(Color.BLACK);
        removeCoverButton.setFont(new Font("Arial", Font.BOLD, 12));

        coverButtonsPanel.add(uploadCoverButton);
        coverButtonsPanel.add(removeCoverButton);

        coverPanel.add(coverPreviewLabel, BorderLayout.CENTER);
        coverPanel.add(coverButtonsPanel, BorderLayout.SOUTH);

        gbc.gridx = 1;
        formPanel.add(coverPanel, gbc);

       
        gbc.gridx = 0; gbc.gridy = 5;
        JLabel quantityLabel = new JLabel("Quantity:");
        quantityLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(quantityLabel, gbc);

        gbc.gridx = 1;
        SpinnerNumberModel quantityModel = new SpinnerNumberModel(1, 1, 100, 1);
        JSpinner quantitySpinner = new JSpinner(quantityModel);
        quantitySpinner.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(quantitySpinner, gbc);

       
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonsPanel.setBackground(Color.WHITE);

        JButton addButton = new JButton("Add Book");
        addButton.setBackground(new Color(40, 167, 69));
        addButton.setForeground(Color.BLACK);
        addButton.setFont(new Font("Arial", Font.BOLD, 12));

        JButton clearButton = new JButton("Clear");
        clearButton.setBackground(new Color(108, 117, 125));
        clearButton.setForeground(Color.BLACK);
        clearButton.setFont(new Font("Arial", Font.BOLD, 12));

        JButton cancelButton = new JButton("Cancel");
        cancelButton.setBackground(new Color(220, 53, 69));
        cancelButton.setForeground(Color.BLACK);
        cancelButton.setFont(new Font("Arial", Font.BOLD, 12));

        buttonsPanel.add(addButton);
        buttonsPanel.add(clearButton);
        buttonsPanel.add(cancelButton);

       
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonsPanel, BorderLayout.SOUTH);
        addBookDialog.add(mainPanel);

        
        uploadCoverButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter("Image files", "jpg", "jpeg", "png", "gif"));
            
            if (fileChooser.showOpenDialog(addBookDialog) == JFileChooser.APPROVE_OPTION) {
                try {
                    File selectedFile = fileChooser.getSelectedFile();
                    BufferedImage originalImage = ImageIO.read(selectedFile);
                    
                    if (originalImage != null) {
                        Image scaledImage = originalImage.getScaledInstance(120, 160, Image.SCALE_SMOOTH);
                        coverPreviewLabel.setIcon(new ImageIcon(scaledImage));
                        coverPreviewLabel.putClientProperty("originalFile", selectedFile);
                    }
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(addBookDialog,
                        "Error loading image: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });

      
        removeCoverButton.addActionListener(e -> {
            coverPreviewLabel.setIcon(null);
            coverPreviewLabel.putClientProperty("originalFile", null);
        });

       
        addButton.addActionListener(e -> {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String year = yearField.getText().trim();
            String genre = genreCombo.getSelectedItem().toString().trim();
            int quantity = (Integer) quantitySpinner.getValue();

        if (title.isEmpty() || author.isEmpty() || year.isEmpty() || genre.isEmpty()) {
                JOptionPane.showMessageDialog(addBookDialog,
                    "Please fill in all fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

            try {
                int yr = Integer.parseInt(year);
                if (year.length() != 4 || yr < 1000 || yr > LocalDate.now().getYear()) {
                    JOptionPane.showMessageDialog(addBookDialog,
                        "Please enter a valid 4-digit year between 1000 and current year.",
                        "Invalid Year",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(addBookDialog,
                    "Please enter a valid numeric year.",
                    "Invalid Year",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

           
        boolean isDuplicate = books.stream()
            .anyMatch(book -> book.getTitle().equalsIgnoreCase(title) && 
                            book.getAuthor().equalsIgnoreCase(author));
        
        if (isDuplicate) {
                JOptionPane.showMessageDialog(addBookDialog,
                "A book with the same title and author already exists.", 
                "Duplicate Book", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

           
            for (int i = 0; i < quantity; i++) {
                Book newBook = new Book(nextBookId(), title, author, year, genre);
                
               
                File coverFile = (File) coverPreviewLabel.getClientProperty("originalFile");
                if (coverFile != null) {
                    try {
                       
                        new File(BOOK_COVERS_DIR).mkdirs();
                        
                       
                        String filename = "cover_" + newBook.getId() + "_" + System.currentTimeMillis() + ".png";
                        File outputFile = new File(BOOK_COVERS_DIR, filename);
                        
                       
                        BufferedImage originalImage = ImageIO.read(coverFile);
                        ImageIO.write(originalImage, "PNG", outputFile);
                        
                        newBook.setCoverImagePath(outputFile.getAbsolutePath());
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(addBookDialog,
                            "Error saving cover image: " + ex.getMessage(),
                            "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        books.add(newBook);
            }

        saveBooks();
            refreshTable();
            updateDashboardStats();
            
            JOptionPane.showMessageDialog(addBookDialog,
                String.format("Successfully added %d copy/copies of '%s'", quantity, title),
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            addBookDialog.dispose();
        });

       
        clearButton.addActionListener(e -> {
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
            genreCombo.setSelectedIndex(0);
            coverPreviewLabel.setIcon(null);
            coverPreviewLabel.putClientProperty("originalFile", null);
            quantitySpinner.setValue(1);
        });

       
        cancelButton.addActionListener(e -> addBookDialog.dispose());

        addBookDialog.setVisible(true);
    }

    private int nextBookId() {
        return books.isEmpty() ? 1 : books.get(books.size() - 1).getId() + 1;
    }

    private void searchBooks() {
        String criteria = (String) searchTypeCombo.getSelectedItem();
        String keyword = searchField.getText().trim();
        String availability = (String) availabilityFilterCombo.getSelectedItem();

        if ("Year".equals(criteria)) {
            if (keyword.isEmpty()) {
                refreshTable(books);
                return;
            }
            if (!keyword.matches("\\d{4}")) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter a valid 4-digit year.", 
                    "Search Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        List<Book> filtered = books.stream()
                .filter(b -> keyword.isEmpty() || containsIgnoreCase(b, criteria, keyword))
                .filter(b -> {
                    if ("Available".equalsIgnoreCase(availability))
                        return "Available".equalsIgnoreCase(b.getStatus());
                    if ("Borrowed".equalsIgnoreCase(availability))
                        return !"Available".equalsIgnoreCase(b.getStatus());
                    return true;
                })
                .collect(Collectors.toList());

        refreshTable(filtered);
        setStatus("Search applied: " + criteria + ", availability: " + availability);
    }

    private boolean containsIgnoreCase(Book b, String criteria, String keyword) {
        switch (criteria) {
            case "Title":
                return b.getTitle().toLowerCase().contains(keyword.toLowerCase());
            case "Author":
                return b.getAuthor().toLowerCase().contains(keyword.toLowerCase());
            case "Genre":
                return b.getGenre().toLowerCase().contains(keyword.toLowerCase());
            case "Year":
                return b.getPublicationYear().equals(keyword); 
            default:
                return false;
        }
    }

    private void refreshTable() {
        refreshTable(books);
    }

    private void refreshTable(List<Book> bookList) {
        tableModel.setRowCount(0);
        for (Book b : bookList) {
            tableModel.addRow(new Object[] { b, b.getTitle(), b.getAuthor(), b.getPublicationYear(),
                    b.getGenre(), b.getStatus() });
        }
        
       
        if (table.getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setCellRenderer(new BookCoverRenderer());
            table.setRowHeight(100); // Increase row height to accommodate covers
            table.getColumnModel().getColumn(0).setPreferredWidth(80);
        }
    }

    private boolean handleBookIssue(Book book) {
       
        long borrowedCount = borrowRecords.stream()
            .filter(r -> r.getUser().equals(loggedInUser) && !r.isReturned())
            .count();
        
        if (borrowedCount >= MAX_BORROW_LIMIT) {
            JOptionPane.showMessageDialog(this,
                "You have reached the maximum number of borrowed books (" + MAX_BORROW_LIMIT + ").",
                "Borrow Limit Reached", JOptionPane.WARNING_MESSAGE);
            setStatus("Borrow limit reached.");
            return false;
        }

       
        boolean hasOverdueBooks = borrowRecords.stream()
            .filter(r -> r.getUser().equals(loggedInUser) && !r.isReturned())
            .anyMatch(r -> r.getDueDate().isBefore(LocalDate.now()));
        
        if (hasOverdueBooks) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "You have overdue books. Would you still like to borrow this book?",
                "Overdue Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) {
                return false;
            }
        }

        
        LocalDate issueDate = LocalDate.now();
        LocalDate dueDate = issueDate.plusWeeks(2);
        
        String message = String.format("""
            Book Details:
            Title: %s
            Author: %s
            Issue Date: %s
            Due Date: %s
            
            Do you want to borrow this book?""",
            book.getTitle(),
            book.getAuthor(),
            issueDate.format(DATE_FORMATTER),
            dueDate.format(DATE_FORMATTER));

        int confirm = JOptionPane.showConfirmDialog(this, message,
            "Confirm Borrow", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
           
            book.setStatus("Borrowed");
            BorrowRecord record = new BorrowRecord(book, loggedInUser, issueDate, dueDate);
            borrowRecords.add(record);
            
           
            saveBooks();
            saveBorrowRecords();
            refreshTable();
            updateDashboardStats();
            
           
            log("User borrowed book id=" + book.getId() + " user=" + loggedInUser.getUsername());
            
            
            String successMessage = String.format("""
                Book borrowed successfully!
                
                Due Date: %s
                
                Please return the book on time to avoid late fees.
                Late Fee Rate: $1.00 per day""",
                dueDate.format(DATE_FORMATTER));
                
            JOptionPane.showMessageDialog(this, successMessage,
                "Success", JOptionPane.INFORMATION_MESSAGE);
            setStatus("Book borrowed: " + book.getTitle());
            
            
            String month = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM yyyy"));
            int year = LocalDate.now().getYear();
            
            monthlyBorrowedBooks.computeIfAbsent(month, k -> new HashMap<>())
                               .merge(book, 1, Integer::sum);
            yearlyBorrowedBooks.computeIfAbsent(year, k -> new HashMap<>())
                               .merge(book, 1, Integer::sum);
            
            return true;
        }
        return false;
    }

    private void handleBookReturn(Book book) {
        BorrowRecord currentRecord = borrowRecords.stream()
            .filter(r -> r.getBook().equals(book) && !r.isReturned())
            .findFirst()
            .orElse(null);
            
        if (currentRecord == null) {
            JOptionPane.showMessageDialog(this, 
                "Error: No borrow record found for this book.",
                "Error", JOptionPane.ERROR_MESSAGE);
            setStatus("No borrow record found for book.");
            return;
        }

        if (!currentRecord.getUser().equals(loggedInUser)) {
            JOptionPane.showMessageDialog(this,
                "This book is currently borrowed by another user.",
                "Cannot Return", JOptionPane.WARNING_MESSAGE);
            setStatus("Book borrowed by another user.");
            return;
        }

      
        currentRecord.updateStatus();
        double lateFee = currentRecord.getLateFee();
       
        StringBuilder message = new StringBuilder();
        message.append("Return Details:\n");
        message.append("Title: ").append(book.getTitle()).append("\n");
        message.append("Borrow Date: ").append(currentRecord.getDateBorrowed().format(DATE_FORMATTER)).append("\n");
        message.append("Due Date: ").append(currentRecord.getDueDate().format(DATE_FORMATTER)).append("\n");
        
        if (lateFee > 0) {
            message.append("\nLate Fee: $").append(String.format("%.2f", lateFee)).append("\n");
            message.append("Days Overdue: ")
                .append(ChronoUnit.DAYS.between(currentRecord.getDueDate(), LocalDate.now()))
                .append("\n");
        }
        
        message.append("\nDo you want to return this book?");

        int confirm = JOptionPane.showConfirmDialog(this,
            message.toString(), "Confirm Return",
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
           
            book.setStatus("Available");
            currentRecord.setReturned(true);
            
           
            saveBooks();
            saveBorrowRecords();
            refreshTable();
            updateDashboardStats();
            
            
            log("User returned book id=" + book.getId() + " user=" + loggedInUser.getUsername() +
                (lateFee > 0 ? " with late fee: $" + String.format("%.2f", lateFee) : ""));
            
           
            String successMessage = "Book returned successfully!";
            if (lateFee > 0) {
                successMessage += "\n\nLate Fee Due: $" + String.format("%.2f", lateFee);
            }
            
            JOptionPane.showMessageDialog(this, successMessage,
                "Success", JOptionPane.INFORMATION_MESSAGE);
            setStatus("Book returned: " + book.getTitle());
        }
    }

    private void addSampleBooks() {
        books.add(new Book(nextBookId(), "The Great Gatsby", "F. Scott Fitzgerald", "1925", "Classic Fiction"));
        books.add(new Book(nextBookId(), "To Kill a Mockingbird", "Harper Lee", "1960", "Classic Fiction"));
        books.add(new Book(nextBookId(), "1984", "George Orwell", "1949", "Dystopian Fiction"));
        books.add(new Book(nextBookId(), "Pride and Prejudice", "Jane Austen", "1813", "Romance"));
        books.add(new Book(nextBookId(), "The Hobbit", "J.R.R. Tolkien", "1937", "Fantasy"));
        books.add(new Book(nextBookId(), "The Catcher in the Rye", "J.D. Salinger", "1951", "Coming-of-age Fiction"));
        books.add(new Book(nextBookId(), "Brave New World", "Aldous Huxley", "1932", "Science Fiction"));
        books.add(new Book(nextBookId(), "The Lord of the Rings", "J.R.R. Tolkien", "1954", "Fantasy"));
        books.add(new Book(nextBookId(), "Jane Eyre", "Charlotte Bronte", "1847", "Gothic Fiction"));
        books.add(new Book(nextBookId(), "The Chronicles of Narnia", "C.S. Lewis", "1950", "Children's Fantasy"));
        saveBooks();
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            log("SHA-256 algorithm not found: " + ex.getMessage());
            return null;
        }
    }

    private void addToolTip(JComponent comp, String tip) {
        comp.setToolTipText(tip);
    }

    private void log(String message) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
        String userPrefix = (loggedInUser != null) ? "[" + loggedInUser.getUsername() + "] " : "";
        String logEntry = "[" + timestamp + "] " + userPrefix + message;
        try (PrintWriter pw = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            pw.println(logEntry);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private ArrayList<User> loadUsers() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USERS_FILE))) {
            return (ArrayList<User>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new ArrayList<>();
        }
    }

    private void saveUsers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS_FILE))) {
            oos.writeObject(users);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving users data.", "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    private ArrayList<Book> loadBooks() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(BOOKS_FILE))) {
            return (ArrayList<Book>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new ArrayList<>();
        }
    }

    private void saveBooks() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(BOOKS_FILE))) {
            oos.writeObject(books);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving books data.", "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    private ArrayList<BorrowRecord> loadBorrowRecords() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(BORROW_FILE))) {
            return (ArrayList<BorrowRecord>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new ArrayList<>();
        }
    }

    private void saveBorrowRecords() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(BORROW_FILE))) {
            oos.writeObject(borrowRecords);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving borrow records data.", "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class Book implements Serializable {
        private static final long serialVersionUID = 1L;
        private int id;
        private String title;
        private String author;
        private String publicationYear;
        private String genre;
        private String status;
        private String coverImagePath;

        public Book(int id, String title, String author, String publicationYear, String genre) {
            this.id = id;
            this.title = title;
            this.author = author;
            this.publicationYear = publicationYear;
            this.genre = genre;
            this.status = "Available";
        }

        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getAuthor() { return author; }
        public String getPublicationYear() { return publicationYear; }
        public String getGenre() { return genre; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getCoverImagePath() { return coverImagePath; }
        public void setCoverImagePath(String coverImagePath) { this.coverImagePath = coverImagePath; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Book)) return false;
            Book book = (Book) o;
            return id == book.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    private static class BorrowRecord implements Serializable {
        private static final long serialVersionUID = 1L;
        private Book book;
        private User user;
        private LocalDate dateBorrowed;
        private LocalDate dueDate;
        private LocalDate dateReturned;
        private boolean returned;
        private double lateFee;
        private String status; 
        private String notes; 
        
        public BorrowRecord(Book book, User user, LocalDate dateBorrowed, LocalDate dueDate) {
            this.book = book;
            this.user = user;
            this.dateBorrowed = dateBorrowed;
            this.dueDate = dueDate;
            this.returned = false;
            this.lateFee = 0.0;
            this.status = "ISSUED";
        }

        public Book getBook() { return book; }
        public User getUser() { return user; }
        public LocalDate getDateBorrowed() { return dateBorrowed; }
        public LocalDate getDueDate() { return dueDate; }
        public LocalDate getDateReturned() { return dateReturned; }
        public boolean isReturned() { return returned; }
        public double getLateFee() { return lateFee; }
        public String getStatus() { return status; }
        public String getNotes() { return notes; }

        public void setReturned(boolean returned) { 
            this.returned = returned;
            if (returned) {
                this.dateReturned = LocalDate.now();
                this.status = "RETURNED";
            }
        }

        public void setLateFee(double fee) { this.lateFee = fee; }
        public void setStatus(String status) { this.status = status; }
        public void setNotes(String notes) { this.notes = notes; }

        public void updateStatus() {
            if (!returned && LocalDate.now().isAfter(dueDate)) {
                status = "OVERDUE";
               
                long daysOverdue = java.time.temporal.ChronoUnit.DAYS.between(dueDate, LocalDate.now());
                lateFee = Math.max(0, daysOverdue * 1.0);
            }
        }
    }

        private static class User implements Serializable {
        private static final long serialVersionUID = 1L;
        private String name;
        private String username;
        private String password;
        private String course;
        private int year;
        private String semester;
        private int age;
        private String gender;
        private String role;
        private String profilePicturePath; 

        public User(String name, String username, String password, String course, int year, String semester, int age, String gender, String role) {
            this.name = name;
            this.username = username;
            this.password = password;
            this.course = course;
            this.year = year;
            this.semester = semester;
            this.age = age;
            this.gender = gender;
            this.role = role;
            this.profilePicturePath = null;
        }

        public String getName() { return name; }
        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public String getCourse() { return course; }
        public int getYear() { return year; }
        public String getSemester() { return semester; }
        public int getAge() { return age; }
        public String getGender() { return gender; }
        public String getRole() { return role; }
        public String getProfilePicturePath() { return profilePicturePath; }
        public void setProfilePicturePath(String path) { this.profilePicturePath = path; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof User)) return false;
            User user = (User) o;
            return username.equals(user.username);
        }

        @Override
        public int hashCode() {
            return Objects.hash(username);
        }
    }

    private static class BookEditDialog extends JDialog {
        private JTextField titleField, authorField, yearField, genreField;
        private JButton saveButton, cancelButton;
        private boolean saved = false;
        private Book book;
        private JLabel coverImageLabel;
        private static final int COVER_IMAGE_SIZE = 150;

        public BookEditDialog(JFrame parent, Book book) {
            super(parent, "Edit Book", true);
            this.book = book;
            setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6, 6, 6, 6);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            
            JPanel coverPanel = new JPanel(new BorderLayout(5, 5));
            coverPanel.setBorder(BorderFactory.createTitledBorder("Book Cover"));
            coverImageLabel = new JLabel();
            coverImageLabel.setPreferredSize(new Dimension(COVER_IMAGE_SIZE, COVER_IMAGE_SIZE));
            coverImageLabel.setHorizontalAlignment(JLabel.CENTER);
            coverImageLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            
           
            JPopupMenu coverMenu = new JPopupMenu();
            JMenuItem addCoverItem = new JMenuItem("Add/Change Cover");
            JMenuItem removeCoverItem = new JMenuItem("Remove Cover");
            
            addCoverItem.addActionListener(e -> uploadCoverImage());
            removeCoverItem.addActionListener(e -> removeCoverImage());
            
            coverMenu.add(addCoverItem);
            coverMenu.add(removeCoverItem);
            
            coverImageLabel.setComponentPopupMenu(coverMenu);
            coverImageLabel.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    coverImageLabel.setBorder(BorderFactory.createLineBorder(new Color(70, 130, 180), 2));
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    coverImageLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                }
            });
            
            
            if (book.getCoverImagePath() != null) {
                try {
                    File coverFile = new File(BOOK_COVERS_DIR, book.getCoverImagePath());
                    if (coverFile.exists()) {
                        BufferedImage img = ImageIO.read(coverFile);
                        Image scaledImg = img.getScaledInstance(COVER_IMAGE_SIZE, COVER_IMAGE_SIZE, Image.SCALE_SMOOTH);
                        coverImageLabel.setIcon(new ImageIcon(scaledImg));
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            coverPanel.add(coverImageLabel, BorderLayout.CENTER);

            gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
            add(coverPanel, gbc);

            gbc.gridwidth = 1;
            gbc.gridx = 0; gbc.gridy = 1;
            add(new JLabel("Title:"), gbc);
            gbc.gridx = 1;
            titleField = new JTextField(20);
            titleField.setText(book.getTitle());
            add(titleField, gbc);

            gbc.gridx = 0; gbc.gridy = 2;
            add(new JLabel("Author:"), gbc);
            gbc.gridx = 1;
            authorField = new JTextField(20);
            authorField.setText(book.getAuthor());
            add(authorField, gbc);

            gbc.gridx = 0; gbc.gridy = 3;
            add(new JLabel("Year:"), gbc);
            gbc.gridx = 1;
            yearField = new JTextField(20);
            yearField.setText(book.getPublicationYear());
            ((AbstractDocument) yearField.getDocument()).setDocumentFilter(new DocumentFilter() {
                @Override
                public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                    if (!string.isEmpty() && !string.matches("\\d+")) {
                        return;
                    }
                    String resultingText = fb.getDocument().getText(0, fb.getDocument().getLength()) + string;
                    if (resultingText.length() <= 4) {
                        try {
                            int year = Integer.parseInt(resultingText);
                            if (resultingText.length() == 4 && (year < 1000 || year > LocalDate.now().getYear())) {
                                return;
                            }
                            super.insertString(fb, offset, string, attr);
                        } catch (NumberFormatException e) {
                            return;
                        }
                    }
                }

                @Override
                public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                    if (!text.isEmpty() && !text.matches("\\d+")) {
                        return;
                    }
                    String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                    String resultingText = currentText.substring(0, offset) + text + currentText.substring(offset + length);
                    
                    if (resultingText.length() <= 4) {
                        try {
                            int year = Integer.parseInt(resultingText);
                            if (resultingText.length() == 4 && (year < 1000 || year > LocalDate.now().getYear())) {
                                return;
                            }
                            super.replace(fb, offset, length, text, attrs);
                        } catch (NumberFormatException e) {
                            return;
                        }
                    }
                }
            });
            add(yearField, gbc);

            gbc.gridx = 0; gbc.gridy = 4;
            add(new JLabel("Genre:"), gbc);
            gbc.gridx = 1;
            genreField = new JTextField(20);
            genreField.setText(book.getGenre());
            add(genreField, gbc);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            saveButton = new JButton("Save");
            cancelButton = new JButton("Cancel");
            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
            add(buttonPanel, gbc);

            saveButton.addActionListener(e -> onSave());
            cancelButton.addActionListener(e -> onCancel());

            pack();
            setLocationRelativeTo(parent);
        }

        private void uploadCoverImage() {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter("Image files", "jpg", "jpeg", "png", "gif"));
            
            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    
                    File bookCoversDir = new File(BOOK_COVERS_DIR);
                    if (!bookCoversDir.exists()) {
                        bookCoversDir.mkdirs();
                    }

                    
                    BufferedImage originalImage = ImageIO.read(fileChooser.getSelectedFile());
                    Image scaledImage = originalImage.getScaledInstance(COVER_IMAGE_SIZE, COVER_IMAGE_SIZE, Image.SCALE_SMOOTH);
                    coverImageLabel.setIcon(new ImageIcon(scaledImage));
                    
                   
                    String filename = "cover_" + book.getId() + "_" + System.currentTimeMillis() + ".png";
                    File outputFile = new File(bookCoversDir, filename);
                  

                    ImageIO.write(originalImage, "PNG", outputFile);
                    
                    
                    book.setCoverImagePath(filename);
                    
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, 
                        "Error saving cover image: " + ex.getMessage(), 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        }

        private void onSave() {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String year = yearField.getText().trim();
            String genre = genreField.getText().trim();

            if (title.isEmpty() || author.isEmpty() || year.isEmpty() || genre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int yr = Integer.parseInt(year);
                if (year.length() != 4 || yr < 1000 || yr > LocalDate.now().getYear()) {
                    JOptionPane.showMessageDialog(this, 
                        "Please enter a valid 4-digit year between 1000 and current year", 
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Year must be a valid number", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            book.title = title;
            book.author = author;
            book.publicationYear = year;
            book.genre = genre;

            saved = true;
            dispose();
        }

        private void onCancel() {
            saved = false;
            dispose();
        }

        public boolean isSaved() {
            return saved;
        }

        private void removeCoverImage() {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to remove the book cover?",
                "Confirm Removal",
                JOptionPane.YES_NO_OPTION);
                
            if (confirm == JOptionPane.YES_OPTION) {
              
                if (book.getCoverImagePath() != null) {
                    File oldCover = new File(BOOK_COVERS_DIR, book.getCoverImagePath());
                    if (oldCover.exists()) {
                        oldCover.delete();
                    }
                }
                
                
                book.setCoverImagePath(null);
                coverImageLabel.setIcon(null);
                coverImageLabel.setText("No Cover");
            }
        }
    }

    private void setupSidebarMenu() {
       
        JPanel sidebarContainer = new JPanel(new BorderLayout());
        sidebarContainer.setBackground(SIDEBAR_BG);

        
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(new Color(44, 51, 56));
        sidebarPanel.setPreferredSize(new Dimension(0, getHeight())); 
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        
        slideTimer = new javax.swing.Timer(ANIMATION_INTERVAL, null);
        slideTimer.setRepeats(true);

        
        toggleSidebarButton = new JButton("☰");
        toggleSidebarButton.setFont(new Font("Arial", Font.BOLD, 16));
        toggleSidebarButton.setForeground(Color.WHITE);
        toggleSidebarButton.setBackground(new Color(44, 51, 56));
        toggleSidebarButton.setBorderPainted(false);
        toggleSidebarButton.setFocusPainted(false);
        toggleSidebarButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleSidebarButton.setPreferredSize(new Dimension(30, 30));
        toggleSidebarButton.addActionListener(e -> toggleSidebar());

      
        JPanel toggleWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
        toggleWrapper.setBackground(new Color(44, 51, 56));
        toggleWrapper.add(toggleSidebarButton);

       
        JPanel profilePanel = new JPanel();
        profilePanel.setLayout(new BoxLayout(profilePanel, BoxLayout.Y_AXIS));
        profilePanel.setBackground(SIDEBAR_BG);
        profilePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        profilePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
       
        JPanel picturePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        picturePanel.setBackground(SIDEBAR_BG);
        picturePanel.setMaximumSize(new Dimension(SIDEBAR_WIDTH, PROFILE_IMAGE_SIZE + 20));
        
       
        profileImageLabel = new JLabel();
        setDefaultProfileImage();
        picturePanel.add(profileImageLabel);
        
        
        JPanel userInfoPanel = new JPanel();
        userInfoPanel.setLayout(new BoxLayout(userInfoPanel, BoxLayout.Y_AXIS));
        userInfoPanel.setBackground(SIDEBAR_BG);
        userInfoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        userInfoPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        
        JLabel nameLabel = new JLabel(loggedInUser != null ? loggedInUser.getUsername() : "Guest");
        nameLabel.setForeground(SIDEBAR_TEXT);
        nameLabel.setFont(SIDEBAR_TITLE_FONT);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
       
        JLabel roleLabel = new JLabel(loggedInUser != null ? loggedInUser.getRole().toUpperCase() : "USER");
        roleLabel.setForeground(new Color(158, 158, 158));
        roleLabel.setFont(SIDEBAR_SMALL_FONT);
        roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
       
        userInfoPanel.add(nameLabel);
        userInfoPanel.add(Box.createVerticalStrut(5));
        userInfoPanel.add(roleLabel);
        
      
        JButton changePictureBtn = new JButton("Change Picture");
        changePictureBtn.setForeground(SIDEBAR_TEXT);
        changePictureBtn.setBackground(SIDEBAR_HOVER);
        changePictureBtn.setBorderPainted(false);
        changePictureBtn.setFocusPainted(false);
        changePictureBtn.setFont(SIDEBAR_SMALL_FONT);
        changePictureBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        changePictureBtn.setMaximumSize(new Dimension(SIDEBAR_WIDTH - 40, 30));
        changePictureBtn.addActionListener(e -> changeProfilePicture());
        
       
        profilePanel.add(picturePanel);
        profilePanel.add(userInfoPanel);
        profilePanel.add(Box.createVerticalStrut(10));
        profilePanel.add(changePictureBtn);
        profilePanel.add(Box.createVerticalStrut(10));
        
      
        sidebarPanel.add(profilePanel);
        
      
        JSeparator separator = new JSeparator();
        separator.setForeground(SIDEBAR_SEPARATOR);
        separator.setMaximumSize(new Dimension(SIDEBAR_WIDTH, 1));
        sidebarPanel.add(separator);
        sidebarPanel.add(Box.createVerticalStrut(20));

     
        JButton userProfileBtn = createSidebarButton("User Profile");
        userProfileBtn.addActionListener(e -> showUserInfoDialog());
        sidebarPanel.add(userProfileBtn);
        sidebarPanel.add(Box.createVerticalStrut(5));

        
        JButton statsBtn = createSidebarButton("Statistics");
        statsBtn.addActionListener(e -> showStatisticsDialog());
        sidebarPanel.add(statsBtn);
        sidebarPanel.add(Box.createVerticalStrut(5));

       
        JButton helpBtn = createSidebarButton("Help");
        helpBtn.addActionListener(e -> showAboutDialog());
        sidebarPanel.add(helpBtn);
        sidebarPanel.add(Box.createVerticalStrut(5));

       
        JSeparator logoutSeparator = new JSeparator();
        logoutSeparator.setForeground(SIDEBAR_SEPARATOR);
        logoutSeparator.setMaximumSize(new Dimension(SIDEBAR_WIDTH, 1));
        sidebarPanel.add(logoutSeparator);
        sidebarPanel.add(Box.createVerticalStrut(10));

       
        JButton logoutBtn = createSidebarButton("Logout");
        logoutBtn.setForeground(new Color(220, 53, 69)); 
        logoutBtn.addActionListener(e -> performLogout());
        sidebarPanel.add(logoutBtn);

       
        sidebarContainer.add(sidebarPanel, BorderLayout.CENTER);
        sidebarContainer.add(toggleWrapper, BorderLayout.EAST);

       
        getContentPane().add(sidebarContainer, BorderLayout.WEST);
    }

    private JButton createSidebarButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(44, 51, 56));
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        
       
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(55, 62, 67));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(44, 51, 56));
            }
        });

        return button;
    }

    private void toggleSidebar() {
        if (slideTimer != null && slideTimer.isRunning()) {
            slideTimer.stop();
        }

        final int targetWidth = isSidebarVisible ? 0 : SIDEBAR_WIDTH;
        final int startWidth = isSidebarVisible ? SIDEBAR_WIDTH : 0;
        
       
        slideTimer = new javax.swing.Timer(5, null);
        
        final long startTime = System.currentTimeMillis();
        final long duration = 150;
        
        
        JPanel glassPane = (JPanel) getGlassPane();
        glassPane.setLayout(null);
        glassPane.setVisible(true);
        
      
        sidebarPanel.setDoubleBuffered(true);
        
        slideTimer.addActionListener(e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            
            if (elapsed >= duration) {
              
                slideTimer.stop();
                sidebarPanel.setPreferredSize(new Dimension(targetWidth, getHeight()));
                toggleSidebarButton.setText(isSidebarVisible ? "☰" : "×");
                isSidebarVisible = !isSidebarVisible;
                
               
                Container parent = sidebarPanel.getParent();
                if (parent != null) {
                    parent.invalidate();
                    parent.validate();
                }
                repaint();
                
                glassPane.setVisible(false);
                return;
            }
            
           
            double progress = Math.min(1.0, elapsed / (double) duration);
            
            double easedProgress = 1 - Math.pow(1 - progress, 3);
            
          
            int newWidth = startWidth + (int) (easedProgress * (targetWidth - startWidth));
            
           
            sidebarPanel.setPreferredSize(new Dimension(newWidth, getHeight()));
            sidebarPanel.invalidate();
            
            
            Container parent = sidebarPanel.getParent();
            if (parent != null) {
                parent.invalidate();
                parent.validate();
            }
            
            
            Rectangle bounds = sidebarPanel.getBounds();
            repaint(bounds.x, bounds.y, bounds.width, bounds.height);
        });

       
        slideTimer.setCoalesce(true);
        slideTimer.setRepeats(true);
        slideTimer.start();
    }

   
    private void initializeSidebar() {
       
        
       
        sidebarPanel.setDoubleBuffered(true);
        
       
        slideTimer = new javax.swing.Timer(5, null);
        slideTimer.setCoalesce(true);
        slideTimer.setRepeats(true);
        
      
        System.setProperty("sun.java2d.opengl", "true");
        
        
    }

    @Override
    public void addNotify() {
        super.addNotify();
       
        if (getGraphicsConfiguration() != null) {
            getGraphicsConfiguration().getDevice().setFullScreenWindow(null);
        }
    }

   
    private void updateDashboardStats() {
       
        if (booksValueLabel != null) {
            booksValueLabel.setText(calculateCardValue("Books"));
        }
        if (membersValueLabel != null) {
            membersValueLabel.setText(calculateCardValue("Members"));
        }
        if (borrowBooksValueLabel != null) {
            borrowBooksValueLabel.setText(calculateCardValue("Borrow Books"));
        }
        if (returnBooksValueLabel != null) {
            returnBooksValueLabel.setText(calculateCardValue("Return Books"));
        }
        
       
        long issuedCount = borrowRecords.stream()
            .filter(r -> !r.isReturned())
            .count();
        long returnedCount = borrowRecords.stream()
            .filter(r -> r.isReturned())
            .count();
        long overdueCount = borrowRecords.stream()
            .filter(r -> !r.isReturned() && r.getDueDate().isBefore(LocalDate.now()))
            .count();
        long recommendedCount = books.stream()
            .filter(b -> "Available".equalsIgnoreCase(b.getStatus()))
            .limit(3)
            .count();
        
        if (issuedValueLabel != null) {
            issuedValueLabel.setText(String.valueOf(issuedCount));
        }
        if (returnedValueLabel != null) {
            returnedValueLabel.setText(String.valueOf(returnedCount));
        }
        if (notReturnedValueLabel != null) {
            notReturnedValueLabel.setText(String.valueOf(overdueCount));
        }
        
       
        if (dateValueLabel != null) {
            dateValueLabel.setText(new SimpleDateFormat("MM/dd/yyyy").format(new Date()));
        }
        
       
        for (Component comp : libraryPanel.getComponents()) {
            if (comp instanceof JPanel) {
                for (Component inner : ((JPanel) comp).getComponents()) {
                    if (inner instanceof JPanel statusPanel) {
                        for (Component card : statusPanel.getComponents()) {
                            if (card instanceof JPanel cardPanel) {
                                for (Component content : cardPanel.getComponents()) {
                                    if (content instanceof JPanel contentPanel) {
                                        Component[] labels = contentPanel.getComponents();
                                        if (labels.length >= 2 && labels[0] instanceof JLabel titleLabel) {
                                            String title = titleLabel.getText();
                                            if (labels[1] instanceof JLabel valueLabel) {
                                                switch (title) {
                                                    case "BORROWED BOOKS":
                                                        valueLabel.setText(String.valueOf(issuedCount));
                                                        break;
                                                    case "RETURNED BOOKS":
                                                        valueLabel.setText(String.valueOf(returnedCount));
                                                        break;
                                                    case "RECOMMENDED BOOKS":
                                                        valueLabel.setText(String.valueOf(recommendedCount));
                                                        break;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void showMembersManagementDialog() {
        if (loggedInUser == null || !"admin".equalsIgnoreCase(loggedInUser.getRole())) {
            JOptionPane.showMessageDialog(this, "Only administrators can manage members.", "Access Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog membersDialog = new JDialog(this, "Members Management", true);
        membersDialog.setLayout(new BorderLayout(10, 10));
        membersDialog.setSize(900, 600);
        membersDialog.setLocationRelativeTo(this);

        
        String[] columns = {"Name", "Username", "Course", "Year", "Semester", "Age", "Gender", "Role"};
        DefaultTableModel membersTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable membersTable = new JTable(membersTableModel);
        membersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        membersTable.setAutoCreateRowSorter(true);
        membersTable.setRowHeight(25);
        membersTable.getTableHeader().setReorderingAllowed(false);

       
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(20);
        JComboBox<String> searchTypeCombo = new JComboBox<>(new String[]{"Name", "Username", "Course", "Role"});
        JButton searchButton = new JButton("Search");

        searchPanel.add(new JLabel("Search by:"));
        searchPanel.add(searchTypeCombo);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

       
        JComboBox<String> roleFilter = new JComboBox<>(new String[]{"All", "Admin", "User"});
        searchPanel.add(new JLabel("Role:"));
        searchPanel.add(roleFilter);

        
        for (User user : users) {
            membersTableModel.addRow(new Object[]{
                user.getName(),
                user.getUsername(),
                user.getCourse(),
                user.getYear() + (user.getYear() == 1 ? "st" : user.getYear() == 2 ? "nd" : user.getYear() == 3 ? "rd" : "th") + " Year",
                user.getSemester(),
                user.getAge(),
                user.getGender(),
                user.getRole()
            });
        }

        
        ActionListener searchListener = e -> {
            String searchText = searchField.getText().toLowerCase().trim();
            String searchType = (String) searchTypeCombo.getSelectedItem();
            String roleFilterValue = (String) roleFilter.getSelectedItem();

            membersTableModel.setRowCount(0);
            for (User user : users) {
                boolean matchesSearch = searchText.isEmpty() ||
                    (searchType.equals("Name") && user.getName().toLowerCase().contains(searchText)) ||
                    (searchType.equals("Username") && user.getUsername().toLowerCase().contains(searchText)) ||
                    (searchType.equals("Course") && user.getCourse().toLowerCase().contains(searchText)) ||
                    (searchType.equals("Role") && user.getRole().toLowerCase().contains(searchText));

                boolean matchesRole = roleFilterValue.equals("All") ||
                    (roleFilterValue.equals("Admin") && "admin".equalsIgnoreCase(user.getRole())) ||
                    (roleFilterValue.equals("User") && "user".equalsIgnoreCase(user.getRole()));

                if (matchesSearch && matchesRole) {
                    membersTableModel.addRow(new Object[]{
                        user.getName(),
                        user.getUsername(),
                        user.getCourse(),
                        user.getYear() + (user.getYear() == 1 ? "st" : 
                                        user.getYear() == 2 ? "nd" : 
                                        user.getYear() == 3 ? "rd" : "th") + " Year",
                        user.getSemester(),
                        user.getAge(),
                        user.getGender(),
                        user.getRole()
                    });
                }
            }
        };

        searchButton.addActionListener(searchListener);
        searchField.addActionListener(searchListener);
        roleFilter.addActionListener(searchListener);

       
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton promoteButton = new JButton("Promote to Admin");
        JButton demoteButton = new JButton("Demote to User");
        JButton removeButton = new JButton("Remove User");
        JButton closeButton = new JButton("Close");

        actionPanel.add(promoteButton);
        actionPanel.add(demoteButton);
        actionPanel.add(removeButton);
        actionPanel.add(closeButton);

       
        promoteButton.addActionListener(e -> {
            int selectedRow = membersTable.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = membersTable.convertRowIndexToModel(selectedRow);
                String username = (String) membersTableModel.getValueAt(modelRow, 1);
                User selectedUser = findUserByUsername(username);
                if (selectedUser != null) {
                    if ("admin".equalsIgnoreCase(selectedUser.getRole())) {
                        JOptionPane.showMessageDialog(membersDialog, "User is already an admin.", "Promotion Failed", JOptionPane.WARNING_MESSAGE);
                    } else {
                        selectedUser.role = "admin";
                        saveUsers();
                        log("User promoted to admin: " + username);
                        searchListener.actionPerformed(null); 
                        JOptionPane.showMessageDialog(membersDialog, "User promoted to admin successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(membersDialog, "Please select a user first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            }
        });

        demoteButton.addActionListener(e -> {
            int selectedRow = membersTable.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = membersTable.convertRowIndexToModel(selectedRow);
                String username = (String) membersTableModel.getValueAt(modelRow, 1);
                User selectedUser = findUserByUsername(username);
                if (selectedUser != null) {
                    if (selectedUser.equals(loggedInUser)) {
                        JOptionPane.showMessageDialog(membersDialog, "You cannot demote yourself.", "Demotion Failed", JOptionPane.WARNING_MESSAGE);
                    } else if (!"admin".equalsIgnoreCase(selectedUser.getRole())) {
                        JOptionPane.showMessageDialog(membersDialog, "User is not an admin.", "Demotion Failed", JOptionPane.WARNING_MESSAGE);
                    } else {
                        selectedUser.role = "user";
                        saveUsers();
                        log("User demoted to user: " + username);
                        searchListener.actionPerformed(null); 
                        JOptionPane.showMessageDialog(membersDialog, "User demoted to regular user successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(membersDialog, "Please select a user first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            }
        });

        removeButton.addActionListener(e -> {
            int selectedRow = membersTable.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = membersTable.convertRowIndexToModel(selectedRow);
                String username = (String) membersTableModel.getValueAt(modelRow, 1);
                User selectedUser = findUserByUsername(username);
                if (selectedUser != null) {
                    if (selectedUser.equals(loggedInUser)) {
                        JOptionPane.showMessageDialog(membersDialog, "You cannot remove yourself.", "Removal Failed", JOptionPane.WARNING_MESSAGE);
                    } else {
                      
                        boolean hasBorrowedBooks = borrowRecords.stream()
                            .anyMatch(r -> r.getUser().equals(selectedUser) && !r.isReturned());
                        if (hasBorrowedBooks) {
                            JOptionPane.showMessageDialog(membersDialog, "Cannot remove user with borrowed books.", "Removal Failed", JOptionPane.WARNING_MESSAGE);
                        } else {
                            int confirm = JOptionPane.showConfirmDialog(membersDialog, 
                                "Are you sure you want to remove this user?\nThis action cannot be undone.", 
                                "Confirm Removal", 
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE);
                            if (confirm == JOptionPane.YES_OPTION) {
                                users.remove(selectedUser);
                                saveUsers();
                                log("User removed: " + username);
                                searchListener.actionPerformed(null);
                                JOptionPane.showMessageDialog(membersDialog, "User removed successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                            }
                        }
                    }
                }
            } else {
                JOptionPane.showMessageDialog(membersDialog, "Please select a user first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            }
        });

        closeButton.addActionListener(e -> membersDialog.dispose());

       
        membersDialog.add(searchPanel, BorderLayout.NORTH);
        membersDialog.add(new JScrollPane(membersTable), BorderLayout.CENTER);
        membersDialog.add(actionPanel, BorderLayout.SOUTH);

        
        membersDialog.setVisible(true);
    }

    private User findUserByUsername(String username) {
        return users.stream()
            .filter(u -> u.getUsername().equals(username))
            .findFirst()
            .orElse(null);
    }

    private Book findBookById(int id) {
        for (Book b : books) {
            if (b.getId() == id)
                return b;
        }
        return null;
    }

    private String calculateCardValue(String title) {
        switch (title) {
            case "Books":
                return String.valueOf(books.size());
            case "Members":
                return String.valueOf(users.size());
            case "Borrow Books":
                return String.valueOf(books.stream().filter(b -> "Available".equalsIgnoreCase(b.getStatus())).count());
            case "Return Books":
                return String.valueOf(borrowRecords.stream()
                    .filter(r -> r.getUser().equals(loggedInUser) && !r.isReturned())
                    .count());
            default:
                return "0";
        }
    }

    
    private void setupSearchField(JTextField field) {
        if (searchTypeCombo != null) {
            DocumentFilter yearFilter = new DocumentFilter() {
                @Override
                public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                    if (!string.matches("\\d+")) {
                        return;
                    }
                    String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                    String resultingText = currentText.substring(0, offset) + string + currentText.substring(offset);
                    
                    if (resultingText.length() <= 4) {
                        try {
                            int year = Integer.parseInt(resultingText);
                            if (resultingText.length() == 4 && (year < 1000 || year > LocalDate.now().getYear())) {
                                return;
                            }
                            super.insertString(fb, offset, string, attr);
                        } catch (NumberFormatException e) {
                            return;
                        }
                    }
                }
                
                @Override
                public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                    if (!text.isEmpty() && !text.matches("\\d+")) {
                        return;
                    }
                    String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                    String resultingText = currentText.substring(0, offset) + text + currentText.substring(offset + length);
                    
                    if (resultingText.length() <= 4) {
                        try {
                            int year = Integer.parseInt(resultingText);
                            if (resultingText.length() == 4 && (year < 1000 || year > LocalDate.now().getYear())) {
                                return;
                            }
                            super.replace(fb, offset, length, text, attrs);
                        } catch (NumberFormatException e) {
                            return;
                        }
                    }
                }
            };
            
            searchTypeCombo.addItemListener(e -> {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    field.setText(""); 
                    AbstractDocument doc = (AbstractDocument) field.getDocument();
                    
                    if ("Year".equals(searchTypeCombo.getSelectedItem())) {
                        doc.setDocumentFilter(yearFilter);
                        field.setColumns(4); 
                    } else {
                        doc.setDocumentFilter(null);
                        field.setColumns(20); 
                    }
                }
            });
        }
    }

    private void setDefaultProfileImage() {
        
        BufferedImage defaultImage = new BufferedImage(PROFILE_IMAGE_SIZE, PROFILE_IMAGE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = defaultImage.createGraphics();
        
      
        g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        
      
        g2d.setColor(new Color(158, 158, 158));
        g2d.fillOval(0, 0, PROFILE_IMAGE_SIZE - 1, PROFILE_IMAGE_SIZE - 1);
        
        
        g2d.setColor(new Color(44, 51, 56));
        int iconSize = PROFILE_IMAGE_SIZE / 2;
        g2d.fillOval(PROFILE_IMAGE_SIZE/4, PROFILE_IMAGE_SIZE/4 - iconSize/4, iconSize, iconSize); // Head
        g2d.fillOval(PROFILE_IMAGE_SIZE/4 - iconSize/4, PROFILE_IMAGE_SIZE/2, iconSize * 3/2, iconSize); // Body
        
        g2d.dispose();
        
        
        BufferedImage mask = new BufferedImage(PROFILE_IMAGE_SIZE, PROFILE_IMAGE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2dMask = mask.createGraphics();
        g2dMask.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        g2dMask.fillOval(0, 0, PROFILE_IMAGE_SIZE - 1, PROFILE_IMAGE_SIZE - 1);
        g2dMask.dispose();
        
        
        BufferedImage circularImage = new BufferedImage(PROFILE_IMAGE_SIZE, PROFILE_IMAGE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2dCircular = circularImage.createGraphics();
        g2dCircular.drawImage(defaultImage, 0, 0, null);
        g2dCircular.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.DST_IN));
        g2dCircular.drawImage(mask, 0, 0, null);
        g2dCircular.dispose();
        
       
        profileImage = new ImageIcon(circularImage);
        profileImageLabel.setIcon(profileImage);
    }
    
    private void loadUserProfilePicture() {
        if (loggedInUser == null || loggedInUser.getProfilePicturePath() == null) {
            setDefaultProfileImage();
            return;
        }

        try {
           
            File profilePicFile = new File(loggedInUser.getProfilePicturePath());
            
            
            if (!profilePicFile.exists()) {
                profilePicFile = new File(PROFILE_PICS_DIR, new File(loggedInUser.getProfilePicturePath()).getName());
            }
            
            if (!profilePicFile.exists()) {
                setDefaultProfileImage();
                return;
            }

            BufferedImage originalImage = ImageIO.read(profilePicFile);
            if (originalImage != null) {
            setProfilePicture(originalImage);
                
               
                loggedInUser.setProfilePicturePath(profilePicFile.getAbsolutePath());
                saveUsers(); 
                
               
                if (profileImageLabel != null) {
                    profileImageLabel.setIcon(profileImage);
                    profileImageLabel.revalidate();
                    profileImageLabel.repaint();
                }
            } else {
                setDefaultProfileImage();
            }
        } catch (IOException ex) {
            setDefaultProfileImage();
            log("Error loading profile picture: " + ex.getMessage());
        }
    }

    private void setProfilePicture(BufferedImage originalImage) {
       
        double scale = Math.min((double) PROFILE_IMAGE_SIZE / originalImage.getWidth(),
                              (double) PROFILE_IMAGE_SIZE / originalImage.getHeight());
        int scaledWidth = (int) (originalImage.getWidth() * scale);
        int scaledHeight = (int) (originalImage.getHeight() * scale);
        
        
        BufferedImage scaledImage = new BufferedImage(PROFILE_IMAGE_SIZE, PROFILE_IMAGE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = scaledImage.createGraphics();
        g2d.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        
      
        int x = (PROFILE_IMAGE_SIZE - scaledWidth) / 2;
        int y = (PROFILE_IMAGE_SIZE - scaledHeight) / 2;
        g2d.drawImage(originalImage, x, y, scaledWidth, scaledHeight, null);
        
       
        BufferedImage mask = new BufferedImage(PROFILE_IMAGE_SIZE, PROFILE_IMAGE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2dMask = mask.createGraphics();
        g2dMask.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        g2dMask.fillOval(0, 0, PROFILE_IMAGE_SIZE - 1, PROFILE_IMAGE_SIZE - 1);
        g2dMask.dispose();
        
      
        g2d.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.DST_IN));
        g2d.drawImage(mask, 0, 0, null);
        g2d.dispose();
        
       
        profileImage = new ImageIcon(scaledImage);
        profileImageLabel.setIcon(profileImage);
    }
    
    private void changeProfilePicture() {
        if (loggedInUser == null) {
            JOptionPane.showMessageDialog(this, "Please log in to change profile picture", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JPopupMenu menu = new JPopupMenu();
        JMenuItem chooseFile = new JMenuItem("Choose from file");
        JMenuItem takePhoto = new JMenuItem("Take photo");
        JMenuItem removePhoto = new JMenuItem("Remove photo");

        chooseFile.addActionListener(e -> chooseProfilePictureFromFile());
        takePhoto.addActionListener(e -> takeProfilePhoto());
        removePhoto.addActionListener(e -> removeProfilePicture());

        menu.add(chooseFile);
        menu.add(takePhoto);
        menu.addSeparator();
        menu.add(removePhoto);

       
        menu.show(profileImageLabel, 0, profileImageLabel.getHeight());
    }

    private void chooseProfilePictureFromFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Image files", "jpg", "jpeg", "png", "gif"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                
                File profilePicsDir = new File(PROFILE_PICS_DIR);
                if (!profilePicsDir.exists()) {
                    profilePicsDir.mkdirs();
                }

               
                BufferedImage originalImage = ImageIO.read(fileChooser.getSelectedFile());
                
               
                String filename = loggedInUser.getUsername() + "_" + System.currentTimeMillis() + ".png";
                File outputFile = new File(profilePicsDir, filename);
                
               
                ImageIO.write(originalImage, "PNG", outputFile);
                
               
                loggedInUser.setProfilePicturePath(outputFile.getAbsolutePath());
                saveUsers(); 
                
                
                setProfilePicture(originalImage);
                
                setStatus("Profile picture updated successfully");
            } catch (IOException ex) {
                setStatus("Error saving profile picture: " + ex.getMessage());
                JOptionPane.showMessageDialog(this, "Error saving image file", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void takeProfilePhoto() {
       
        JDialog webcamDialog = new JDialog(this, "Take Profile Photo", true);
        webcamDialog.setSize(400, 500);
        webcamDialog.setLocationRelativeTo(this);
        webcamDialog.setLayout(new BorderLayout());
        
        
        JLabel placeholderLabel = new JLabel("<html>Webcam functionality requires additional setup.<br>Please use 'Choose from file' option.</html>");
        placeholderLabel.setHorizontalAlignment(SwingConstants.CENTER);
        placeholderLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> webcamDialog.dispose());

        webcamDialog.add(placeholderLabel, BorderLayout.CENTER);
        webcamDialog.add(closeButton, BorderLayout.SOUTH);
        webcamDialog.setVisible(true);
    }

    private void removeProfilePicture() {
        if (loggedInUser == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to remove your profile picture?",
            "Confirm Removal",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
           
            if (loggedInUser.getProfilePicturePath() != null) {
                File oldPicture = new File(loggedInUser.getProfilePicturePath());
                if (!oldPicture.exists()) {
                   
                    oldPicture = new File(PROFILE_PICS_DIR, new File(loggedInUser.getProfilePicturePath()).getName());
                }
                if (oldPicture.exists()) {
                    oldPicture.delete();
                }
            }

          
            loggedInUser.setProfilePicturePath(null);
            saveUsers();

           
            setDefaultProfileImage();
            setStatus("Profile picture removed");
            
           
            profileImageLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            profileImageLabel.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    profileImageLabel.setBorder(BorderFactory.createLineBorder(new Color(70, 77, 82), 2));
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    profileImageLabel.setBorder(null);
                }
            });
        }
    }

    private void refreshSidebar() {
       
        sidebarPanel.removeAll();
        
       
        setupSidebarMenu();
        
       
        sidebarPanel.revalidate();
        sidebarPanel.repaint();
    }

    private class BookCoverRenderer extends DefaultTableCellRenderer {
        private static final int COVER_WIDTH = 70;
        private static final int COVER_HEIGHT = 90;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, "", isSelected, hasFocus, row, column);
            label.setHorizontalAlignment(JLabel.CENTER);
            
            Book book = (Book) value;
            if (book != null) {
                
                if (book.getCoverImagePath() != null && !book.getCoverImagePath().isEmpty()) {
                    try {
                        File coverFile = new File(book.getCoverImagePath());
                        if (coverFile.exists()) {
                            BufferedImage originalImage = javax.imageio.ImageIO.read(coverFile);
                            if (originalImage != null) {
                                Image scaledImage = originalImage.getScaledInstance(COVER_WIDTH, COVER_HEIGHT, Image.SCALE_SMOOTH);
                                label.setIcon(new ImageIcon(scaledImage));
                            } else {
                                setDefaultCover(label, book);
                            }
                        } else {
                            setDefaultCover(label, book);
                        }
                    } catch (IOException e) {
                        setDefaultCover(label, book);
                    }
                } else {
                    setDefaultCover(label, book);
                }
            }
            
            return label;
        }
        
        private void setDefaultCover(JLabel label, Book book) {
           
            BufferedImage defaultCover = new BufferedImage(COVER_WIDTH, COVER_HEIGHT, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = defaultCover.createGraphics();
            
           
            g2d.setColor(new Color(200, 200, 200));
            g2d.fillRect(0, 0, COVER_WIDTH, COVER_HEIGHT);
            
            
            g2d.setColor(Color.GRAY);
            g2d.drawRect(0, 0, COVER_WIDTH - 1, COVER_HEIGHT - 1);
            
            
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 10));
            
          
            String title = book.getTitle();
            FontMetrics fm = g2d.getFontMetrics();
            int lineHeight = fm.getHeight();
            int y = 20;
            
            String[] words = title.split(" ");
            StringBuilder line = new StringBuilder();
            
            for (String word : words) {
                if (fm.stringWidth(line + " " + word) < COVER_WIDTH - 4) {
                    if (line.length() > 0) line.append(" ");
                    line.append(word);
                    } else {
                    g2d.drawString(line.toString(), 2, y);
                    y += lineHeight;
                    line = new StringBuilder(word);
                }
            }
            if (line.length() > 0) {
                g2d.drawString(line.toString(), 2, y);
            }
            
            g2d.dispose();
            label.setIcon(new ImageIcon(defaultCover));
        }
    }
    
    private void uploadBookCover(Book book) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Image files", "jpg", "jpeg", "png", "gif"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
               
                File bookCoversDir = new File(BOOK_COVERS_DIR);
                if (!bookCoversDir.exists()) {
                    bookCoversDir.mkdirs();
                }
                
               
                String filename = "cover_" + book.getId() + "_" + System.currentTimeMillis() + ".png";
                File outputFile = new File(bookCoversDir, filename);
                
               
                BufferedImage originalImage = ImageIO.read(fileChooser.getSelectedFile());
                ImageIO.write(originalImage, "PNG", outputFile);
                
               
                book.setCoverImagePath(outputFile.getAbsolutePath());
                saveBooks();
                
               
                refreshTable();
                
                setStatus("Cover image updated for: " + book.getTitle());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, 
                    "Error saving cover image: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void removeBookCover(Book book) {
        if (book.getCoverImagePath() != null) {
            File coverFile = new File(book.getCoverImagePath());
            if (coverFile.exists()) {
                coverFile.delete();
            }
            book.setCoverImagePath(null);
            saveBooks();
            refreshTable();
            setStatus("Cover image removed for: " + book.getTitle());
        }
    }

    private void loadStatistics() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                
                for (User user : users) {
                    String month = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM yyyy"));
                    int year = LocalDate.now().getYear();
                    
                    monthlyRegistrations.merge(month, 1, Integer::sum);
                    yearlyRegistrations.merge(year, 1, Integer::sum);
                }

              
                for (BorrowRecord record : borrowRecords) {
                    String month = record.getDateBorrowed().format(DateTimeFormatter.ofPattern("MMM yyyy"));
                    int year = record.getDateBorrowed().getYear();
                    
                    monthlyBorrowedBooks.computeIfAbsent(month, k -> new HashMap<>())
                                    .merge(record.getBook(), 1, Integer::sum);
                    yearlyBorrowedBooks.computeIfAbsent(year, k -> new HashMap<>())
                                    .merge(record.getBook(), 1, Integer::sum);
                }
                return null;
            }
        };
        worker.execute();
    }

    
    private void fadeIn(JComponent component, int duration) {
        javax.swing.Timer timer = new javax.swing.Timer(20, null);
        float[] opacity = {0f};
        
        timer.addActionListener(e -> {
            opacity[0] += 0.1f;
            if (opacity[0] >= 1f) {
                opacity[0] = 1f;
                timer.stop();
            }
            component.setOpaque(false);
            component.putClientProperty("Opacity", opacity[0]);
            component.repaint();
        });
        
        timer.start();
    }

    private void fadeOut(JComponent component, int duration, Runnable onComplete) {
        javax.swing.Timer timer = new javax.swing.Timer(20, null);
        float[] opacity = {1f};
        
        timer.addActionListener(e -> {
            opacity[0] -= 0.1f;
            if (opacity[0] <= 0f) {
                opacity[0] = 0f;
                timer.stop();
                if (onComplete != null) {
                    onComplete.run();
                }
            }
            component.setOpaque(false);
            component.putClientProperty("Opacity", opacity[0]);
            component.repaint();
        });
        
        timer.start();
    }

    private class AnimatedDialog extends JDialog {
        public AnimatedDialog(Frame owner, String title, boolean modal) {
            super(owner, title, modal);
            setUndecorated(true);
            setBackground(new Color(0, 0, 0, 0));
            
           
            addWindowListener(new WindowAdapter() {
                @Override
                public void windowOpened(WindowEvent e) {
                    fadeIn((JComponent)getContentPane(), 300);
                }
            });
        }

        @Override
        public void dispose() {
            
            fadeOut((JComponent)getContentPane(), 300, () -> super.dispose());
        }
    }

    
    private class AnimatedCardLayout extends CardLayout {
        @Override
        public void show(Container parent, String name) {
           
            final Component current = findVisibleComponent(parent);
            
          
            final Component next = findNamedComponent(parent, name);
            
            if (current != null && next != null && current != next) {
              
                final javax.swing.Timer timer = new javax.swing.Timer(8, null);
                final int[] progress = {0};
                final int targetX = parent.getWidth();
                
               
                final Point currentPos = current.getLocation();
                final Point nextPos = next.getLocation();
                
                
                next.setLocation(targetX, nextPos.y);
                next.setVisible(true);
                
                timer.addActionListener(e -> {
                    progress[0] += 5;
                    float fraction = Math.min(1f, progress[0] / 100f);
                    
                    
                    current.setLocation((int)(-targetX * fraction), currentPos.y);
                    
                   
                    next.setLocation((int)(targetX * (1 - fraction)), nextPos.y);
                    
                    if (fraction >= 1f) {
                        timer.stop();
                        current.setVisible(false);
                        next.setLocation(nextPos);
                        parent.revalidate();
                    }
                });
                
                timer.start();
            } else {
                super.show(parent, name);
            }
        }
        
        private Component findVisibleComponent(Container parent) {
            for (Component comp : parent.getComponents()) {
                if (comp.isVisible()) {
                    return comp;
                }
            }
            return null;
        }
        
        private Component findNamedComponent(Container parent, String name) {
            for (Component comp : parent.getComponents()) {
                if (comp.getName() != null && comp.getName().equals(name)) {
                    return comp;
                }
            }
            return null;
        }
    }

    private void importBooksFromCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV files", "csv"));
        
        if (fileChooser.showOpenDialog(adminDialog) == JFileChooser.APPROVE_OPTION) {
            try (BufferedReader br = new BufferedReader(new FileReader(fileChooser.getSelectedFile()))) {
                String line;
                boolean isFirstLine = true;
                int successCount = 0;
                int errorCount = 0;
                StringBuilder errorLog = new StringBuilder();
                
                while ((line = br.readLine()) != null) {
                    if (isFirstLine) {
                        isFirstLine = false;
                        continue; 
                    }
                    
                    try {
                        String[] values = line.split(",");
                        if (values.length >= 4) { // Title, Author, Year, Genre
                            String title = values[0].trim();
                            String author = values[1].trim();
                            String year = values[2].trim();
                            String genre = values[3].trim();
                            
                            
                            if (title.isEmpty() || author.isEmpty() || year.isEmpty() || genre.isEmpty()) {
                                errorLog.append("Error: Empty fields in row: ").append(line).append("\n");
                                errorCount++;
                                continue;
                            }
                            
                            try {
                                int yr = Integer.parseInt(year);
                                if (year.length() != 4 || yr < 1000 || yr > LocalDate.now().getYear()) {
                                    errorLog.append("Error: Invalid year in row: ").append(line).append("\n");
                                    errorCount++;
                                    continue;
                                }
                            } catch (NumberFormatException ex) {
                                errorLog.append("Error: Invalid year format in row: ").append(line).append("\n");
                                errorCount++;
                                continue;
                            }
                            
                            boolean isDuplicate = books.stream()
                                .anyMatch(book -> book.getTitle().equalsIgnoreCase(title) && 
                                                book.getAuthor().equalsIgnoreCase(author));
                            
                            if (isDuplicate) {
                                errorLog.append("Error: Duplicate book in row: ").append(line).append("\n");
                                errorCount++;
                                continue;
                            }
                            
                           
                            Book newBook = new Book(nextBookId(), title, author, year, genre);
                            books.add(newBook);
                            successCount++;
                        } else {
                            errorLog.append("Error: Insufficient columns in row: ").append(line).append("\n");
                            errorCount++;
                        }
                    } catch (Exception e) {
                        errorLog.append("Error processing row: ").append(line).append(" - ").append(e.getMessage()).append("\n");
                        errorCount++;
                    }
                }
                
                
                saveBooks();
                refreshAdminBookTable();
                refreshTable();
                updateDashboardStats();
                
              
                StringBuilder resultMessage = new StringBuilder();
                resultMessage.append("Import completed:\n")
                           .append("Successfully imported: ").append(successCount).append(" books\n")
                           .append("Failed to import: ").append(errorCount).append(" books\n\n");
                
                if (errorCount > 0) {
                    resultMessage.append("Error Details:\n").append(errorLog.toString());
                }
                
                JTextArea messageArea = new JTextArea(resultMessage.toString());
                messageArea.setEditable(false);
                messageArea.setRows(10);
                messageArea.setColumns(50);
                
                JScrollPane scrollPane = new JScrollPane(messageArea);
                JOptionPane.showMessageDialog(adminDialog, scrollPane, 
                    "Import Results", 
                    errorCount > 0 ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
                
                log("Admin imported books - Success: " + successCount + ", Errors: " + errorCount);
                setStatus("Books imported - Success: " + successCount + ", Errors: " + errorCount);
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(adminDialog, 
                    "Error reading CSV file: " + e.getMessage(), 
                    "Import Error", 
                    JOptionPane.ERROR_MESSAGE);
                log("Error importing books: " + e.getMessage());
            }
        }
    }

    private void updateSelectedBooksStatus() {
        int[] selectedRows = adminBookTable.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(adminDialog, 
                "Please select at least one book to update.", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

       
        List<Book> booksToUpdate = new ArrayList<>();
        List<Book> borrowedBooks = new ArrayList<>();
        
        for (int row : selectedRows) {
            int modelRow = adminBookTable.convertRowIndexToModel(row);
            Book book = books.get(modelRow);
            
            boolean isBorrowed = borrowRecords.stream()
                .anyMatch(r -> r.getBook().equals(book) && !r.isReturned());
                
            if (isBorrowed) {
                borrowedBooks.add(book);
            } else {
                booksToUpdate.add(book);
            }
        }
        
        if (booksToUpdate.isEmpty()) {
            JOptionPane.showMessageDialog(adminDialog, 
                "Cannot update status: All selected books are currently borrowed.", 
                "Update Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
       
        JDialog statusDialog = new JDialog(adminDialog, "Update Book Status", true);
        statusDialog.setLayout(new BorderLayout(10, 10));
        
        JPanel contentPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
       
        JLabel summaryLabel = new JLabel(String.format(
            "<html>Selected: %d book(s)<br>Available to update: %d<br>Currently borrowed: %d</html>",
            selectedRows.length, booksToUpdate.size(), borrowedBooks.size()));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        contentPanel.add(summaryLabel, gbc);
        
       
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Available", "Under Maintenance", "Reserved"});
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        contentPanel.add(new JLabel("New Status:"), gbc);
        gbc.gridx = 1;
        contentPanel.add(statusCombo, gbc);
        
        if (!borrowedBooks.isEmpty()) {
            JTextArea borrowedList = new JTextArea();
            borrowedList.setEditable(false);
            borrowedList.setBackground(contentPanel.getBackground());
            borrowedList.append("The following books are borrowed and will be skipped:\n");
            for (Book book : borrowedBooks) {
                borrowedList.append("- " + book.getTitle() + "\n");
            }
            JScrollPane scrollPane = new JScrollPane(borrowedList);
            scrollPane.setPreferredSize(new Dimension(300, 100));
            gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
            contentPanel.add(scrollPane, gbc);
        }
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton updateButton = new JButton("Update");
        JButton cancelButton = new JButton("Cancel");
        buttonPanel.add(updateButton);
        buttonPanel.add(cancelButton);
        
        statusDialog.add(contentPanel, BorderLayout.CENTER);
        statusDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        updateButton.addActionListener(e -> {
            String newStatus = (String) statusCombo.getSelectedItem();
            
           
            for (Book book : booksToUpdate) {
                book.setStatus(newStatus);
            }
            
            saveBooks();
            refreshAdminBookTable();
            refreshTable();
            updateDashboardStats();
            
            String message = String.format("Updated %d book(s) successfully.", booksToUpdate.size());
            if (!borrowedBooks.isEmpty()) {
                message += String.format("\n%d book(s) were skipped (currently borrowed).", borrowedBooks.size());
            }
            
            JOptionPane.showMessageDialog(adminDialog, message, 
                "Update Complete", 
                borrowedBooks.isEmpty() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
            
            log("Admin updated status of " + booksToUpdate.size() + " books to: " + newStatus);
            setStatus("Updated status of " + booksToUpdate.size() + " books");
            
            statusDialog.dispose();
        });
        
        cancelButton.addActionListener(e -> statusDialog.dispose());
        
        statusDialog.pack();
        statusDialog.setLocationRelativeTo(adminDialog);
        statusDialog.setVisible(true);
    }

    private void showRecommendedBooksDialog() {
        JDialog dialog = new JDialog(this, "Recommended Books", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(900, 500);
        dialog.setLocationRelativeTo(this);

       
        List<Book> recommendations = books.stream()
            .filter(b -> "Available".equalsIgnoreCase(b.getStatus()))
            .sorted((b1, b2) -> Math.random() > 0.5 ? 1 : -1)
            .limit(3)
            .collect(Collectors.toList());

        if (recommendations.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "No book recommendations available at the moment.", 
                "Recommendations", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

       
        JPanel recommendationsPanel = new JPanel(new GridLayout(1, recommendations.size(), 20, 10));
        recommendationsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        recommendationsPanel.setBackground(Color.WHITE);

        for (Book book : recommendations) {
            JPanel bookPanel = new JPanel();
            bookPanel.setLayout(new BoxLayout(bookPanel, BoxLayout.Y_AXIS));
            bookPanel.setBackground(Color.WHITE);
            bookPanel.setBorder(BorderFactory.createLineBorder(new Color(0, 192, 239), 1));

           
            JLabel coverLabel = new JLabel();
            coverLabel.setPreferredSize(new Dimension(150, 200));
            coverLabel.setMaximumSize(new Dimension(150, 200));
            coverLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            
            if (book.getCoverImagePath() != null && !book.getCoverImagePath().isEmpty()) {
                try {
                    File coverFile = new File(book.getCoverImagePath());
                    if (coverFile.exists()) {
                        BufferedImage originalImage = ImageIO.read(coverFile);
                        if (originalImage != null) {
                            Image scaledImage = originalImage.getScaledInstance(150, 200, Image.SCALE_SMOOTH);
                            coverLabel.setIcon(new ImageIcon(scaledImage));
                        } else {
                            setDefaultBookCover(coverLabel, book);
                        }
                    } else {
                        setDefaultBookCover(coverLabel, book);
                    }
                } catch (IOException ex) {
                    setDefaultBookCover(coverLabel, book);
                }
            } else {
                setDefaultBookCover(coverLabel, book);
            }

          
            JPanel infoPanel = new JPanel();
            infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
            infoPanel.setBackground(Color.WHITE);
            infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            JLabel titleLabel = new JLabel("<html><div style='text-align: center; width: 140px;'>" + book.getTitle() + "</div></html>");
            titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
            titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            JLabel authorLabel = new JLabel("<html><div style='text-align: center; width: 140px;'>by " + book.getAuthor() + "</div></html>");
            authorLabel.setFont(new Font("Arial", Font.ITALIC, 12));
            authorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            JLabel yearLabel = new JLabel(book.getPublicationYear());
            yearLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            yearLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

           
            JButton borrowButton = new JButton("Borrow");
            borrowButton.setBackground(new Color(0, 192, 239));
            borrowButton.setForeground(Color.WHITE);
            borrowButton.setBorderPainted(false);
            borrowButton.setFocusPainted(false);
            borrowButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            borrowButton.addActionListener(e -> {
                if (handleBookIssue(book)) {
                    dialog.dispose();
                }
            });

          
            bookPanel.add(coverLabel);
            bookPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            bookPanel.add(titleLabel);
            bookPanel.add(Box.createRigidArea(new Dimension(0, 5)));
            bookPanel.add(authorLabel);
            bookPanel.add(Box.createRigidArea(new Dimension(0, 5)));
            bookPanel.add(yearLabel);
            bookPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            bookPanel.add(borrowButton);
            bookPanel.add(Box.createRigidArea(new Dimension(0, 10)));

            recommendationsPanel.add(bookPanel);
        }

       
        JLabel noteLabel = new JLabel("Based on available books in our library");
        noteLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        noteLabel.setHorizontalAlignment(SwingConstants.CENTER);
        noteLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        dialog.add(new JScrollPane(recommendationsPanel), BorderLayout.CENTER);
        dialog.add(noteLabel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void setDefaultBookCover(JLabel label, Book book) {
       
        BufferedImage defaultCover = new BufferedImage(150, 200, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = defaultCover.createGraphics();
        

        g2d.setColor(new Color(200, 200, 200));
        g2d.fillRect(0, 0, 150, 200);
        
        
        g2d.setColor(Color.GRAY);
        g2d.drawRect(0, 0, 149, 199);
        
       
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        
        
        String title = book.getTitle();
        FontMetrics fm = g2d.getFontMetrics();
        int lineHeight = fm.getHeight();
        int y = 80;
        
        String[] words = title.split(" ");
        StringBuilder line = new StringBuilder();
        
        for (String word : words) {
            if (fm.stringWidth(line + " " + word) < 140) {
                if (line.length() > 0) line.append(" ");
                line.append(word);
            } else {
                g2d.drawString(line.toString(), 5, y);
                y += lineHeight;
                line = new StringBuilder(word);
            }
        }
        if (line.length() > 0) {
            g2d.drawString(line.toString(), 5, y);
        }
        
        g2d.dispose();
        label.setIcon(new ImageIcon(defaultCover));
    }

    private class ChartPanel extends JPanel {
        private Map<String, Integer> data;
        private String title;
        private String xLabel;
        private String yLabel;
        private boolean isBarChart;
        private Color barColor;
        private int previousHeight = 0;

        public ChartPanel(Map<String, Integer> data, String title, String xLabel, String yLabel, boolean isBarChart, Color barColor) {
            this.data = data;
            this.title = title;
            this.xLabel = xLabel;
            this.yLabel = yLabel;
            this.isBarChart = isBarChart;
            this.barColor = barColor;
            setPreferredSize(new Dimension(400, 300));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padding = 50;
            int width = getWidth() - 2 * padding;
            int height = getHeight() - 2 * padding;

            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            FontMetrics metrics = g2.getFontMetrics();
            int titleWidth = metrics.stringWidth(title);
            g2.drawString(title, (getWidth() - titleWidth) / 2, padding / 2);

            g2.setColor(Color.BLACK);
            g2.drawLine(padding, getHeight() - padding, getWidth() - padding, getHeight() - padding);
            g2.drawLine(padding, padding, padding, getHeight() - padding);

            if (!data.isEmpty()) {
                int maxValue = data.values().stream().mapToInt(Integer::intValue).max().getAsInt();
                double scale = (double) height / (maxValue * 1.1);
                int barWidth = width / (data.size() * 2);
                int x = padding + barWidth;
                
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                metrics = g2.getFontMetrics();

                for (Map.Entry<String, Integer> entry : data.entrySet()) {
                    int value = entry.getValue();
                    int barHeight = (int) (value * scale);

                    g2.setColor(barColor);
                    if (isBarChart) {
                        g2.fillRect(x, getHeight() - padding - barHeight, barWidth, barHeight);
                    } else {
                        g2.fillOval(x - 4, getHeight() - padding - barHeight - 4, 8, 8);
                        if (x > padding + barWidth) {
                            g2.drawLine(x - barWidth * 2, getHeight() - padding - previousHeight,
                                      x, getHeight() - padding - barHeight);
                        }
                    }

                    g2.setColor(Color.BLACK);
                    String label = entry.getKey();
                    int labelWidth = metrics.stringWidth(label);
                    g2.rotate(Math.PI / 4, x + barWidth/2, getHeight() - padding + 5);
                    g2.drawString(label, x + barWidth/2 - labelWidth/2, getHeight() - padding + 15);
                    g2.rotate(-Math.PI / 4, x + barWidth/2, getHeight() - padding + 5);

                    g2.drawString(String.valueOf(value), x + barWidth/2 - metrics.stringWidth(String.valueOf(value))/2,
                                getHeight() - padding - barHeight - 5);

                    x += barWidth * 2;
                    previousHeight = barHeight;
                }
            }
        }
    }


} 