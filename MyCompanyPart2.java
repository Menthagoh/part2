/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.mycompanypart2;

import java.util.Scanner;
import java.util.regex.Pattern;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

/**
 *
 * @author Student
 */
public class MyCompanyPart2 {
    
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int userChoice;
        boolean programOn = true;
        
        System.out.println("========================================");
        System.out.println("          WELCOME TO QUICKCHAT          ");
        System.out.println("========================================");
        
        while (programOn) {
            System.out.println("\n------------- MAIN MENU -------------");
            System.out.println("|  1. Register New Account          |");
            System.out.println("|  2. Login                         |");
            System.out.println("|  3. Exit                          |");
            System.out.println("-------------------------------------");
            System.out.print("Enter your choice: ");
            
            while (!input.hasNextInt()) {
                System.out.print("Please enter 1, 2, or 3: ");
                input.next();
            }
            userChoice = input.nextInt();
            input.nextLine();
            
            if (userChoice == 1) {
                doRegistration(input);
            } else if (userChoice == 2) {
                doLogin(input);
            } else if (userChoice == 3) {
                System.out.println("\nThanks for using QuickChat. Goodbye!");
                programOn = false;
            } else {
                System.out.println("Invalid choice. Try again.");
            }
        }
        input.close();
    }
    
    // handles user registration
    private static void doRegistration(Scanner input) {
        System.out.println("\n----------- REGISTRATION -----------");
        
        System.out.print("Enter First Name: ");
        String firstName = input.nextLine();
        
        System.out.print("Enter Last Name: ");
        String lastName = input.nextLine();
        
        System.out.print("Create Username (must contain _ and max 5 characters): ");
        String userName = input.nextLine();
        
        System.out.print("Create Password (8+ chars, 1 capital, 1 number, 1 special): ");
        String passWord = input.nextLine();
        
        System.out.print("Enter Cell Number (SA format +27 then 9 digits): ");
        String cellNum = input.nextLine();
        
        String message = UserManager.registerUser(userName, passWord, firstName, lastName, cellNum);
        System.out.println("\n" + message);
    }
    
    // handles user login
    private static void doLogin(Scanner input) {
        System.out.println("\n----------- LOGIN -----------");
        System.out.print("Username: ");
        String userName = input.nextLine();
        System.out.print("Password: ");
        String passWord = input.nextLine();
        
        String loginMsg = UserManager.getLoginMessage(userName, passWord);
        System.out.println(loginMsg);
        
        if (UserManager.checkUserLogin(userName, passWord)) {
            System.out.println("\nYou have successfully logged in!");
            System.out.println("Welcome to QuickChat.");
            startMessaging(input);
        }
    }
    
    // main messaging system
    private static void startMessaging(Scanner input) {
        System.out.print("\nHow many messages would you like to send? ");
        int totalMsgs;
        try {
            totalMsgs = Integer.parseInt(input.nextLine());
            if (totalMsgs <= 0) {
                System.out.println("Please enter a positive number.");
                return;
            }
        } catch (Exception e) {
            System.out.println("Invalid input. Returning to menu.");
            return;
        }
        
        boolean messaging = true;
        int messagesDone = 0;
        
        while (messaging) {
            System.out.println("\n----------- QUICKCHAT MENU -----------");
            System.out.println("|  1. Send Messages                  |");
            System.out.println("|  2. Show recently sent messages    |");
            System.out.println("|  3. Quit                           |");
            System.out.println("--------------------------------------");
            System.out.print("Choose option: ");
            String choice = input.nextLine();
            
            if (choice.equals("1")) {
                messagesDone = sendAllMessages(input, totalMsgs, messagesDone);
                if (messagesDone >= totalMsgs) {
                    System.out.println("\nYou have completed all " + totalMsgs + " messages!");
                    messaging = false;
                }
            } else if (choice.equals("2")) {
                System.out.println("Coming Soon.");
            } else if (choice.equals("3")) {
                System.out.println("\n-------- SESSION SUMMARY --------");
                System.out.println(MessageStorage.displayAllMessages());
                System.out.println("Total messages sent: " + MessageStorage.getTotalSent());
                System.out.println("\nExiting QuickChat...");
                messaging = false;
            } else {
                System.out.println("Please enter 1, 2, or 3.");
            }
        }
    }
    
    // sends messages in a loop
    private static int sendAllMessages(Scanner input, int needed, int alreadyDone) {
        int remaining = needed - alreadyDone;
        System.out.println("\nYou need to send " + remaining + " more message(s).");
        
        int sentCount = 0;
        
        while (sentCount < remaining) {
            sentCount++;
            int currentNum = alreadyDone + sentCount;
            System.out.println("\n========== MESSAGE " + currentNum + " of " + needed + " ==========");
            
            // create message object
            Message newMsg = new Message(currentNum, input);
            
            // get recipient number - keep asking til valid
            String recipientNum;
            while (true) {
                System.out.print("Enter recipient cell number (+27831234567): ");
                recipientNum = input.nextLine();
                String validation = newMsg.checkRecipientNumber(recipientNum);
                System.out.println(validation);
                if (validation.equals("Cell phone number successfully captured.")) {
                    break;
                }
            }
            newMsg.setRecipient(recipientNum);
            
            // get message text - check length
            String msgText;
            while (true) {
                System.out.print("Enter your message (max 250 characters): ");
                msgText = input.nextLine();
                if (msgText.length() > 250) {
                    int tooLong = msgText.length() - 250;
                    System.out.println("Message exceeds 250 characters by " + tooLong + "; please reduce the size.");
                } else if (msgText.trim().isEmpty()) {
                    System.out.println("Message cannot be empty.");
                } else {
                    System.out.println("Message ready to send.");
                    break;
                }
            }
            newMsg.setMessageText(msgText);
            
            // generate hash
            String msgHash = newMsg.createHash();
            
            // display message details
            System.out.println("\n--- MESSAGE DETAILS ---");
            System.out.println("Message ID generated: " + newMsg.getMessageID());
            System.out.println("Message Hash: " + msgHash);
            System.out.println("Recipient: " + newMsg.getRecipient());
            System.out.println("Message: " + newMsg.getMessageText());
            
            // ask what to do with message
            String action = newMsg.handleMessageAction();
            System.out.println("\n" + action);
        }
        
        System.out.println("\nSent " + sentCount + " message(s) this round!");
        return alreadyDone + sentCount;
    }
}

// ==================== USER MANAGEMENT CLASS ====================

class UserManager {
    private static String storedUsername = "";
    private static String storedPassword = "";
    private static String storedFirstName = "";
    private static String storedLastName = "";
    private static String storedCell = "";
    private static boolean userRegistered = false;
    
    // check username format
    public static boolean isValidUsername(String username) {
        if (username == null || username.length() == 0) {
            return false;
        }
        // needs underscore and max 5 chars
        if (username.contains("_") && username.length() <= 5) {
            return true;
        }
        return false;
    }
    
    // check password strength
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        boolean hasCapital = false;
        boolean hasNumber = false;
        boolean hasSpecial = false;
        
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (c >= 'A' && c <= 'Z') {
                hasCapital = true;
            } else if (c >= '0' && c <= '9') {
                hasNumber = true;
            } else if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9'))) {
                hasSpecial = true;
            }
        }
        
        if (hasCapital && hasNumber && hasSpecial) {
            return true;
        }
        return false;
    }
    
    // check cell number format
    public static boolean isValidCellNumber(String cell) {
        if (cell == null) {
            return false;
        }
        // must start with +27 and have exactly 9 digits after
        return Pattern.matches("^\\+27[0-9]{9}$", cell);
    }
    
    // register new user
    public static String registerUser(String user, String pass, String first, String last, String cell) {
        if (!isValidUsername(user)) {
            return "Registration Failed! Username must contain _ and be max 5 characters.";
        }
        if (!isValidPassword(pass)) {
            return "Registration Failed! Password needs 8+ chars, 1 capital, 1 number, 1 special character.";
        }
        if (!isValidCellNumber(cell)) {
            return "Registration Failed! Cell number must start with +27 and have 9 digits.";
        }
        
        storedUsername = user;
        storedPassword = pass;
        storedFirstName = first;
        storedLastName = last;
        storedCell = cell;
        userRegistered = true;
        
        return "Registration Successful! Welcome " + first + " " + last + "!";
    }
    
    // check login credentials
    public static boolean checkUserLogin(String user, String pass) {
        if (!userRegistered) {
            return false;
        }
        if (storedUsername.equals(user) && storedPassword.equals(pass)) {
            return true;
        }
        return false;
    }
    
    // get login message
    public static String getLoginMessage(String user, String pass) {
        if (checkUserLogin(user, pass)) {
            return "Welcome " + storedFirstName + " " + storedLastName + ", it is great to see you again.";
        } else {
            return "Username or password incorrect, please try again.";
        }
    }
}

// ==================== MESSAGE STORAGE CLASS ====================

class MessageStorage {
    private static ArrayList<String> allMessages = new ArrayList<>();
    private static int totalSentMessages = 0;
    
    public static void addMessage(String id, String hash, String recip, String text) {
        totalSentMessages++;
        String msgEntry = "[" + totalSentMessages + "] ID: " + id + " | Hash: " + hash + " | To: " + recip + " | Msg: " + text;
        allMessages.add(msgEntry);
    }
    
    public static String displayAllMessages() {
        if (allMessages.isEmpty()) {
            return "No messages were sent this session.";
        }
        String result = "\n===== ALL SENT MESSAGES =====\n";
        for (int i = 0; i < allMessages.size(); i++) {
            result = result + allMessages.get(i) + "\n";
        }
        return result;
    }
    
    public static int getTotalSent() {
        return totalSentMessages;
    }
}

// ==================== MESSAGE CLASS ====================

class Message {
    private String messageId;
    private int messageNumber;
    private String recipientCell;
    private String messageContent;
    private String messageHash;
    private Scanner scannerInput;
    
    // constructor
    public Message(int num, Scanner scan) {
        messageNumber = num;
        scannerInput = scan;
        messageId = generateMessageId();
    }
    
    // generate random 10-digit ID
    private String generateMessageId() {
        long randomNum = (long)(Math.random() * 9000000000L) + 1000000000L;
        return String.valueOf(randomNum);
    }
    
    // check if message ID is valid (not more than 10 chars)
    public boolean checkMessageId() {
        if (messageId.length() <= 10) {
            return true;
        }
        return false;
    }
    
    // validate recipient cell number
    public String checkRecipientNumber(String cell) {
        if (cell == null || cell.length() == 0) {
            return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
        }
        if (!cell.startsWith("+")) {
            return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
        }
        if (cell.length() > 12) {
            return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
        }
        return "Cell phone number successfully captured.";
    }
    
    // create message hash
    public String createHash() {
        // get first 2 chars of ID
        String firstTwo = messageId.substring(0, 2);
        
        // split message into words
        String[] wordArray = messageContent.trim().split("\\s+");
        String firstWord = wordArray[0];
        String lastWord;
        
        if (wordArray.length > 1) {
            lastWord = wordArray[wordArray.length - 1];
        } else {
            lastWord = wordArray[0];
        }
        
        // combine and make uppercase
        messageHash = (firstTwo + ":" + messageNumber + ":" + firstWord + lastWord).toUpperCase();
        return messageHash;
    }
    
    // handle user's choice for message
    public String handleMessageAction() {
        System.out.println("\nWhat would you like to do?");
        System.out.println("1) Send Message");
        System.out.println("2) Disregard Message");
        System.out.println("3) Store Message to send later");
        System.out.print("Enter your choice: ");
        
        String userChoice = scannerInput.nextLine();
        
        if (userChoice.equals("1")) {
            MessageStorage.addMessage(messageId, messageHash, recipientCell, messageContent);
            return "Message successfully sent.";
        } else if (userChoice.equals("2")) {
            return "Press 0 to delete the message.";
        } else if (userChoice.equals("3")) {
            storeMessageToFile();
            return "Message successfully stored.";
        } else {
            return "Invalid choice. Message not processed.";
        }
    }
    
    // store message to JSON file
    private void storeMessageToFile() {
        String jsonFormat = "{\n";
        jsonFormat = jsonFormat + "  \"messageID\": \"" + messageId + "\",\n";
        jsonFormat = jsonFormat + "  \"messageNumber\": " + messageNumber + ",\n";
        jsonFormat = jsonFormat + "  \"recipient\": \"" + recipientCell + "\",\n";
        jsonFormat = jsonFormat + "  \"message\": \"" + messageContent + "\",\n";
        jsonFormat = jsonFormat + "  \"hash\": \"" + messageHash + "\"\n";
        jsonFormat = jsonFormat + "},\n";
        
        try (FileWriter fileWriter = new FileWriter("stored_messages.json", true)) {
            fileWriter.write(jsonFormat);
            System.out.println("Message saved to stored_messages.json");
        } catch (IOException error) {
            System.out.println("Error saving message: " + error.getMessage());
        }
    }
    
    // setters
    public void setRecipient(String recip) {
        recipientCell = recip;
    }
    
    public void setMessageText(String text) {
        messageContent = text;
    }
    
    // getters
    public String getMessageID() {
        return messageId;
    }
    
    public String getRecipient() {
        return recipientCell;
    }
    
    public String getMessageText() {
        return messageContent;
    }
    
    public String getMessageHash() {
        return messageHash;
    }
}