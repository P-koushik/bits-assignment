<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
  <title>Authors</title>
  <link rel="stylesheet" href="/css/styles.css">
</head>
<body>
<div class="shell">
  <header class="topbar">
    <div>
      <h1>Authors</h1>
      <p>Manage author records.</p>
    </div>
    <nav>
      <a href="/books">Books</a>
      <a href="/authors" class="active">Authors</a>
      <a href="/authors/new" class="button">Add Author</a>
    </nav>
  </header>

  <section class="panel">
    <table>
      <thead>
      <tr>
        <th>Name</th>
        <th>Email</th>
        <th>Country</th>
        <th>Action</th>
      </tr>
      </thead>
      <tbody>
      <c:forEach var="author" items="${authors}">
        <tr>
          <td>${author.name}</td>
          <td>${author.email}</td>
          <td>${author.country}</td>
          <td><a class="link" href="/authors/${author.id}/edit">Edit</a></td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </section>
</div>
</body>
</html>
