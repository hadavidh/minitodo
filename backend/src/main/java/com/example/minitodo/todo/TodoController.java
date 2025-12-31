package com.example.minitodo.todo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

  private final TodoService service;

  public TodoController(TodoService service) {
    this.service = service;
  }

  @GetMapping
  public List<Todo> list() {
    return service.list();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Todo create(@Valid @RequestBody CreateTodoRequest req) {
    return service.create(req.title());
  }

  @PostMapping("/{id}/toggle")
  public Todo toggle(@PathVariable Long id) {
    return service.toggle(id);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    service.delete(id);
  }

  public record CreateTodoRequest(@NotBlank String title) {
  }
}
