package com.library.digitallibrarysystem.service;

import com.library.digitallibrarysystem.entity.Borrow;
import com.library.digitallibrarysystem.repository.BorrowRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BorrowService {

    @Autowired
    private BorrowRepository borrowRepository;

    public Borrow borrowResource(Borrow borrow) {

        if (borrow.getBorrowDate() == null) {
            borrow.setBorrowDate(LocalDateTime.now());
        }

        LocalDate borrowDate = borrow.getBorrowDate().toLocalDate();
        LocalDate dueDate = borrow.getDueDate();

        if (dueDate == null) {
            throw new IllegalArgumentException("Due date is required");
        }

        if (dueDate.isBefore(borrowDate)) {
            throw new IllegalArgumentException("Due date cannot be before borrow date");
        }

        LocalDate maximumDate = borrowDate.plusDays(10);

        if (dueDate.isAfter(maximumDate)) {
            throw new IllegalArgumentException("Maximum borrowing period is 10 days");
        }

        return borrowRepository.save(borrow);
    }

    public List<Borrow> getAllBorrows() {
        return borrowRepository.findAll();
    }

    public List<Borrow> getBorrowsByUserId(Long userId) {
        return borrowRepository.findByUser_Id(userId);
    }

    public Borrow returnResource(Long borrowId) {

        List<Borrow> borrowList = borrowRepository.findAll();

        Borrow foundBorrow = null;

        for (Borrow borrow : borrowList) {
            if (borrow.getId().equals(borrowId)) {
                foundBorrow = borrow;
                break;
            }
        }

        if (foundBorrow == null) {
            return null;
        }

        if (foundBorrow.getReturnDate() != null) {
            throw new IllegalArgumentException("Resource has already been returned");
        }

        foundBorrow.setReturnDate(LocalDateTime.now());

        return borrowRepository.save(foundBorrow);
    }
}