package com.example.minitodo.todo;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TodoService {

  private final TodoRepository repo;

  public TodoService(TodoRepository repo) {
    this.repo = repo;
  }

  @Transactional(readOnly = true)
  public List<Todo> list() {
    return repo.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
  }

  public Todo create(String title) {
    Todo todo = new Todo(title);
    return repo.save(todo);
  }

  public Todo toggle(Long id) {
    Todo todo = repo.findById(id).orElseThrow(() -> new EntityNotFoundException("Todo not found: " + id));
    todo.setCompleted(!todo.isCompleted());
    return todo;
  }

  public void delete(Long id) {
    if (!repo.existsById(id)) {
      throw new EntityNotFoundException("Todo not found: " + id);
    }
    repo.deleteById(id);
  }
}
