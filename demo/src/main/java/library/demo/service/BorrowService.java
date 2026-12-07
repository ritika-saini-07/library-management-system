package library.demo.service;

import library.demo.entity.Book;
import library.demo.entity.Borrow;
import library.demo.entity.User;

import library.demo.repository.BookRepository;
import library.demo.repository.BorrowRepository;
import library.demo.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class BorrowService {

    private final BorrowRepository borrowRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public BorrowService(
            BorrowRepository borrowRepository,
            BookRepository bookRepository,
            UserRepository userRepository) {

        this.borrowRepository = borrowRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public List<Borrow> getAllBorrowRecords() {
        return borrowRepository.findAll();
    }

    public Borrow getBorrowRecord(Long id) {
        return borrowRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Borrow record not found"));
    }

    public List<Borrow> getRecordsByUser(Long userId) {
        return borrowRepository.findByUserId(userId);
    }

    @Transactional
    public Borrow borrowBook(Long bookId, Long userId) {

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() ->
                        new RuntimeException("Book not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (book.getAvailableCopies() <= 0) {
            throw new RuntimeException("Book is currently unavailable");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        Borrow record = new Borrow();

        record.setBookId(book.getId());
        record.setUserId(user.getId());
        record.setBorrowDate(LocalDate.now());
        record.setStatus("BORROWED");

        return borrowRepository.save(record);
    }

    @Transactional
    public Borrow returnBook(Long borrowId) {

        Borrow record = getBorrowRecord(borrowId);

        if ("RETURNED".equals(record.getStatus())) {
            throw new RuntimeException("Book has already been returned");
        }

        Book book = bookRepository.findById(record.getBookId())
                .orElseThrow(() ->
                        new RuntimeException("Book not found"));

        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        record.setReturnDate(LocalDate.now());
        record.setStatus("RETURNED");

        return borrowRepository.save(record);
    }
}