<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
  <title>Books</title>
  <link rel="stylesheet" href="/css/styles.css">
</head>
<body>
<div class="shell">
  <header class="topbar">
    <div>
      <h1>Books</h1>
      <p>Book records joined with author details.</p>
    </div>
    <nav>
      <a href="/books" class="active">Books</a>
      <a href="/authors">Authors</a>
      <a href="/books/new" class="button">Add Book</a>
    </nav>
  </header>

  <section class="panel">
    <table>
      <thead>
      <tr>
        <th>Title</th>
        <th>ISBN</th>
        <th>Genre</th>
        <th>Year</th>
        <th>Author</th>
        <th>Country</th>
        <th>Action</th>
      </tr>
      </thead>
      <tbody>
      <c:forEach var="book" items="${books}">
        <tr>
          <td>${book.title}</td>
          <td>${book.isbn}</td>
          <td>${book.genre}</td>
          <td>${book.publishedYear}</td>
          <td>${book.authorName}</td>
          <td>${book.authorCountry}</td>
          <td><a class="link" href="/books/${book.bookId}/edit">Edit</a></td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </section>
</div>
</body>
</html>
