package com.example.app.bootstrap;

import com.example.app.author.Author;
import com.example.app.author.AuthorRepository;
import com.example.app.book.Book;
import com.example.app.book.BookRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

  private final AuthorRepository authorRepository;
  private final BookRepository bookRepository;

  public DataSeeder(AuthorRepository authorRepository, BookRepository bookRepository) {
    this.authorRepository = authorRepository;
    this.bookRepository = bookRepository;
  }

  @Override
  public void run(String... args) {
    if (authorRepository.count() > 0 || bookRepository.count() > 0) {
      return;
    }

    List<Author> authors = authorRepository.saveAll(List.of(
        new Author("Asha Menon", "asha.menon@example.com", "India"),
        new Author("Daniel Brooks", "daniel.brooks@example.com", "United States"),
        new Author("Meera Shah", "meera.shah@example.com", "India"),
        new Author("Oliver Smith", "oliver.smith@example.com", "United Kingdom"),
        new Author("Nora Lee", "nora.lee@example.com", "South Korea"),
        new Author("Carlos Rivera", "carlos.rivera@example.com", "Mexico"),
        new Author("Fatima Khan", "fatima.khan@example.com", "UAE"),
        new Author("Emma Wilson", "emma.wilson@example.com", "Canada"),
        new Author("Kenji Tanaka", "kenji.tanaka@example.com", "Japan"),
        new Author("Lina Duarte", "lina.duarte@example.com", "Brazil")
    ));

    bookRepository.saveAll(List.of(
        new Book("Spring in Practice", "978-1000000001", "Technology", 2021, authors.get(0)),
        new Book("Patterns of Java", "978-1000000002", "Technology", 2020, authors.get(1)),
        new Book("The Quiet Monsoon", "978-1000000003", "Fiction", 2018, authors.get(2)),
        new Book("Cloud Atlas Notes", "978-1000000004", "Technology", 2022, authors.get(3)),
        new Book("Seoul Stories", "978-1000000005", "Travel", 2019, authors.get(4)),
        new Book("Rivers and Roads", "978-1000000006", "Memoir", 2017, authors.get(5)),
        new Book("Desert Algorithms", "978-1000000007", "Technology", 2023, authors.get(6)),
        new Book("Northern Lights Guide", "978-1000000008", "Travel", 2021, authors.get(7)),
        new Book("Tokyo Systems", "978-1000000009", "Technology", 2024, authors.get(8)),
        new Book("Samba Nights", "978-1000000010", "Fiction", 2016, authors.get(9))
    ));
  }
}
