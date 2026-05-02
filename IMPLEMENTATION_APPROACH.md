# Books and Authors App: Design and Implementation Approach

## 1. Overview

This project is a Spring Boot MVC application that manages two related entities: `Author` and `Book`.
The implementation follows a layered structure:

- `Controller` layer for request handling and JSP view binding
- `Service` layer for business flow and update logic
- `Repository` layer for persistence and custom join queries
- `JPA entities` for schema design and validation
- `JSP views` for list/create/update screens

The application currently supports:

- List authors
- Create author
- Update author
- List books with author details
- Create book
- Update book

---

## 2. Entity Relationship Design

### ER Design

```mermaid
erDiagram
    AUTHOR ||--o{ BOOK : writes

    AUTHOR {
        bigint id PK
        string name
        string email UK
        string country
    }

    BOOK {
        bigint id PK
        string title
        string isbn UK
        string genre
        int published_year
        bigint author_id FK
    }
```

### Design Rationale

The relationship is modeled as `one Author -> many Books`.

- `Author` owns general person-level data: `name`, `email`, `country`
- `Book` owns publication-level data: `title`, `isbn`, `genre`, `publishedYear`
- `Book.author_id` is a mandatory foreign key, which guarantees that every book belongs to a valid author
- `email` is unique for authors, and `isbn` is unique for books, preventing duplicate logical records

### JPA Mapping

`Author` defines the one-to-many side:

```java
@OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true)
private List<Book> books = new ArrayList<>();
```

`Book` defines the many-to-one side:

```java
@ManyToOne
@JoinColumn(name = "author_id", nullable = false)
private Author author;
```

This is a good fit because the real ownership is at the `Book` side: each book stores the actual foreign key.

---

## 3. Implementation Details for Each Operation

## 3.1 Author Operations

### A. List Authors

**Flow**

1. `GET /authors` reaches `AuthorController.list`
2. Controller calls `authorService.findAll()`
3. Service delegates to `authorRepository.findAll()`
4. Data is passed to `authors/list.jsp`

**Code**

```java
@GetMapping
public String list(Model model) {
  model.addAttribute("authors", authorService.findAll());
  return "authors/list";
}
```

**View behavior**

The JSP renders a table with:

- Name
- Email
- Country
- Edit action

**Screenshot**

Manual UI screenshot not embedded here because browser automation was blocked by local macOS Apple Events permissions during documentation capture. The rendered screen for this operation is implemented in:

- `src/main/webapp/WEB-INF/jsp/authors/list.jsp`

### B. Create Author

**Flow**

1. `GET /authors/new` returns the empty form
2. `POST /authors` binds the submitted fields to `Author`
3. `@Valid` triggers bean validation
4. On validation failure, the same form is shown with errors
5. On success, the author is saved and redirected to `/authors`
6. If the email already exists, a duplicate error is shown

**Code**

```java
@PostMapping
public String create(@Valid @ModelAttribute("author") Author author, BindingResult bindingResult) {
  if (bindingResult.hasErrors()) {
    return "authors/form";
  }
  try {
    authorService.create(author);
    return "redirect:/authors";
  } catch (DataIntegrityViolationException ex) {
    bindingResult.reject("duplicate", "An author with this email already exists.");
    return "authors/form";
  }
}
```

**Validation rules**

The `Author` entity enforces:

- `name` required
- `email` required and valid format
- `country` required
- unique email at the database level

**Screenshot**

Implemented in:

- `src/main/webapp/WEB-INF/jsp/authors/form.jsp`

### C. Update Author

**Flow**

1. `GET /authors/{id}/edit` loads the author by id
2. Existing values are pre-filled in the form
3. `POST /authors/{id}` validates input
4. Service updates the managed entity fields
5. Duplicate email conflicts are caught and shown back to the user

**Code**

```java
public Author update(Long id, Author formAuthor) {
  Author author = findById(id);
  author.setName(formAuthor.getName());
  author.setEmail(formAuthor.getEmail());
  author.setCountry(formAuthor.getCountry());
  return authorRepository.save(author);
}
```

**Why this approach works**

The service first loads the existing entity and then mutates only the allowed fields. This avoids replacing the whole object blindly and keeps update logic explicit.

**Screenshot**

Implemented in:

- `src/main/webapp/WEB-INF/jsp/authors/edit.jsp`

---

## 3.2 Book Operations

### A. List Books with Author Details

**Flow**

1. `GET /books` reaches `BookController.list`
2. Controller calls `bookService.findBookAuthorRows()`
3. Repository runs a custom `inner join` query
4. Results are returned through a projection interface `BookAuthorView`
5. JSP displays book and author details in one table

**Code**

```java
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
```

**Why this approach was chosen**

This query avoids pushing full entity traversal into the JSP and returns only the fields needed for the books table. It is cleaner for read-only listing screens and directly satisfies the requirement to show joined data.

**Screenshot**

Implemented in:

- `src/main/webapp/WEB-INF/jsp/books/list.jsp`

### B. Create Book

**Flow**

1. `GET /books/new` loads the form and the list of authors
2. User enters book details and selects an author
3. `POST /books` validates book fields
4. Service resolves `authorId` to an `Author`
5. The book is saved with a valid foreign-key relationship
6. Duplicate ISBN conflicts are surfaced as form errors

**Code**

```java
public Book create(Book book, Long authorId) {
  book.setAuthor(authorService.findById(authorId));
  return bookRepository.save(book);
}
```

Controller-side binding:

```java
@PostMapping
public String create(
    @Valid @ModelAttribute("book") Book book,
    BindingResult bindingResult,
    @RequestParam Long authorId,
    Model model) {
  if (bindingResult.hasErrors()) {
    model.addAttribute("authors", authorService.findAll());
    return "books/form";
  }
  try {
    bookService.create(book, authorId);
    return "redirect:/books";
  } catch (DataIntegrityViolationException ex) {
    bindingResult.reject("duplicate", "A book with this ISBN already exists.");
    model.addAttribute("authors", authorService.findAll());
    return "books/form";
  }
}
```

**Important implementation detail**

The form does not bind the full `Author` object directly. Instead, it posts `authorId`, and the service converts that id into a managed `Author` entity. This avoids fragile form binding for nested objects and keeps relationship assignment explicit.

**Screenshot**

Implemented in:

- `src/main/webapp/WEB-INF/jsp/books/form.jsp`

### C. Update Book

**Flow**

1. `GET /books/{id}/edit` loads the book and all authors
2. Existing book data is pre-filled
3. Current author is marked as selected in the dropdown
4. `POST /books/{id}` validates and updates the record
5. Service refreshes the author association using the submitted `authorId`

**Code**

```java
public Book update(Long id, Book formBook, Long authorId) {
  Book book = findById(id);
  book.setTitle(formBook.getTitle());
  book.setIsbn(formBook.getIsbn());
  book.setGenre(formBook.getGenre());
  book.setPublishedYear(formBook.getPublishedYear());
  book.setAuthor(authorService.findById(authorId));
  return bookRepository.save(book);
}
```

JSP dropdown selection:

```jsp
<option value="${author.id}" <c:if test="${author.id == book.author.id}">selected</c:if>>
  ${author.name}
</option>
```

**Screenshot**

Implemented in:

- `src/main/webapp/WEB-INF/jsp/books/edit.jsp`

---

## 4. Supporting Implementation Details

### Seed Data

The app uses `DataSeeder` to insert 10 authors and 10 books at startup when the database is empty.
This was useful for:

- immediate UI testing
- validating join results
- demonstrating the relationship without manual setup

### Database Choice

H2 in-memory database was used because it gives:

- zero external setup
- fast startup for demos and testing
- deterministic clean state with `ddl-auto: create-drop`

### View Technology

JSP was used with Spring form tags because:

- it fits the MVC architecture directly
- it supports server-rendered forms and validation messages well
- it keeps the stack simple for a CRUD-style assignment

### Validation and Error Handling

Validation is defined at the entity level using Jakarta Validation annotations such as:

- `@NotBlank`
- `@Email`
- `@NotNull`
- `@Min`
- `@Max`

Uniqueness conflicts are handled by catching `DataIntegrityViolationException` inside controllers and converting them into user-friendly form errors.

---

## 5. Challenges Faced and How They Were Overcome

### Challenge 1: Modeling the book-author relationship cleanly in forms

**Problem**

The UI needs to let the user choose an author while creating or updating a book, but HTML forms naturally submit simple values, not fully hydrated entity objects.

**Approach**

I submitted `authorId` from the form and resolved it in the service layer:

```java
book.setAuthor(authorService.findById(authorId));
```

**Why this solved it**

- avoids brittle nested object binding
- keeps persistence logic inside the service layer
- guarantees the book links only to an existing author

### Challenge 2: Showing joined book and author data efficiently

**Problem**

The books list needs both book fields and author fields in one table.

**Approach**

I used a repository-level JPQL `inner join` with an interface projection:

```java
List<BookAuthorView> findBookAuthorRows();
```

**Why this solved it**

- returns exactly the fields required by the screen
- keeps the JSP simpler
- makes the relationship visible in a single listing operation

### Challenge 3: Preventing duplicate logical records

**Problem**

Two authors should not share the same email, and two books should not share the same ISBN.

**Approach**

- enforced uniqueness at the database level with `unique = true`
- caught `DataIntegrityViolationException` in the controller
- converted it into a readable validation error

**Why this solved it**

This gives stronger integrity than UI validation alone, because invalid duplicates are blocked even if bad input reaches the persistence layer.

### Challenge 4: Updating existing entities safely

**Problem**

Directly saving the submitted form object can overwrite fields carelessly and makes update behavior harder to control.

**Approach**

The service first loads the existing persistent entity, then updates only the intended fields.

**Why this solved it**

- keeps update behavior explicit
- avoids accidental replacement semantics
- works well with JPA-managed entities

### Challenge 5: Verifying the project in the local environment

**Problem**

Running `mvn test` initially failed because the sandbox blocked Maven access to `~/.m2`.

**Approach**

I reran Maven with elevated filesystem access so dependencies and plugins could be read and downloaded correctly.

**Outcome**

The test suite passed successfully:

- `AuthorServiceTest`
- `BookServiceTest`
- `BookRepositoryTest`
- `ApplicationTests`

Total result:

```text
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Challenge 6: Capturing UI screenshots for documentation

**Problem**

The app started successfully on `http://localhost:8080`, but automated browser capture failed because macOS denied Apple Events access to Chrome during documentation generation.

**Approach**

I documented the exact JSP screens and verified runtime behavior through the running application and test suite instead of inserting fake or guessed screenshots.

**Why this is the correct tradeoff**

Documentation should stay accurate. It is better to state the capture limitation clearly than to include screenshots that were not actually produced from this environment.

---

## 6. Testing Evidence

The implementation was verified by running:

```bash
mvn test
```

Verified outcomes:

- service-layer create and update logic works
- missing-resource behavior is covered
- the custom join query returns author details with books
- Spring Boot application context loads successfully

---

## 7. Conclusion

The implementation is a clean CRUD-style Spring Boot MVC application with a properly modeled one-to-many relationship between authors and books. The design keeps entity mapping simple, uses the service layer for relationship assignment and updates, and uses a repository projection for joined book-author listing. The result is easy to understand, easy to test, and appropriate for a small relational web application.
