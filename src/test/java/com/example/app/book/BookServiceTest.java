package com.example.app.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.app.author.Author;
import com.example.app.author.AuthorService;
import com.example.app.common.ResourceNotFoundException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

  @Mock
  private BookRepository bookRepository;

  @Mock
  private AuthorService authorService;

  @InjectMocks
  private BookService bookService;

  @Test
  void createsBookWithSelectedAuthor() {
    Author author = new Author("Author", "author@example.com", "India");
    Book book = new Book("Book", "978-8000000001", "Technology", 2025, null);
    when(authorService.findById(5L)).thenReturn(author);
    when(bookRepository.save(book)).thenReturn(book);

    Book saved = bookService.create(book, 5L);

    assertThat(saved.getAuthor()).isSameAs(author);
    verify(bookRepository).save(book);
  }

  @Test
  void updatesExistingBook() {
    Author author = new Author("New Author", "new.author@example.com", "Canada");
    Book existing = new Book("Old", "978-8000000002", "Old", 2020, author);
    Book form = new Book("New", "978-8000000003", "Fiction", 2024, null);
    when(bookRepository.findById(1L)).thenReturn(Optional.of(existing));
    when(authorService.findById(2L)).thenReturn(author);
    when(bookRepository.save(existing)).thenReturn(existing);

    Book updated = bookService.update(1L, form, 2L);

    assertThat(updated.getTitle()).isEqualTo("New");
    assertThat(updated.getIsbn()).isEqualTo("978-8000000003");
    assertThat(updated.getGenre()).isEqualTo("Fiction");
    assertThat(updated.getPublishedYear()).isEqualTo(2024);
    assertThat(updated.getAuthor()).isSameAs(author);
    verify(bookRepository).save(existing);
  }

  @Test
  void throwsWhenBookMissing() {
    when(bookRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> bookService.findById(99L))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessageContaining("Book not found");
  }
}
