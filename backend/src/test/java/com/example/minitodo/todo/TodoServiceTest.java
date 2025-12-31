package com.example.minitodo.todo;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TodoServiceTest {

  @Test
  void create_calls_repo_save() {
    TodoRepository repo = mock(TodoRepository.class);
    TodoService service = new TodoService(repo);

    when(repo.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Todo created = service.create("Buy milk");

    verify(repo, times(1)).save(any(Todo.class));
    assertThat(created.getTitle()).isEqualTo("Buy milk");
    assertThat(created.isCompleted()).isFalse();
  }

  @Test
  void toggle_inverts_completed() {
    TodoRepository repo = mock(TodoRepository.class);
    TodoService service = new TodoService(repo);

    Todo todo = new Todo("Task");
    when(repo.findById(1L)).thenReturn(Optional.of(todo));

    Todo updated = service.toggle(1L);

    assertThat(updated.isCompleted()).isTrue();
  }

  @Test
  void delete_unknown_id_throws() {
    TodoRepository repo = mock(TodoRepository.class);
    TodoService service = new TodoService(repo);

    when(repo.existsById(99L)).thenReturn(false);

    assertThatThrownBy(() -> service.delete(99L))
        .isInstanceOf(jakarta.persistence.EntityNotFoundException.class);

    verify(repo, never()).deleteById(anyLong());
  }
}
