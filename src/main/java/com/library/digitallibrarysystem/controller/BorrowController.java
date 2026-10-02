package com.library.digitallibrarysystem.controller;

import com.library.digitallibrarysystem.entity.Borrow;
import com.library.digitallibrarysystem.service.BorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {

    @Autowired
    private BorrowService borrowService;

    @PostMapping("/add")
    public Borrow borrowResource(@RequestBody Borrow borrow) {
        return borrowService.borrowResource(borrow);
    }

    @GetMapping("/all")
    public List<Borrow> getAllBorrows() {
        return borrowService.getAllBorrows();
    }

    @GetMapping("/user/{userId}")
    public List<Borrow> getBorrowsByUserId(@PathVariable Long userId) {
        return borrowService.getBorrowsByUserId(userId);
    }

    @PutMapping("/return/{borrowId}")
    public HashMap<String, Object> returnResource(@PathVariable Long borrowId) {

        HashMap<String, Object> response = new HashMap<>();

        try {
            Borrow borrow =
                    borrowService.returnResource(borrowId);

            if (borrow == null) {
                response.put("success", false);
                response.put("message", "Borrow record not found");

                return response;
            }

            response.put("success", true);
            response.put("message", "Resource returned successfully");
            response.put("borrow", borrow);

        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }

        return response;
    }
}