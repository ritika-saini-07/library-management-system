package library.demo.controller;

import library.demo.entity.Borrow;
import library.demo.service.BorrowService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrow")
@CrossOrigin
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @GetMapping
    public List<Borrow> getAllRecords() {
        return borrowService.getAllBorrowRecords();
    }

    @GetMapping("/{id}")
    public Borrow getRecord(@PathVariable Long id) {
        return borrowService.getBorrowRecord(id);
    }

    @GetMapping("/user/{userId}")
    public List<Borrow> getRecordsByUser(@PathVariable Long userId) {
        return borrowService.getRecordsByUser(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Borrow borrowBook(
            @RequestParam Long bookId,
            @RequestParam Long userId) {

        return borrowService.borrowBook(bookId, userId);
    }

    @PutMapping("/{id}/return")
    public Borrow returnBook(@PathVariable Long id) {
        return borrowService.returnBook(id);
    }
}