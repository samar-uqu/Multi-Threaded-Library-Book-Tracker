import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class LibraryBookTracker {

    public static void main(String[] args) {
        int errorCount = 0;
        int validRecords = 0;
        int searchResults = 0;
        int booksAdded = 0;

        List<Book> list = new ArrayList<>();
        String logFilePath = "errors.log";
        String errorText = "";

        try {

            if (args.length < 2) {
                throw new InsufficientArgumentsException("Fewer than two command-line arguments.");
            }
            if (!args[0].endsWith(".txt")) {
                throw new InvalidFileNameException("First argument does not end with .txt");
            }

            String fileName = args[0];
            String operation = args[1];

            FileReader fileObj = new FileReader(fileName, list);
            Thread fileThread = new Thread(fileObj);
            OperationAnalyzer operationObj = new OperationAnalyzer(operation, fileName, list);
            Thread opThread = new Thread(operationObj);
            fileThread.start();
            fileThread.join();

            opThread.start();
            opThread.join();

            errorCount = fileObj.getErrorCount() + operationObj.getErrorCount();
            validRecords = fileObj.getValidRecords();
            searchResults = operationObj.getSearchResults();
            booksAdded = operationObj.getBooksAdded();
        }

        catch (InsufficientArgumentsException e) {
            System.out.println(e.getMessage());
            errorCount++;

            errorsRecord(logFilePath, errorText, e);
        }

        catch (InvalidFileNameException e) {
            System.out.println(e.getMessage());
            errorCount++;

            errorsRecord(logFilePath, errorText, e);
        }

         catch (Exception e) {
            System.out.println("General Error: " + e.getMessage());
            errorCount++;

            errorsRecord(logFilePath, errorText, e);
        }

        finally {

            System.out.println("\nNumber of valid records: " + validRecords);
            System.out.println("Number of search results: " + searchResults);
            System.out.println("Number of books added: " + booksAdded);
            System.out.println("Number of errors encountered: " + errorCount);
            System.out.println("\nThank you for using the Library Book Tracker.");
        }
    }

    public static void errorsRecord(String logFilePath, String errorText, Exception e) {

        try (FileWriter fw = new FileWriter(logFilePath, true);
                PrintWriter pw = new PrintWriter(fw)) {

            LocalDateTime localTime = LocalDateTime.now();
            DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
            String timestamp = localTime.format(format);

            String exceptionName = e.getClass().getSimpleName();
            String logMessage = String.format("[%s] INVALID LINE: \"%s\" - %s: %s",
                    timestamp, errorText, exceptionName, e.getMessage());

            pw.println(logMessage);

        } catch (IOException ioException) {
            System.out.println("Error in writing to log file" + ioException.getMessage());

        }
    }

    public static Book parseAndValidateBook(String lineContent)
            throws MalformedBookEntryException, InvalidISBNException {

        String[] fields = lineContent.split(":");

        if (fields.length != 4 || fields[0].trim().isEmpty() || fields[1].trim().isEmpty()
                || fields[2].trim().isEmpty() || fields[3].trim().isEmpty()) {
            throw new MalformedBookEntryException("Book entry has missing fields, empty fields.");
        }

        String title = fields[0].trim();
        String author = fields[1].trim();
        String isbn = fields[2].trim();

        if (isbn.length() != 13 || !isbn.matches("\\d+")) {
            throw new InvalidISBNException(
                    "ISBN is not exactly 13 digits or contains non-numeric characters.");
        }

        int copies;
        try {
            copies = Integer.parseInt(fields[3].trim());

            if (copies <= 0) {
                throw new MalformedBookEntryException("Invalid copies (not a positive integer).");
            }
        } catch (NumberFormatException e) {
            throw new MalformedBookEntryException("copies must be integer numbers.");
        }
        return new Book(title, author, isbn, copies);

    }
}
