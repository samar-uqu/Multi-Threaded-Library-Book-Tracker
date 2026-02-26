import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class OperationAnalyzer implements Runnable {
    private int searchResults = 0;
    private int booksAdded = 0;
    private int errorCount = 0;
    private String operation;
    private String fileName;
    private List<Book> list;

    public OperationAnalyzer(String operation, String fileName, List<Book> list) {
        this.operation = operation;
        this.fileName = fileName;
        this.list = list;
    }

    @Override
    public void run() {
        String logFilePath = "errors.log";
        String errorText = "";
        try {
            // Add Book
            if (operation.contains(":")) {
                errorText = operation;

                Book newBook = LibraryBookTracker.parseAndValidateBook(operation);
                list.add(newBook);
                booksAdded++;
                System.out.printf("%-30s %-20s %-15s %5s%n", "Title", "Author", "ISBN", "Copies");
                System.out.println("----------------------------------------------------------------------------");
                System.out.printf("%-30s %-20s %-15s %5d%n", newBook.getTitle(), newBook.getAuthor(), newBook.getIsbn(),
                        newBook.getCopies());

                list.sort((book1, book2) -> book1.getTitle().compareToIgnoreCase(book2.getTitle()));
                FileWriter fw = new FileWriter(fileName);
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
        } catch (MalformedBookEntryException e) {
            System.out.println(e.getMessage());
            errorCount++;

            LibraryBookTracker.errorsRecord(logFilePath, errorText, e);

        } catch (InvalidISBNException e) {
            System.out.println(e.getMessage());
            errorCount++;

            LibraryBookTracker.errorsRecord(logFilePath, errorText, e);
        } catch (DuplicateISBNException e) {
            System.out.println(e.getMessage());
            errorCount++;
            LibraryBookTracker.errorsRecord(logFilePath, errorText, e);
        } catch (IOException e) {
            System.out.println("File Error: " + e.getMessage());
            errorCount++;

            LibraryBookTracker.errorsRecord(logFilePath, errorText, e);
        }
       
    }

    public int getErrorCount() {
        return this.errorCount;
    }

    public int getBooksAdded() {
        return this.booksAdded;
    }

    public int getSearchResults() {
        return this.searchResults;
    }

}
