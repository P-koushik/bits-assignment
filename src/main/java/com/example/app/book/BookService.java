package com.example.app.book;

import com.example.app.author.AuthorService;
import com.example.app.common.ResourceNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookService {

  private final BookRepository bookRepository;
  private final AuthorService authorService;

  public BookService(BookRepository bookRepository, AuthorService authorService) {
    this.bookRepository = bookRepository;
    this.authorService = authorService;
  }

  @Transactional(readOnly = true)
  public List<Book> findAll() {
    return bookRepository.findAll();
  }

  @Transactional(readOnly = true)
  public List<BookAuthorView> findBookAuthorRows() {
    return bookRepository.findBookAuthorRows();
  }

  @Transactional(readOnly = true)
  public Book findById(Long id) {
    return bookRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
  }

  public Book create(Book book, Long authorId) {
    book.setAuthor(authorService.findById(authorId));
    return bookRepository.save(book);
  }

  public Book update(Long id, Book formBook, Long authorId) {
    Book book = findById(id);
    book.setTitle(formBook.getTitle());
    book.setIsbn(formBook.getIsbn());
    book.setGenre(formBook.getGenre());
    book.setPublishedYear(formBook.getPublishedYear());
    book.setAuthor(authorService.findById(authorId));
    return bookRepository.save(book);
  }
}
