import javax.swing.*;
import java.awt.*;
import java.io.*;

public class UnpackerGUI extends JFrame {

    private JTextField packedFileField;
    private JTextField outputFolderField;
    private JTextArea statusArea;

    public UnpackerGUI() {

        // Frame
        setTitle("Unpacker");
        setSize(550, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // Title
        JLabel titleLabel = new JLabel("UNPACKER");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBounds(210, 20, 160, 30);
        add(titleLabel);

        // Packed File Label
        JLabel packedLabel = new JLabel("Packed File:");
        packedLabel.setBounds(30, 80, 110, 30);
        add(packedLabel);

        // Packed File Text Field
        packedFileField = new JTextField();
        packedFileField.setBounds(140, 80, 270, 30);
        add(packedFileField);

        // Browse Packed File Button
        JButton browsePackedButton = new JButton("Browse");
        browsePackedButton.setBounds(420, 80, 90, 30);
        add(browsePackedButton);

        // Output Folder Label
        JLabel outputLabel = new JLabel("Output Folder:");
        outputLabel.setBounds(30, 130, 110, 30);
        add(outputLabel);

        // Output Folder Text Field
        outputFolderField = new JTextField();
        outputFolderField.setBounds(140, 130, 270, 30);
        add(outputFolderField);

        // Browse Output Folder Button
        JButton browseOutputButton = new JButton("Browse");
        browseOutputButton.setBounds(420, 130, 90, 30);
        add(browseOutputButton);

        // Unpack Button
        JButton unpackButton = new JButton("UNPACK");
        unpackButton.setFont(new Font("Arial", Font.BOLD, 15));
        unpackButton.setBounds(210, 180, 120, 40);
        add(unpackButton);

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

        // Browse Packed File
        browsePackedButton.addActionListener(e -> {

            JFileChooser chooser = new JFileChooser();

            chooser.setDialogTitle("Select Packed File");

            int result = chooser.showOpenDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {

                File file = chooser.getSelectedFile();

                packedFileField.setText(
                        file.getAbsolutePath()
                );

                statusArea.setText(
                        "Packed file selected:\n"
                        + file.getAbsolutePath()
                );
            }
        });

        // Browse Output Folder
        browseOutputButton.addActionListener(e -> {

            JFileChooser chooser = new JFileChooser();

            chooser.setFileSelectionMode(
                    JFileChooser.DIRECTORIES_ONLY
            );

            chooser.setDialogTitle(
                    "Select Output Folder"
            );

            int result = chooser.showOpenDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {

                File folder = chooser.getSelectedFile();

                outputFolderField.setText(
                        folder.getAbsolutePath()
                );

                statusArea.setText(
                        "Output folder selected:\n"
                        + folder.getAbsolutePath()
                );
            }
        });

        // UNPACK Button
        unpackButton.addActionListener(e -> {

            String packedPath =
                    packedFileField.getText().trim();

            String outputPath =
                    outputFolderField.getText().trim();

            if (packedPath.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please select a packed file."
                );

                return;
            }

            if (outputPath.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please select an output folder."
                );

                return;
            }

            unpackFiles(
                    new File(packedPath),
                    new File(outputPath)
            );
        });
    }

    // Actual Unpacking Logic
    private void unpackFiles(
            File packedFile,
            File outputFolder
    ) {

        if (!packedFile.exists()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Packed file does not exist."
            );

            return;
        }

        if (!outputFolder.exists()) {

            outputFolder.mkdirs();
        }

        try (
                FileInputStream fiobj =
                        new FileInputStream(packedFile)
        ) {

            byte[] header = new byte[100];

            int totalFiles = 0;

            while (true) {

                // Read exactly 100 bytes
                int headerBytes =
                        readFully(fiobj, header);

                if (headerBytes == 0) {
                    break;
                }

                if (headerBytes != 100) {

                    throw new IOException(
                            "Invalid packed file header."
                    );
                }

                // Convert header to String
                String strHeader =
                        new String(header).trim();

                // Handle white spaces
                strHeader =
                        strHeader.replaceAll(
                                "\\s+",
                                " "
                        );

                if (strHeader.isEmpty()) {
                    break;
                }

                // Split header
                String[] tokens =
                        strHeader.split(" ");

                if (tokens.length < 2) {

                    throw new IOException(
                            "Invalid header: "
                            + strHeader
                    );
                }

                String fileName =
                        tokens[0];

                int fileSize =
                        Integer.parseInt(tokens[1]);

                statusArea.append(
                        "\nFile Name: "
                        + fileName
                        + "\nFile Size: "
                        + fileSize
                        + " bytes"
                );

                // Create output file
                File newFile =
                        new File(
                                outputFolder,
                                fileName
                        );

                // Create parent directory if needed
                File parent =
                        newFile.getParentFile();

                if (parent != null) {
                    parent.mkdirs();
                }

                // Read and write file data
                try (
                        FileOutputStream foobj =
                                new FileOutputStream(newFile)
                ) {

                    byte[] buffer =
                            new byte[1024];

                    int remaining = fileSize;

                    while (remaining > 0) {

                        int bytesToRead =
                                Math.min(
                                        buffer.length,
                                        remaining
                                );

                        int bytesRead =
                                fiobj.read(
                                        buffer,
                                        0,
                                        bytesToRead
                                );

                        if (bytesRead == -1) {

                            throw new IOException(
                                    "Unexpected end of packed file."
                            );
                        }

                        foobj.write(
                                buffer,
                                0,
                                bytesRead
                        );

                        remaining -= bytesRead;
                    }
                }

                totalFiles++;

                statusArea.append(
                        "\nExtracted: "
                        + fileName
                        + "\n"
                );
            }

            statusArea.append(
                    "\n----------------------------"
            );

            statusArea.append(
                    "\nUnpacking completed!"
            );

            statusArea.append(
                    "\nTotal files: "
                    + totalFiles
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Unpacking completed successfully!"
                    + "\nFiles extracted: "
                    + totalFiles
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unpacking Error:\n"
                    + ex.getMessage()
            );

            ex.printStackTrace();
        }
    }

    // Read exactly required bytes
    private int readFully(
            InputStream input,
            byte[] buffer
    ) throws IOException {

        int total = 0;

        while (total < buffer.length) {

            int count =
                    input.read(
                            buffer,
                            total,
                            buffer.length - total
                    );

            if (count == -1) {
                break;
            }

            total += count;
        }

        return total;
    }

    // Main Method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            UnpackerGUI gui =
                    new UnpackerGUI();

            gui.setVisible(true);
        });
    }
}