import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class FileReader implements Runnable {

    private String fileName;
    private int validRecords = 0;
    private int errorCount = 0;
    private List<Book> list;

    public FileReader(String fileName, List<Book> list) {
        this.fileName = fileName;
        this.list = list;
    }

    @Override
    public void run() {
        String logFilePath = "errors.log";
        String errorText = "";
        try {
            File file = new File(fileName);

            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }

            if (!file.exists()) {
                file.createNewFile();
            }

            String parentDir = file.getParent();
            if (parentDir != null) {
                logFilePath = parentDir + File.separator + "errors.log";
            }

            Scanner scan = new Scanner(file);

            while (scan.hasNextLine()) {
                String lineContent = scan.nextLine().trim();

                if (lineContent.isEmpty()) {
                    continue;
                }

                try {
                    errorText = lineContent;

                    Book book = LibraryBookTracker.parseAndValidateBook(lineContent);
                    list.add(book);
                    validRecords++;
                }

                catch (MalformedBookEntryException e) {
                    System.out.println(e.getMessage());
                    errorCount++;

                    LibraryBookTracker.errorsRecord(logFilePath, errorText, e);

                } catch (InvalidISBNException e) {
                    System.out.println(e.getMessage());
                    errorCount++;

                    LibraryBookTracker.errorsRecord(logFilePath, errorText, e);

                }
            }
            scan.close();
        } catch (IOException e) {
            System.out.println("File Error: " + e.getMessage());
            errorCount++;

            LibraryBookTracker.errorsRecord(logFilePath, errorText, e);
        }
        
    }

    public int getErrorCount() {
        return this.errorCount;
    }

    public int getValidRecords() {
        return this.validRecords;
    }

}