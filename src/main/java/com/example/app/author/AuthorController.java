package com.example.app.author;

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

@Controller
@RequestMapping("/authors")
public class AuthorController {

  private final AuthorService authorService;

  public AuthorController(AuthorService authorService) {
    this.authorService = authorService;
  }

  @GetMapping
  public String list(Model model) {
    model.addAttribute("authors", authorService.findAll());
    return "authors/list";
  }

  @GetMapping("/new")
  public String createForm(Model model) {
    model.addAttribute("author", new Author());
    return "authors/form";
  }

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

  @GetMapping("/{id}/edit")
  public String editForm(@PathVariable Long id, Model model) {
    model.addAttribute("author", authorService.findById(id));
    return "authors/edit";
  }

  @PostMapping("/{id}")
  public String update(
      @PathVariable Long id,
      @Valid @ModelAttribute("author") Author author,
      BindingResult bindingResult) {
    if (bindingResult.hasErrors()) {
      return "authors/edit";
    }
    try {
      authorService.update(id, author);
      return "redirect:/authors";
    } catch (DataIntegrityViolationException ex) {
      bindingResult.reject("duplicate", "An author with this email already exists.");
      return "authors/edit";
    }
  }
}
