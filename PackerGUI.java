import javax.swing.*;
import java.awt.*;
import java.io.*;

public class PackerGUI extends JFrame {

    private JTextField folderField;
    private JTextField packFileField;
    private JTextArea statusArea;

    public PackerGUI() {

        setTitle("Packer");
        setSize(550, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // Title
        JLabel titleLabel = new JLabel("PACKER");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBounds(220, 20, 150, 30);
        add(titleLabel);

        // Folder Label
        JLabel folderLabel = new JLabel("Folder Name:");
        folderLabel.setBounds(30, 80, 110, 30);
        add(folderLabel);

        // Folder Text Field
        folderField = new JTextField();
        folderField.setBounds(140, 80, 270, 30);
        add(folderField);

        // Browse Folder Button
        JButton browseButton = new JButton("Browse");
        browseButton.setBounds(420, 80, 90, 30);
        add(browseButton);

        // Packed File Label
        JLabel packLabel = new JLabel("Packed File:");
        packLabel.setBounds(30, 130, 110, 30);
        add(packLabel);

        // Packed File Text Field
        packFileField = new JTextField();
        packFileField.setBounds(140, 130, 270, 30);
        add(packFileField);

        // Select Output File Button
        JButton saveButton = new JButton("Save As");
        saveButton.setBounds(420, 130, 90, 30);
        add(saveButton);

        // Pack Button
        JButton packButton = new JButton("PACK");
        packButton.setFont(new Font("Arial", Font.BOLD, 15));
        packButton.setBounds(210, 180, 120, 40);
        add(packButton);

        // Status Label
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setBounds(30, 240, 80, 30);
        add(statusLabel);

        // Status Area
        statusArea = new JTextArea();
        statusArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(statusArea);
        scrollPane.setBounds(30, 270, 480, 70);
        add(scrollPane);

        // Browse Folder
        browseButton.addActionListener(e -> {

            JFileChooser chooser = new JFileChooser();

            chooser.setFileSelectionMode(
                    JFileChooser.DIRECTORIES_ONLY
            );

            int result = chooser.showOpenDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {

                File folder = chooser.getSelectedFile();

                folderField.setText(
                        folder.getAbsolutePath()
                );

                statusArea.setText(
                        "Folder selected:\n"
                        + folder.getAbsolutePath()
                );
            }
        });

        // Save As
        saveButton.addActionListener(e -> {

            JFileChooser chooser = new JFileChooser();

            chooser.setDialogTitle(
                    "Choose Packed File"
            );

            int result = chooser.showSaveDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {

                File file = chooser.getSelectedFile();

                packFileField.setText(
                        file.getAbsolutePath()
                );
            }
        });

        // PACK button
        packButton.addActionListener(e -> {

            String folderPath =
                    folderField.getText().trim();

            String packPath =
                    packFileField.getText().trim();

            if (folderPath.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please select a folder."
                );

                return;
            }

            if (packPath.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please select packed file name."
                );

                return;
            }

            packFiles(
                    new File(folderPath),
                    new File(packPath)
            );
        });
    }

    private void packFiles(
            File folder,
            File packFile
    ) {

        if (!folder.exists() ||
                !folder.isDirectory()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid folder."
            );

            return;
        }

        try {

            File[] files = folder.listFiles();

            if (files == null ||
                    files.length == 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Folder is empty."
                );

                return;
            }

            try (
                    FileOutputStream foobj =
                            new FileOutputStream(packFile)
            ) {

                byte[] buffer = new byte[1024];

                int totalFiles = 0;

                for (File file : files) {

                    // Only regular files
                    if (!file.isFile()) {
                        continue;
                    }

                    // Ignore the packed file itself
                    if (file.getCanonicalPath()
                            .equals(packFile.getCanonicalPath())) {
                        continue;
                    }

                    FileInputStream fiobj =
                            new FileInputStream(file);

                    // Create Header
                    String header =
                            file.getName()
                            + " "
                            + file.length();

                    // Header must be exactly 100 bytes
                    if (header.length() > 100) {

                        fiobj.close();

                        statusArea.append(
                                "\nSkipped: "
                                + file.getName()
                                + " (header too long)"
                        );

                        continue;
                    }

                    StringBuilder headerBuilder =
                            new StringBuilder(header);

                    while (headerBuilder.length() < 100) {
                        headerBuilder.append(" ");
                    }

                    byte[] headerBytes =
                            headerBuilder.toString().getBytes();

                    // Write header
                    foobj.write(headerBytes);

                    // Write file data
                    int iRet;

                    while ((iRet =
                            fiobj.read(buffer)) != -1) {

                        foobj.write(
                                buffer,
                                0,
                                iRet
                        );
                    }

                    fiobj.close();

                    totalFiles++;

                    statusArea.append(
                            "\nPacked: "
                            + file.getName()
                            + " ("
                            + file.length()
                            + " bytes)"
                    );
                }

                statusArea.append(
                        "\n\nPacking completed!"
                        + "\nTotal files: "
                        + totalFiles
                );

                JOptionPane.showMessageDialog(
                        this,
                        "Packing completed successfully!"
                        + "\nFiles packed: "
                        + totalFiles
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Packing error:\n"
                    + ex.getMessage()
            );

            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            PackerGUI gui =
                    new PackerGUI();

            gui.setVisible(true);
        });
    }
}