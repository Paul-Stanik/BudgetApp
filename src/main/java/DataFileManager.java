import javax.swing.*;
import java.io.*;
import java.util.Scanner;

public class DataFileManager {

    private File dataFile;
    private final File configFile;

    public DataFileManager(JFrame parentFrame) {
        // Config stored relative to app folder
        File appFolder = new File(System.getProperty("user.dir")); // folder where app is running
        configFile = new File(appFolder, "expense_tracker_config.txt");

        initializeDataFile(parentFrame, appFolder);
    }

    private void initializeDataFile(JFrame parentFrame, File appFolder) {
        try {
            // 1️⃣ Load last picked file from config
            if (configFile.exists()) {
                try (Scanner sc = new Scanner(configFile)) {
                    if (sc.hasNextLine()) {
                        String path = sc.nextLine().trim();
                        if (!path.isEmpty()) {
                            File f = new File(path);
                            if (!f.isAbsolute()) f = new File(appFolder, path);
                            dataFile = f;
                        }
                    }
                }
            }

            // 2️⃣ If missing or first run, prompt user
            if (dataFile == null || !dataFile.exists()) {
                promptUserForFile(parentFrame, appFolder);
            }

            // 3️⃣ Ensure file exists
            if (!dataFile.exists()) dataFile.createNewFile();

        } catch (Exception e) {
            e.printStackTrace();
            dataFile = new File(appFolder, "expense_data.json"); // fallback default
        }
    }

    private void promptUserForFile(JFrame parentFrame, File appFolder) throws IOException {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Select location to save expense data");
        fc.setSelectedFile(new File(appFolder, "expense_data.json"));

        int result = fc.showSaveDialog(parentFrame);

        if (result == JFileChooser.APPROVE_OPTION) {
            dataFile = fc.getSelectedFile();
            saveConfig(appFolder);
        } else {
            // User cancelled: use default
            dataFile = new File(appFolder, "expense_data.json");
            JOptionPane.showMessageDialog(parentFrame,
                    "No file selected. Using default location: " + dataFile.getAbsolutePath(),
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            saveConfig(appFolder);
        }

        if (!dataFile.exists()) dataFile.createNewFile();
    }

    public File getDataFile() {
        return dataFile;
    }

    public void setDataFile(File newFile) {
        if (newFile != null) {
            dataFile = newFile;
            try {
                saveConfig(new File(System.getProperty("user.dir")));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void saveConfig(File appFolder) {
        try (PrintWriter writer = new PrintWriter(configFile)) {
            // Save path relative to app folder
            String relativePath = appFolder.toPath().relativize(dataFile.toPath()).toString();
            writer.println(relativePath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
