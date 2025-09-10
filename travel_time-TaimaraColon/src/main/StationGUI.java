package main;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * This is the StationGUI class.
 * 
 * @author Taimara Colón
 */
public class StationGUI implements ActionListener {
    private JLabel welcomeLabel;
    private JLabel imageLabel;
    private JFrame frame;
    private JPanel panel;
    private JPanel buttonsPanel;
    private JPanel contentPanel; 
    private JButton button1;
    private JButton button2;
    private JScrollPane scrollPane;
    private JTextField textField;

    private String DEPARTURE_TIMES_TEXT = "Departure and Arrival Times";
    private String GO_BACK_TEXT = "Go back";
    private String TRAIN_ROUTE_TEXT = "Train Routes";
    
    TrainStationManager tsm = new TrainStationManager("stations.csv");
    /**
     * Constructs the Station GUI.
     */
    public StationGUI() {
        frame = new JFrame();
        welcomeLabel = new JLabel("Welcome to Westside Station!", SwingConstants.CENTER);
        panel = new JPanel(new BorderLayout());
        contentPanel = new JPanel(new BorderLayout()); 
        
        ImageIcon icon = new ImageIcon("images/train.png");
        Image img = icon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
        icon = new ImageIcon(img);
        imageLabel = new JLabel(icon);
        contentPanel.add(imageLabel, BorderLayout.CENTER);
        
        button1 = new JButton(DEPARTURE_TIMES_TEXT);
        button2 = new JButton(TRAIN_ROUTE_TEXT);
       
        textField = new JTextField(20);

        button1.addActionListener(this);
        button2.addActionListener(this);

        buttonsPanel = new JPanel();
        buttonsPanel.add(button1);
        buttonsPanel.add(button2);

        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 10, 30));
        panel.add(welcomeLabel, BorderLayout.NORTH);
        panel.add(buttonsPanel, BorderLayout.SOUTH);
        panel.add(contentPanel, BorderLayout.CENTER);

        frame.add(panel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setTitle("Welcome to Westside Station!");
        frame.setSize(600, 400);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
    /**
     * Main method, generates the GUI
     * @param args args
     */
    public static void main(String[] args) {
        new StationGUI();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == button1) {
            if (button1.getText().equals(DEPARTURE_TIMES_TEXT)) {
                showDepartureAndArrivalTimes();
            } else {
                mainMenu();
            }
        }
        if (e.getSource() == button2) {
            showTrainRoute();
        }
    }
    /**
     * Method that shows the departure and arrival times. 
     * It uses an instance of TrainStationManager to access the travel times for each station.
     */
    private void showDepartureAndArrivalTimes() {
    	welcomeLabel.setText("Showing Departure and Arrival Times:");
        button1.setText(GO_BACK_TEXT);
        button2.setVisible(false);
        imageLabel.setVisible(false);
        
        
        String[] firstRow = {"Station", "Departure", "Arrival"};
        Object[][] data = new Object[tsm.getTravelTimes().size()-1][3];

        int i = 0;  
        for (String station : tsm.getTravelTimes().getKeys()) {
            if (!station.equals("Westside")) {  // Check if the station is not "Westside"
                data[i][0] = station; 
                data[i][1] = tsm.getDepartureTime().get(station); // Departure time
                data[i][2] = tsm.getArrivalTime().get(station); // Arrival time
                i++;
            }
        }
        
        JTable table = new JTable(new DefaultTableModel(data, firstRow));
        scrollPane = new JScrollPane(table);
        contentPanel.removeAll();
        contentPanel.add(scrollPane);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    /**
     * Method that helps display the train routes.
     */
    private void showTrainRoute() {
    	welcomeLabel.setText("What station would you like to see the route for?");
        button1.setText(GO_BACK_TEXT);
        button2.setVisible(false);
        imageLabel.setVisible(false);  
        
        JPanel textFieldPanel = new JPanel(new FlowLayout());
        textFieldPanel.add(new JLabel("Enter Station:"));
        textFieldPanel.add(textField);
        
        JLabel messageLabel = new JLabel("");
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        textField.addActionListener(new ActionListener() {
        	
            @Override
            public void actionPerformed(ActionEvent e) {
            	
                String city = textField.getText().toLowerCase(); 
                String caseInsensitiveCity = capitalize(city);
                        
                 
                if(tsm.getTravelTimes().containsKey(caseInsensitiveCity)) {
                	messageLabel.setText("The Train Route for " + caseInsensitiveCity + " is:    " + tsm.traceRoute(caseInsensitiveCity));
                }
                else {
                	messageLabel.setText("Invalid station, please try again.");
                }
                
                textField.setText(""); 
            }
        });
        contentPanel.add(textFieldPanel, BorderLayout.NORTH);
        contentPanel.add(messageLabel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    /**
     * Its the set up main menu. Has both buttons visible to choose what to access.
     */
    private void mainMenu() {
        contentPanel.removeAll();
        welcomeLabel.setText("Welcome to Westside Station!"); 
        button1.setText(DEPARTURE_TIMES_TEXT);
        button2.setText(TRAIN_ROUTE_TEXT);
        button1.setVisible(true);
        button2.setVisible(true);
        
        imageLabel.setVisible(true);
        
        contentPanel.add(imageLabel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    /**
     * Method that makes the input case insensitive. 
     * It capitalizes the first letter before comparing it.
     * @param str city name
     * @return the capitalized city name
     */
    private String capitalize(String str) {
        if(str == null || str.isEmpty()) {
        	return str;
        }
        String[] words = str.split("\\s+");
        String capitalizedResult = "";
        for (String w : words) {
            String firstLetter = w.substring(0, 1).toUpperCase(); 
            String theRest = w.substring(1).toLowerCase();
            capitalizedResult += firstLetter += theRest += " " ;
            
        }
        return capitalizedResult.toString().trim();
    }
}
