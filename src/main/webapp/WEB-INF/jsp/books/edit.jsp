<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html>
<head>
  <title>Edit Book</title>
  <link rel="stylesheet" href="/css/styles.css">
</head>
<body>
<div class="shell narrow">
  <header class="topbar">
    <div>
      <h1>Edit Book</h1>
      <p>Update book details.</p>
    </div>
    <nav>
      <a href="/books">Books</a>
      <a href="/authors">Authors</a>
    </nav>
  </header>

  <section class="panel">
    <form:form modelAttribute="book" method="post" action="/books/${book.id}" cssClass="form">
      <form:errors path="*" cssClass="error" element="div"/>
      <label>
        Title
        <form:input path="title"/>
        <form:errors path="title" cssClass="field-error"/>
      </label>
      <label>
        ISBN
        <form:input path="isbn"/>
        <form:errors path="isbn" cssClass="field-error"/>
      </label>
      <label>
        Genre
        <form:input path="genre"/>
        <form:errors path="genre" cssClass="field-error"/>
      </label>
      <label>
        Published Year
        <form:input path="publishedYear" type="number"/>
        <form:errors path="publishedYear" cssClass="field-error"/>
      </label>
      <label>
        Author
        <select name="authorId" required>
          <c:forEach var="author" items="${authors}">
            <option value="${author.id}" <c:if test="${author.id == book.author.id}">selected</c:if>>${author.name}</option>
          </c:forEach>
        </select>
      </label>
      <div class="actions">
        <button type="submit">Update Book</button>
        <a href="/books">Cancel</a>
      </div>
    </form:form>
  </section>
</div>
</body>
</html>
