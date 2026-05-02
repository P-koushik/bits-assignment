package com.example.app.book;

import com.example.app.author.AuthorService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/books")
public class BookController {

  private final BookService bookService;
  private final AuthorService authorService;

  public BookController(BookService bookService, AuthorService authorService) {
    this.bookService = bookService;
    this.authorService = authorService;
  }

  @GetMapping
  public String list(Model model) {
    model.addAttribute("books", bookService.findBookAuthorRows());
    return "books/list";
  }

  @GetMapping("/new")
  public String createForm(Model model) {
    model.addAttribute("book", new Book());
    model.addAttribute("authors", authorService.findAll());
    return "books/form";
  }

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

  @GetMapping("/{id}/edit")
  public String editForm(@PathVariable Long id, Model model) {
    model.addAttribute("book", bookService.findById(id));
    model.addAttribute("authors", authorService.findAll());
    return "books/edit";
  }

  @PostMapping("/{id}")
  public String update(
      @PathVariable Long id,
      @Valid @ModelAttribute("book") Book book,
      BindingResult bindingResult,
      @RequestParam Long authorId,
      Model model) {
    if (bindingResult.hasErrors()) {
      model.addAttribute("authors", authorService.findAll());
      return "books/edit";
    }
    try {
      bookService.update(id, book, authorId);
      return "redirect:/books";
    } catch (DataIntegrityViolationException ex) {
      bindingResult.reject("duplicate", "A book with this ISBN already exists.");
      model.addAttribute("authors", authorService.findAll());
      return "books/edit";
    }
  }
}
