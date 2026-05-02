package com.example.app.book;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.app.author.Author;
import com.example.app.author.AuthorRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class BookRepositoryTest {

  @Autowired
  private AuthorRepository authorRepository;

  @Autowired
  private BookRepository bookRepository;

  @Test
  void savesBookWithAuthor() {
    Author author = authorRepository.save(new Author("Test Author", "test.author@example.com", "India"));

    Book saved = bookRepository.save(
        new Book("Test Book", "978-9000000001", "Technology", 2025, author));

    assertThat(saved.getId()).isNotNull();
    assertThat(bookRepository.findById(saved.getId()))
        .isPresent()
        .get()
        .extracting(Book::getTitle)
        .isEqualTo("Test Book");
  }

  @Test
  void findsBookAuthorRowsWithInnerJoin() {
    Author author = authorRepository.save(new Author("Join Author", "join.author@example.com", "Canada"));
    bookRepository.save(new Book("Joined Book", "978-9000000002", "Fiction", 2024, author));

    List<BookAuthorView> rows = bookRepository.findBookAuthorRows();

    assertThat(rows).hasSize(1);
    assertThat(rows.get(0).getTitle()).isEqualTo("Joined Book");
    assertThat(rows.get(0).getAuthorName()).isEqualTo("Join Author");
    assertThat(rows.get(0).getAuthorCountry()).isEqualTo("Canada");
  }
}
