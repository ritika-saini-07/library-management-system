package library.demo.service;

import library.demo.dto.BookDto;
import library.demo.entity.Book;
import library.demo.repository.BookRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Book not found with ID: " + id));
    }

    public Book addBook(BookDto dto) {

        Book book = new Book(
                dto.getTitle(),
                dto.getAuthor(),
                dto.getIsbn(),
                dto.getAvailableCopies()
        );

        return bookRepository.save(book);
    }

    public Book updateBook(Long id, BookDto dto) {

        Book book = getBookById(id);

        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setIsbn(dto.getIsbn());
        book.setAvailableCopies(dto.getAvailableCopies());

        return bookRepository.save(book);
    }

    public void deleteBook(Long id) {
        bookRepository.delete(getBookById(id));
    }

    @Transactional
    public Book changeAvailableCopies(Long id, int change) {

        Book book = getBookById(id);

        int updatedCopies = book.getAvailableCopies() + change;

        if (updatedCopies < 0) {
            throw new RuntimeException("No available copies of this book");
        }

        book.setAvailableCopies(updatedCopies);

        return bookRepository.save(book);
    }
}