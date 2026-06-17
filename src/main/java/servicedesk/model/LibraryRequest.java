package servicedesk.model;

// Concrete subclass for library-related service requests.
public class LibraryRequest extends ServiceRequest {
    private String bookTitle;
    private String libraryCardNumber;

    public LibraryRequest(String requestId, String title, String description,
                          RequestPriority priority, String bookTitle, String libraryCardNumber) {
        super(requestId, title, description, priority);
        this.bookTitle = validateText(bookTitle, "Book title");
        this.libraryCardNumber = validateText(libraryCardNumber, "Library card number");
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = validateText(bookTitle, "Book title");
        updateLastUpdatedDate();
    }

    public String getLibraryCardNumber() {
        return libraryCardNumber;
    }

    public void setLibraryCardNumber(String libraryCardNumber) {
        this.libraryCardNumber = validateText(libraryCardNumber, "Library card number");
        updateLastUpdatedDate();
    }

    @Override
    public String getRequestType() {
        // This value is used by the GUI filters and the persistence layer.
        return "Library";
    }

    @Override
    public String getAdditionalDetails() {
        return "Book: " + bookTitle + ", Card: " + libraryCardNumber;
    }

    @Override
    public String getDetailOne() {
        return bookTitle;
    }

    @Override
    public String getDetailTwo() {
        return libraryCardNumber;
    }
}
