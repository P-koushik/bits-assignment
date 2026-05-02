package com.example.app.author;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.app.common.ResourceNotFoundException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthorServiceTest {

  @Mock
  private AuthorRepository authorRepository;

  @InjectMocks
  private AuthorService authorService;

  @Test
  void createsAuthor() {
    Author author = new Author("Asha", "asha@example.com", "India");
    when(authorRepository.save(author)).thenReturn(author);

    Author saved = authorService.create(author);

    assertThat(saved).isSameAs(author);
    verify(authorRepository).save(author);
  }

  @Test
  void updatesExistingAuthor() {
    Author existing = new Author("Old", "old@example.com", "India");
    Author form = new Author("New", "new@example.com", "Canada");
    when(authorRepository.findById(1L)).thenReturn(Optional.of(existing));
    when(authorRepository.save(existing)).thenReturn(existing);

    Author updated = authorService.update(1L, form);

    assertThat(updated.getName()).isEqualTo("New");
    assertThat(updated.getEmail()).isEqualTo("new@example.com");
    assertThat(updated.getCountry()).isEqualTo("Canada");
    verify(authorRepository).save(existing);
  }

  @Test
  void throwsWhenAuthorMissing() {
    when(authorRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> authorService.findById(99L))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessageContaining("Author not found");
  }
}
