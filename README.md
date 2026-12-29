# Packer & Unpacker – File Processing Utility

## Project Overview

Packer & Unpacker is a Java-based desktop application developed using Java Swing. It allows users to combine multiple files into a single packed file and extract the original files whenever required.

The application uses Java File I/O and byte streams to perform file packing and unpacking operations.

## Features

### Packer
- Select a folder containing multiple files.
- Choose the destination packed file.
- Pack multiple files into a single file.
- Store file names and file sizes using a custom 100-byte header.
- Display packing status and the total number of packed files.

### Unpacker
- Select an existing packed file.
- Choose an output directory.
- Extract individual files from the packed file.
- Read file headers to identify file names and sizes.
- Display extraction status and the total number of extracted files.

## Technologies Used

- Java
- Java Swing (GUI)
- Java File I/O
- FileInputStream
- FileOutputStream
- Byte Streams
- Exception Handling

## Project Structure

```text
Packer-Unpacker-File-Processing-Utility/
│
├── src/
│   ├── PackerGUI.java
│   └── UnpackerGUI.java
│
├── README.md
└── .gitignore
```

## How to Run the Project

### Prerequisites
- Java Development Kit (JDK) installed.
- Any Java IDE such as Eclipse, IntelliJ IDEA, or VS Code.

### Steps

1. Clone the repository:

```bash
git clone https://github.com/YOUR-USERNAME/Packer-Unpacker-File-Processing-Utility.git
```

2. Navigate to the project directory:

```bash
cd Packer-Unpacker-File-Processing-Utility
```

3. Compile the Java files:

```bash
javac -d out src/*.java
```

4. Run the Packer application:

```bash
java -cp out PackerGUI
```

5. Run the Unpacker application:

```bash
java -cp out UnpackerGUI
```

## Concepts Learned

- Java Swing GUI development.
- File handling using Java I/O streams.
- Reading and writing binary data.
- Working with byte arrays and buffers.
- Creating and processing custom file headers.
- Exception handling and resource management.

## Author

**Samiksha Shinde**

B.E. Computer Engineering | 2026 Graduate
