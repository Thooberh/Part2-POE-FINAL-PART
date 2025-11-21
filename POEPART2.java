import javax.swing.JOptionPane;
import javax.swing.UIManager;
import javax.swing.JButton;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import java.awt.Component;
import java.util.*;
import java.io.*;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

/**
 *
 * @author RC_Student_Lab
 */
public class POEPART2 {
    private static boolean exit = false;
    private static int totalMessages = 0;
    private static int messageCounter = 0;
    private static final JSONArray messageStorage = new JSONArray();
    private static final List<JSONObject> sentMessages = new ArrayList<>();
    
    public static void main(String[] ARGS) {
        // Set pink color theme for dialog boxes
        setPinkTheme();
        
        // 🔐 Require login before proceeding
        boolean loggedIn = login("administrator", "5678");
        if (!loggedIn) {
            showMessageDialog("Access Denied. Application will now close.", "Error");
            System.exit(0);
        }
        
        while (!exit) {
            String[] options = {
                "1. Send message",
                "2. Show recently stored messages",
                "3. Display the sender and recipient of all sent messages",
                "4. Display the longest sent message", 
                "5. Search Message ID",
                "6. Search for all messages sent to a particular recipient",
                "7. Delete a message using Hash",
                "8. Display report that lists full details of all messages",
                "9. Quit"
            };
            
            int choice = showVerticalOptionDialog(
                "Select an option below:", 
                "Welcome to QuickChat 💬",
                options
            );
            
            switch (choice) {
                case 0: 
                    sendMessage();
                    break;
                case 1: 
                    showRecentlySentMessages();
                    break;
                case 2:
                    displaySenderAndRecipients();
                    break;
                case 3:
                    displayLongestMessage();
                    break;
                case 4:
                    searchMessageID();
                    break;
                case 5:
                    searchRecipient();
                    break;
                case 6:
                    deleteUsingHash();
                    break;
                case 7:
                    reportWithFullDetails();
                    break;
                case 8: // Quit
                    exit = true;
                    saveMessagesToJSON(); // Save before quitting
                    showMessageDialog("Goodbye!", "Farewell");
                    break;
                default: 
                    showMessageDialog("Invalid Option", "Error");
                    break;
            }
        }    
    }
    
    // 🎨 Custom method to set pink theme
    private static void setPinkTheme() {
        try {
            UIManager.put("OptionPane.background", new java.awt.Color(255, 228, 225));
            UIManager.put("Panel.background", new java.awt.Color(255, 228, 225));
            UIManager.put("OptionPane.messageForeground", java.awt.Color.DARK_GRAY);
            UIManager.put("Button.background", new java.awt.Color(255, 182, 193));
            UIManager.put("Button.foreground", java.awt.Color.DARK_GRAY);
        } catch (Exception e) {
            System.out.println("Theme setting failed: " + e.getMessage());
        }
    }

    // 🌸 Custom Vertical Option Dialog with Color Buttons
    private static int showVerticalOptionDialog(String message, String title, String[] options) {
        // Create panel
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new java.awt.Color(255, 228, 225)); // light pink background

        // Add message label
        javax.swing.JLabel msgLabel = new javax.swing.JLabel("<html><b>" + message + "</b></html>");
        msgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        msgLabel.setForeground(java.awt.Color.DARK_GRAY);
        panel.add(msgLabel);
        panel.add(Box.createVerticalStrut(10));

        final int[] result = {-1}; // to store selected option

        // Create buttons vertically
        for (int i = 0; i < options.length; i++) {
            JButton button = new JButton(options[i]);
            button.setBackground(new java.awt.Color(255, 182, 193)); // Light Pink
            button.setForeground(java.awt.Color.DARK_GRAY);
            button.setFocusPainted(false);
            button.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 105, 180), 2));
            button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            button.setMaximumSize(new java.awt.Dimension(260, 35));
            final int choice = i;
            button.addActionListener(e -> {
                result[0] = choice;
                Component comp = (Component) e.getSource();
                javax.swing.SwingUtilities.getWindowAncestor(comp).dispose();
            });
            panel.add(button);
            panel.add(Box.createVerticalStrut(6)); // spacing between buttons
        }

        // Show custom panel in dialog
        JOptionPane.showOptionDialog(
            null,
            panel,
            title,
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.PLAIN_MESSAGE,
            null,
            new Object[]{}, // no default buttons
            null
        );

        return result[0];
    }
    
    // ✨ Show message dialogs
    private static void showMessageDialog(String message, String title) {
        JOptionPane.showMessageDialog(null, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    // ✏️ Input dialog
    private static String showInputDialog(String message) {
        return JOptionPane.showInputDialog(null, message, "QuickChat Input", JOptionPane.QUESTION_MESSAGE);
    }
    
    // 🔐 Login
    static boolean login(String administrator, String password) {
        String username = showInputDialog("Enter Username");
        if (username == null) return false; 
        
        String userPassword = showInputDialog("Enter password");
        if (userPassword == null) return false; 
        
        if ("administrator".equals(username) && "5678".equals(userPassword)) {
            showMessageDialog("Login successful!", "Success");
            return true;
        } else {
            showMessageDialog("Login failed", "Error");
            return false;
        }
    }
    
    // ✉️ Send Message
    static void sendMessage() {
        long messageId = 100000000000L + new Random().nextInt(900000000);
        messageCounter++;
        
        String recipient = showInputDialog("Enter recipient number (+ccxxxxxxxxx):");
        if (recipient == null) return; 
        recipient = checkRecipient(recipient);
        if (recipient == null) return;
        
        String message = showInputDialog("Enter your message (max 250 chars):");
        if (message == null) return;
        
        if (message.length() > 250) {
            showMessageDialog("Please enter a message of less than 250 characters", "Error");
            return;
        }
        
        if (message.trim().isEmpty()) {
            showMessageDialog("Message cannot be empty", "Error");
            return;
        }
        
        // Create hash
        String[] words = message.trim().split("\\s+");
        String firstWord = words.length > 0 ? words[0].toUpperCase() : "";
        String lastWord = words.length > 1 ? words[words.length - 1].toUpperCase() : "";
        String hash = String.format(
            "%02d:%d:%s%s",
            Long.parseLong(Long.toString(messageId).substring(0, 2)),
            messageCounter,
            firstWord,
            lastWord
        );
        
        String[] actions = {"Send", "Disregard", "Store"};
        int action = showVerticalOptionDialog(
            "Choose what to do with this message:", 
            "Message Options", 
            actions
        );
        
        if (action == 1 || action == JOptionPane.CLOSED_OPTION) {
            showMessageDialog("Message disregarded", "Info");
            return;
        }
        
        JSONObject jsonMessage = new JSONObject();
        jsonMessage.put("MessageID", String.valueOf(messageId));
        jsonMessage.put("MessageHash", hash);
        jsonMessage.put("Recipient", recipient);
        jsonMessage.put("Message", message);
        jsonMessage.put("Sender", "administrator");
        
        if (action == 2) {
            messageStorage.add(jsonMessage);
            showMessageDialog("Message stored successfully!", "Success");
            return;
        }
        
        sentMessages.add(jsonMessage);
        totalMessages++;
        
        showMessageDialog(
            "Message Sent!\n\n" +
            "📱 Message ID: " + messageId + "\n" +
            "🔑 Message Hash: " + hash + "\n" +        
            "📞 Recipient: " + recipient + "\n" + 
            "💬 Message: " + message,
            "Message Sent Successfully"
        );                                 
    }
    
    // 💾 Save messages
    static void saveMessagesToJSON() {
        try (FileWriter file = new FileWriter("storedMessages.json")) {
            file.write(messageStorage.toJSONString());
            file.flush();
            System.out.println("Stored messages saved to storedMessages.json");
        } catch (IOException e) {
            showMessageDialog("Error saving messages: " + e.getMessage(), "Error");
        }
    }
    
    private static String checkRecipient(String recipient) {
        if (recipient == null || !recipient.matches("\\+\\d{9,12}")) {
            showMessageDialog("Invalid number. Must include international code and be 9-12 digits (e.g., +27123456789)", "Error");
            return null;
        }
        return recipient;
    }
    
    static void showRecentlySentMessages() {
        if (sentMessages.isEmpty()) {
            showMessageDialog("No messages have been sent.", "Info");
            return;
        }
        
        StringBuilder output = new StringBuilder("📨 Recently Sent Messages:\n\n");
        int count = 0;
        for (int i = sentMessages.size() - 1; i >= 0 && count < 5; i--, count++) {
            JSONObject msg = sentMessages.get(i);
            output.append("🔹 ID: ").append(msg.get("MessageID")).append("\n")
                  .append("📞 Recipient: ").append(msg.get("Recipient")).append("\n")
                  .append("💬 Message: ").append(msg.get("Message")).append("\n")
                  .append("🔑 Hash: ").append(msg.get("MessageHash")).append("\n")
                  .append("───────────────\n");                
        }
        showMessageDialog(output.toString(), "Recent Messages");
    }
    
    static void displaySenderAndRecipients() {
        if (sentMessages.isEmpty()) {
            showMessageDialog("No messages have been sent.", "Info");
            return;
        }
        
        StringBuilder sb = new StringBuilder("👥 Sender and Recipients:\n\n");
        for (JSONObject msg : sentMessages) {
            sb.append("👤 Sender: ").append(msg.get("Sender"))
              .append(" ➡️ 📞 Recipient: ").append(msg.get("Recipient"))
              .append("\n");
        }
        showMessageDialog(sb.toString(), "Sender & Recipients");
    }
    
    static void displayLongestMessage() {
        if (sentMessages.isEmpty()) {
            showMessageDialog("No messages found.", "Info");
            return;
        }
        
        JSONObject longest = sentMessages.get(0);
        for (JSONObject msg : sentMessages) {
            if (msg.get("Message").toString().length() > longest.get("Message").toString().length()) {
                longest = msg;
            }
        }
        
        showMessageDialog(
            "📏 Longest Message:\n\n" +
            "🔹 ID: " + longest.get("MessageID") + "\n" +
            "👤 Sender: " + longest.get("Sender") + "\n" +
            "📞 Recipient: " + longest.get("Recipient") + "\n" +
            "💬 Message: " + longest.get("Message") + "\n" +
            "📊 Length: " + longest.get("Message").toString().length() + " characters",
            "Longest Message"
        );
    }
    
    static void searchMessageID() {
        String input = showInputDialog("Enter Message ID to search:");
        if (input == null || input.trim().isEmpty()) return;
        
        for (JSONObject msg : sentMessages) {
            if (msg.get("MessageID").toString().equals(input.trim())) {
                showMessageDialog(
                    "✅ Found Message:\n\n" +
                    "🔹 ID: " + msg.get("MessageID") + "\n" +
                    "📞 Recipient: " + msg.get("Recipient") + "\n" +
                    "🔑 Hash: " + msg.get("MessageHash") + "\n" +
                    "💬 Message: " + msg.get("Message"),
                    "Message Found"
                );
                return;
            }
        }
        showMessageDialog("Message ID not found", "Not Found");
    }
    
    static void searchRecipient() {
        String input = showInputDialog("Enter recipient number to search:");
        if (input == null || input.trim().isEmpty()) return;
        
        StringBuilder sb = new StringBuilder("📱 Messages for " + input + ":\n\n");
        boolean found = false;
        
        for (JSONObject msg : sentMessages) {
            if (msg.get("Recipient").toString().equals(input.trim())) {
                found = true;
                sb.append("🔹 ID: ").append(msg.get("MessageID")).append("\n")
                  .append("💬 Message: ").append(msg.get("Message")).append("\n")
                  .append("🔑 Hash: ").append(msg.get("MessageHash")).append("\n")
                  .append("───────────────\n");
            }
        }
        showMessageDialog(found ? sb.toString() : "No messages found for recipient.", 
                         found ? "Messages Found" : "No Messages");
    }
    
    static void deleteUsingHash() {
        String hashInput = showInputDialog("Enter Message Hash to delete:");
        if (hashInput == null || hashInput.trim().isEmpty()) return;
        
        Iterator<JSONObject> iterator = sentMessages.iterator();
        while (iterator.hasNext()) {
            JSONObject msg = iterator.next();
            if (msg.get("MessageHash").toString().equals(hashInput.trim())) {
                iterator.remove();
                totalMessages--;
                showMessageDialog("Message deleted successfully.", "Success");
                return;
            }
        }
        showMessageDialog("Message with specified hash not found.", "Not Found");
    }
    
    static void reportWithFullDetails() {
        if (sentMessages.isEmpty()) {
            showMessageDialog("No messages to display.", "Info");
            return;
        }
        
        StringBuilder sb = new StringBuilder("📊 Full Messages Report:\n\n");
        sb.append("📈 Total Messages: ").append(totalMessages).append("\n\n");
        
        for (JSONObject msg : sentMessages) {
            sb.append("🔹 ID: ").append(msg.get("MessageID")).append("\n")
              .append("🔑 Hash: ").append(msg.get("MessageHash")).append("\n")
              .append("👤 Sender: ").append(msg.get("Sender")).append("\n")
              .append("📞 Recipient: ").append(msg.get("Recipient")).append("\n")
              .append("💬 Message: ").append(msg.get("Message")).append("\n")
              .append("───────────────\n");
        }
        
        showMessageDialog(sb.toString(), "Full Report");
    }
}
