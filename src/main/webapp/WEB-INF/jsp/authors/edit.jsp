<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html>
<head>
  <title>Edit Author</title>
  <link rel="stylesheet" href="/css/styles.css">
</head>
<body>
<div class="shell narrow">
  <header class="topbar">
    <div>
      <h1>Edit Author</h1>
      <p>Update author details.</p>
    </div>
    <nav>
      <a href="/books">Books</a>
      <a href="/authors">Authors</a>
    </nav>
  </header>

  <section class="panel">
    <form:form modelAttribute="author" method="post" action="/authors/${author.id}" cssClass="form">
      <form:errors path="*" cssClass="error" element="div"/>
      <label>
        Name
        <form:input path="name"/>
        <form:errors path="name" cssClass="field-error"/>
      </label>
      <label>
        Email
        <form:input path="email" type="email"/>
        <form:errors path="email" cssClass="field-error"/>
      </label>
      <label>
        Country
        <form:input path="country"/>
        <form:errors path="country" cssClass="field-error"/>
      </label>
      <div class="actions">
        <button type="submit">Update Author</button>
        <a href="/authors">Cancel</a>
      </div>
    </form:form>
  </section>
</div>
</body>
</html>
