package com.example.app.author;

import com.example.app.common.ResourceNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthorService {

  private final AuthorRepository authorRepository;

  public AuthorService(AuthorRepository authorRepository) {
    this.authorRepository = authorRepository;
  }

  @Transactional(readOnly = true)
  public List<Author> findAll() {
    return authorRepository.findAll();
  }

  @Transactional(readOnly = true)
  public Author findById(Long id) {
    return authorRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Author not found: " + id));
  }

  public Author create(Author author) {
    return authorRepository.save(author);
  }

  public Author update(Long id, Author formAuthor) {
    Author author = findById(id);
    author.setName(formAuthor.getName());
    author.setEmail(formAuthor.getEmail());
    author.setCountry(formAuthor.getCountry());
    return authorRepository.save(author);
  }
}
