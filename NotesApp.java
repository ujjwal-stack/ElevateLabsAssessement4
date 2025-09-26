import java.util.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * NotesApp - A comprehensive text-based notes manager
 * Features: Create, Read, Update, Delete, Search, and Backup notes
 * Author: [Your Name]
 * Date: September 2024
 */
public class NotesApp {
    private static final String NOTES_DIRECTORY = "notes/";
    private static final String BACKUP_DIRECTORY = "backups/";
    private static final String FILE_EXTENSION = ".txt";
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        NotesApp app = new NotesApp();
        app.initializeDirectories();
        app.displayWelcome();
        app.runApplication();
    }
    
    /**
     * Initialize required directories
     */
    private void initializeDirectories() {
        createDirectory(NOTES_DIRECTORY);
        createDirectory(BACKUP_DIRECTORY);
    }
    
    /**
     * Create directory if it doesn't exist
     */
    private void createDirectory(String dirPath) {
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
    
    /**
     * Display welcome message and app info
     */
    private void displayWelcome() {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║                NOTES MANAGER v2.0                ║");
        System.out.println("║         Professional File I/O Application        ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        System.out.println();
    }
    
    /**
     * Main application loop
     */
    private void runApplication() {
        boolean running = true;
        
        while (running) {
            displayMenu();
            int choice = getValidChoice(1, 9);
            
            switch (choice) {
                case 1:
                    createNote();
                    break;
                case 2:
                    viewAllNotes();
                    break;
                case 3:
                    readSpecificNote();
                    break;
                case 4:
                    updateNote();
                    break;
                case 5:
                    deleteNote();
                    break;
                case 6:
                    searchNotes();
                    break;
                case 7:
                    backupNotes();
                    break;
                case 8:
                    displayStatistics();
                    break;
                case 9:
                    running = false;
                    displayGoodbye();
                    break;
            }
            
            if (running) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
                clearScreen();
            }
        }
    }
    
    /**
     * Display main menu
     */
    private void displayMenu() {
        System.out.println("┌─────────────── MAIN MENU ───────────────┐");
        System.out.println("│ 1. Create New Note                      │");
        System.out.println("│ 2. View All Notes                       │");
        System.out.println("│ 3. Read Specific Note                   │");
        System.out.println("│ 4. Update Note                          │");
        System.out.println("│ 5. Delete Note                          │");
        System.out.println("│ 6. Search Notes                         │");
        System.out.println("│ 7. Backup All Notes                     │");
        System.out.println("│ 8. View Statistics                      │");
        System.out.println("│ 9. Exit Application                     │");
        System.out.println("└─────────────────────────────────────────┘");
        System.out.print("Enter your choice (1-9): ");
    }
    
    /**
     * Get valid menu choice with input validation
     */
    private int getValidChoice(int min, int max) {
        while (true) {
            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                if (choice >= min && choice <= max) {
                    return choice;
                }
                System.out.print("Invalid choice. Please enter a number between " + min + " and " + max + ": ");
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a valid number: ");
            }
        }
    }

    private static String repeat(String str, int count) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < count; i++) {
        sb.append(str);
    }
    return sb.toString();
}
    
    /**
     * Create a new note with metadata
     */
    private void createNote() {
        System.out.println("\n═══ CREATE NEW NOTE ═══");
        
        System.out.print("Enter note title: ");
        String title = scanner.nextLine().trim();
        
        if (title.isEmpty()) {
            System.out.println("Title cannot be empty!");
            return;
        }
        
        // Sanitize filename
        String filename = sanitizeFilename(title);
        String filepath = NOTES_DIRECTORY + filename + FILE_EXTENSION;
        
        // Check if file already exists
        if (new File(filepath).exists()) {
            System.out.print("Note with this title already exists. Overwrite? (y/n): ");
            String confirm = scanner.nextLine().trim().toLowerCase();
            if (!confirm.equals("y") && !confirm.equals("yes")) {
                System.out.println("Note creation cancelled.");
                return;
            }
        }
        
        System.out.println("Enter note content (type 'END' on a new line to finish):");
        StringBuilder content = new StringBuilder();
        String line;
        
        while (!(line = scanner.nextLine()).equals("END")) {
            content.append(line).append("\n");
        }
        
        // Create note with metadata
        try (FileWriter writer = new FileWriter(filepath)) {
            writer.write("TITLE: " + title + "\n");
            writer.write("CREATED: " + getCurrentDateTime() + "\n");
            writer.write("LAST_MODIFIED: " + getCurrentDateTime() + "\n");
            writer.write(repeat("-",50) + "\n");
            writer.write(content.toString());
            
            System.out.println("Note '" + title + "' created successfully!");
        } catch (IOException e) {
            System.out.println("Error creating note: " + e.getMessage());
        }
    }
    
    /**
     * View all available notes
     */
    private void viewAllNotes() {
        System.out.println("\n═══ ALL NOTES ═══");
        
        File notesDir = new File(NOTES_DIRECTORY);
        File[] noteFiles = notesDir.listFiles((dir, name) -> name.endsWith(FILE_EXTENSION));
        
        if (noteFiles == null || noteFiles.length == 0) {
            System.out.println("No notes found. Create your first note!");
            return;
        }
        
        System.out.println("Found " + noteFiles.length + " note(s):\n");
        
        for (int i = 0; i < noteFiles.length; i++) {
            try (BufferedReader reader = new BufferedReader(new FileReader(noteFiles[i]))) {
                String titleLine = reader.readLine();
                String createdLine = reader.readLine();
              //  String modifiedLine = reader.readLine();
                
                if (titleLine != null && titleLine.startsWith("TITLE: ")) {
                    String title = titleLine.substring(7);
                    String created = createdLine != null ? createdLine.substring(9) : "Unknown";
                    
                    System.out.printf("%d. %s\n", (i + 1), title);
                    System.out.printf("   Created: %s\n", created);
                    System.out.printf("   File: %s\n\n", noteFiles[i].getName());
                }
            } catch (IOException e) {
                System.out.println("Error reading note: " + noteFiles[i].getName());
            }
        }
    }
    
    /**
     * Read a specific note
     */
    private void readSpecificNote() {
        System.out.println("\n═══ READ NOTE ═══");
        
        File[] noteFiles = getNoteFiles();
        if (noteFiles.length == 0) {
            System.out.println("No notes available to read.");
            return;
        }
        
        displayNotesList(noteFiles);
        
        System.out.print("Enter note number to read (1-" + noteFiles.length + "): ");
        int choice = getValidChoice(1, noteFiles.length);
        
        File selectedFile = noteFiles[choice - 1];
        
        try (BufferedReader reader = new BufferedReader(new FileReader(selectedFile))) {
            System.out.println("\n" + repeat("=",60));
            
            String line;
            boolean isContent = false;
            
            while ((line = reader.readLine()) != null) {
                if (line.equals(repeat("-",50))) {
                    isContent = true;
                    System.out.println(repeat("=",60));
                    continue;
                }
                
                if (isContent) {
                    System.out.println(line);
                } else {
                    System.out.println("note : " + line);
                }
            }
            
            System.out.println(repeat("=",60));
        } catch (IOException e) {
            System.out.println("Error reading note: " + e.getMessage());
        }
    }
    
    /**
     * Update an existing note
     */
    private void updateNote() {
        System.out.println("\n═══ UPDATE NOTE ═══");
        
        File[] noteFiles = getNoteFiles();
        if (noteFiles.length == 0) {
            System.out.println("No notes available to update.");
            return;
        }
        
        displayNotesList(noteFiles);
        
        System.out.print("Enter note number to update (1-" + noteFiles.length + "): ");
        int choice = getValidChoice(1, noteFiles.length);
        
        File selectedFile = noteFiles[choice - 1];
        
        // Read existing note
        String title = "";
        String created = "";
        StringBuilder existingContent = new StringBuilder();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(selectedFile))) {
            String line;
            boolean isContent = false;
            
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("TITLE: ")) {
                    title = line.substring(7);
                } else if (line.startsWith("CREATED: ")) {
                    created = line.substring(9);
                } else if (line.equals(repeat("-",50))) {
                    isContent = true;
                } else if (isContent) {
                    existingContent.append(line).append("\n");
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading note: " + e.getMessage());
            return;
        }
        
        System.out.println("\nCurrent content:");
        System.out.println(repeat("-",40));
        System.out.print(existingContent.toString());
        System.out.println(repeat("-",40));
        
        System.out.println("Enter new content (type 'END' on a new line to finish):");
        StringBuilder newContent = new StringBuilder();
        String line;
        
        while (!(line = scanner.nextLine()).equals("END")) {
            newContent.append(line).append("\n");
        }
        
        // Write updated note
        try (FileWriter writer = new FileWriter(selectedFile)) {
            writer.write("TITLE: " + title + "\n");
            writer.write("CREATED: " + created + "\n");
            writer.write("LAST_MODIFIED: " + getCurrentDateTime() + "\n");
            writer.write(repeat("-",50) + "\n");
            writer.write(newContent.toString());
            
            System.out.println("Note updated successfully!");
        } catch (IOException e) {
            System.out.println("Error updating note: " + e.getMessage());
        }
    }
    
    /**
     * Delete a note with confirmation
     */
    private void deleteNote() {
        System.out.println("\n═══ DELETE NOTE ═══");
        
        File[] noteFiles = getNoteFiles();
        if (noteFiles.length == 0) {
            System.out.println("No notes available to delete.");
            return;
        }
        
        displayNotesList(noteFiles);
        
        System.out.print("Enter note number to delete (1-" + noteFiles.length + "): ");
        int choice = getValidChoice(1, noteFiles.length);
        
        File selectedFile = noteFiles[choice - 1];
        
        System.out.print("Are you sure you want to delete '" + 
                        extractTitleFromFile(selectedFile) + "'? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if (confirm.equals("y") || confirm.equals("yes")) {
            if (selectedFile.delete()) {
                System.out.println("Note deleted successfully!");
            } else {
                System.out.println("Failed to delete note.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }
    
    /**
     * Search notes by keyword
     */
    private void searchNotes() {
        System.out.println("\n═══ SEARCH NOTES ═══");
        
        System.out.print("Enter search keyword: ");
        String keyword = scanner.nextLine().trim().toLowerCase();
        
        if (keyword.isEmpty()) {
            System.out.println("Search keyword cannot be empty!");
            return;
        }
        
        File[] noteFiles = getNoteFiles();
        if (noteFiles.length == 0) {
            System.out.println("No notes available to search.");
            return;
        }
        
        System.out.println("\nSearch results for '" + keyword + "':");
        System.out.println(repeat("=",50));
        
        int foundCount = 0;
        
        for (File noteFile : noteFiles) {
            try (BufferedReader reader = new BufferedReader(new FileReader(noteFile))) {
                String title = "";
                StringBuilder content = new StringBuilder();
                String line;
                boolean isContent = false;
                
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("TITLE: ")) {
                        title = line.substring(7);
                    } else if (line.equals(repeat("-",50))) {
                        isContent = true;
                    } else if (isContent) {
                        content.append(line).append("\n");
                    }
                }
                
                // Check if keyword exists in title or content
                if (title.toLowerCase().contains(keyword) || 
                    content.toString().toLowerCase().contains(keyword)) {
                    foundCount++;
                    System.out.println("note : " + title);
                    System.out.println("   File: " + noteFile.getName());
                    
                    // Show snippet with keyword highlighted
                    String[] lines = content.toString().split("\n");
                    for (String contentLine : lines) {
                        if (contentLine.toLowerCase().contains(keyword)) {
                            System.out.println("   Preview: " + contentLine.trim());
                            break;
                        }
                    }
                    System.out.println();
                }
            } catch (IOException e) {
                System.out.println("Error searching in: " + noteFile.getName());
            }
        }
        
        if (foundCount == 0) {
            System.out.println("No notes found containing '" + keyword + "'.");
        } else {
            System.out.println("Found " + foundCount + " note(s) containing '" + keyword + "'.");
        }
    }
    
    /**
     * Backup all notes to backup directory
     */
    private void backupNotes() {
        System.out.println("\n═══ BACKUP NOTES ═══");
        
        File[] noteFiles = getNoteFiles();
        if (noteFiles.length == 0) {
            System.out.println("No notes available to backup.");
            return;
        }
        
        String backupFolder = BACKUP_DIRECTORY + "backup_" + 
                            getCurrentDateTime().replace(":", "-").replace(" ", "_") + "/";
        createDirectory(backupFolder);
        
        int successCount = 0;
        
        for (File noteFile : noteFiles) {
            try (BufferedReader reader = new BufferedReader(new FileReader(noteFile));
                 FileWriter writer = new FileWriter(backupFolder + noteFile.getName())) {
                
                String line;
                while ((line = reader.readLine()) != null) {
                    writer.write(line + "\n");
                }
                successCount++;
                
            } catch (IOException e) {
                System.out.println("Failed to backup: " + noteFile.getName());
            }
        }
        
        System.out.println("Backup completed!");
        System.out.println("Backed up " + successCount + "/" + noteFiles.length + " notes");
        System.out.println("Backup location: " + backupFolder);
    }
    
    /**
     * Display application statistics
     */
    private void displayStatistics() {
        System.out.println("\n═══ STATISTICS ═══");
        
        File[] noteFiles = getNoteFiles();
        File notesDir = new File(NOTES_DIRECTORY);
        File backupDir = new File(BACKUP_DIRECTORY);
        
        long totalSize = 0;
        int totalLines = 0;
        int totalWords = 0;
        
        for (File noteFile : noteFiles) {
            totalSize += noteFile.length();
            
            try (BufferedReader reader = new BufferedReader(new FileReader(noteFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    totalLines++;
                    totalWords += line.split("\\s+").length;
                }
            } catch (IOException e) {
                // Skip this file
            }
        }
        
        System.out.println("Notes Statistics:");
        System.out.println("   Total Notes: " + noteFiles.length);
        System.out.println("   Total Size: " + formatFileSize(totalSize));
        System.out.println("   Total Lines: " + totalLines);
        System.out.println("   Total Words: " + totalWords);
        System.out.println("   Storage Used: " + formatFileSize(getFolderSize(notesDir)));
        
        File[] backupFolders = backupDir.listFiles(File::isDirectory);
        int backupCount = (backupFolders != null) ? backupFolders.length : 0;
        System.out.println("   Backup Folders: " + backupCount);
        System.out.println("   Backup Storage: " + formatFileSize(getFolderSize(backupDir)));
    }
    
    // ============ UTILITY METHODS ============
    
    private File[] getNoteFiles() {
        File notesDir = new File(NOTES_DIRECTORY);
        File[] files = notesDir.listFiles((dir, name) -> name.endsWith(FILE_EXTENSION));
        return files != null ? files : new File[0];
    }
    
    private void displayNotesList(File[] noteFiles) {
        System.out.println("Available notes:");
        for (int i = 0; i < noteFiles.length; i++) {
            String title = extractTitleFromFile(noteFiles[i]);
            System.out.printf("%d. %s\n", (i + 1), title);
        }
    }
    
    private String extractTitleFromFile(File file) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            if (line != null && line.startsWith("TITLE: ")) {
                return line.substring(7);
            }
        } catch (IOException e) {
            // Ignore
        }
        return file.getName().replace(FILE_EXTENSION, "");
    }
    
    private String sanitizeFilename(String filename) {
        return filename.replaceAll("[^a-zA-Z0-9\\-_\\s]", "")
                      .replaceAll("\\s+", "_")
                      .toLowerCase();
    }
    
    private String getCurrentDateTime() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
    }
    
    private long getFolderSize(File folder) {
        long size = 0;
        if (folder.exists() && folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile()) {
                        size += file.length();
                    } else if (file.isDirectory()) {
                        size += getFolderSize(file);
                    }
                }
            }
        }
        return size;
    }
    
    private void clearScreen() {
        for (int i = 0; i < 2; i++) {
            System.out.println();
        }
    }
    
    private void displayGoodbye() {
        System.out.println("\n╔════════════════════════════════════════════════╗");
        System.out.println("║           Thank you for using Notes App!         ║");
        System.out.println("║              Your notes are safe!                ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
    }
}