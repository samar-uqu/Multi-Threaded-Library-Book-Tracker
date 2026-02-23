import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class LibraryBookTracker {

    public static void main(String[] args) {
        int validRecords = 0;
        int searchResults = 0;
        int booksAdded = 0;
        int errorCount = 0;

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

                    Book book = parseAndValidateBook(lineContent);
                    list.add(book);
                    validRecords++;
                }

                catch (MalformedBookEntryException e) {
                    System.out.println(e.getMessage());
                    errorCount++;

                    errorsRecord(logFilePath, errorText, e);

                } catch (InvalidISBNException e) {
                    System.out.println(e.getMessage());
                    errorCount++;

                    errorsRecord(logFilePath, errorText, e);

                }
            }
            scan.close();
            // Add Book
            if (operation.contains(":")) {
                errorText = operation;

                Book newBook = parseAndValidateBook(operation);
                list.add(newBook);
                booksAdded++;
                System.out.printf("%-30s %-20s %-15s %5d%n", newBook.getTitle(), newBook.getAuthor(), newBook.getIsbn(),
                        newBook.getCopies());

                list.sort((book1, book2) -> book1.getTitle().compareToIgnoreCase(book2.getTitle()));
                FileWriter fw = new FileWriter(args[0]);
                PrintWriter pw = new PrintWriter(fw);
                for (Book b : list) {
                    pw.printf("%s:%s:%s:%d%n", b.getTitle(), b.getAuthor(), b.getIsbn(),
                            b.getCopies());
                }
                pw.close();
            }

            // ISBN Search
            else if (operation.length() == 13 && operation.matches("\\d+")) {
                System.out.printf("%-30s %-20s %-15s %5s%n", "Title", "Author", "ISBN", "Copies");
                System.out.println("-----------------------------------------------------------------------------");
                for (Book b : list) {
                    if (b.getIsbn().equals(operation)) {

                        searchResults++;

                        if (searchResults > 1) {
                            throw new DuplicateISBNException(
                                    "More than one book with the same ISBN found in an ISBN search.");
                        }

                        System.out.printf("%-30s %-20s %-15s %5d%n", b.getTitle(), b.getAuthor(), b.getIsbn(),
                                b.getCopies());
                    }
                }

                if (searchResults == 0) {
                    System.out.println("No books matching the given ISBN.");
                }
            }
            // Search for a book by title
            else {
                System.out.printf("%-30s %-20s %-15s %5s%n", "Title", "Author", "ISBN", "Copies");
                System.out.println("-----------------------------------------------------------------------------");
                for (Book b : list) {
                    if (b.getTitle().toLowerCase().contains(operation.toLowerCase())) {
                        System.out.printf("%-30s %-20s %-15s %5d%n", b.getTitle(), b.getAuthor(), b.getIsbn(),
                                b.getCopies());
                        searchResults++;
                    }
                }
                if (searchResults == 0) {
                    System.out.println("No books matching the given Title.");
                }

            }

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

        catch (DuplicateISBNException e) {
            System.out.println(e.getMessage());
            errorCount++;
            errorsRecord(logFilePath, errorText, e);
        }

        catch (BookCatalogException e) {
            System.out.println(e.getMessage());
            errorCount++;

            errorsRecord(logFilePath, errorText, e);

        } catch (IOException e) {
            System.out.println("File Error: " + e.getMessage());
            errorCount++;

            errorsRecord(logFilePath, errorText, e);

        } catch (Exception e) {
            System.out.println("General Error: " + e.getMessage());
            errorCount++;

            errorsRecord(logFilePath, errorText, e);

        }

        finally {

            System.out.println("Number of valid records: " + validRecords);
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
