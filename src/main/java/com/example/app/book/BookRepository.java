package com.example.app.book;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BookRepository extends JpaRepository<Book, Long> {

  @Query("""
      select b.id as bookId,
             b.title as title,
             b.isbn as isbn,
             b.genre as genre,
             b.publishedYear as publishedYear,
             a.name as authorName,
             a.country as authorCountry
      from Book b
      inner join b.author a
      order by b.title
      """)
  List<BookAuthorView> findBookAuthorRows();
}
