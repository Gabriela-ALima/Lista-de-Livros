package com.luv2code.books.controller;

import com.luv2code.books.entity.Book;
import com.luv2code.books.exception.BookNotFoundException;
import com.luv2code.books.request.BookRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Tag(name = "Books Rest API Endpoints", description = "Operations related to books")
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final List<Book>books = new ArrayList<>();

    public BookController(){
        initializeBooks();
    }

    private  void initializeBooks(){
        books.addAll(List.of(
                new Book(1, "Computer Science Pro", "Chad Darby", "Compuetr Science", 5),
                new Book(2, "Computer Science Pro 1", "Chad Darby1", "Compuetr Science1", 5),
                new Book(3, "Computer Science Pro 2", "Chad Darby2", "Compuetr Science2", 5),
                new Book(4, "Computer Science Pro 3", "Chad Darby3", "Compuetr Science3", 2),
                new Book(5, "Computer Science Pro 4", "Chad Darby4", "Compuetr Science4", 3),
                new Book(6, "Computer Science Pro 5", "Chad Darby5", "Compuetr Science5", 1)
        ));
    }
    @Operation(summary = "Get all books", description = "Retrive a list of all avalable books")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping()
    public List<Book> getBooks(@Parameter(description = "Optional query parameter")
                                   @RequestParam(required = false) String category) {
        if (category == null) {
            return books;
        }

        List<Book> filteredBooks = new ArrayList<>();
        for(Book book : books){
            if(book.getCategory().equalsIgnoreCase(category)){
                filteredBooks.add(book);
            }
        }
            return filteredBooks;
    }

    @Operation(summary = "Get a book by Id", description = "Retrive a specific book by Id")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/{id}")
    public Book getBookById(@Parameter(description = "Id of book to be retrieved")
                                @PathVariable @Min(value = 1) long id) throws Exception {
        return books.stream()
                .filter(book-> book.getId() == id)
                .findFirst()
                .orElseThrow(() -> new BookNotFoundException("Book not found -" + id));
    }

    @Operation(summary = "Create a new book", description = "Add a new book the list")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping()
    public void createBook(@Valid @RequestBody BookRequest bookRequest){
        long id = books.isEmpty() ? 1 : books.get(books.size() - 1).getId() + 1;

        Book book = convertBook(id, bookRequest);

        books.add(book);
   }

   @Operation(summary = "Update a book", description = "Update the details of an existing books")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PutMapping("/{id}")
    public Book updateBook(@Parameter(description = "Id of the book to update")
                              @PathVariable @Min(value = 1) long id,
                           @Valid @RequestBody BookRequest bookRequest){
        for(int i=0; i<books.size(); i++){
            if(books.get(i).getId() == id){
                Book updatedBook = convertBook(id, bookRequest);
                books.set(i, updatedBook);
                return updatedBook;
            }
        }
        throw new BookNotFoundException("Book not found - " +id);
    }

    @Operation(summary = "Delete a book", description = "Remove a book from the list")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void deleteBook(@Parameter(description = "Id of the book to delete")
                               @PathVariable @Min(value = 1) long id){
        books.stream()
                .filter(book -> book.getId() == id)
                .findFirst()
                .orElseThrow(() -> new BookNotFoundException("Book not found - " + id));

        books.removeIf(book -> book.getId() == id);
    }

    private Book convertBook(long id, BookRequest bookRequest) {
        return  new Book(
                id,
                bookRequest.getTitle(),
                bookRequest.getAuthor(),
                bookRequest.getCategory(),
                bookRequest.getRating()
        );
    }
}


