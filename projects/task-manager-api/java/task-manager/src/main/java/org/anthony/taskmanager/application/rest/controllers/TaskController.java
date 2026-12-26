package org.anthony.taskmanager.application.rest.controllers;

import org.anthony.taskmanager.application.rest.dto.PageDto;
import org.anthony.taskmanager.application.rest.dto.task.ResponseTaskDto;
import org.anthony.taskmanager.application.rest.dto.task.UpsertTaskDto;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/tasks")
public interface TaskController {

    @GetMapping("/{id}")
    ResponseTaskDto getTaskById(
        @PathVariable Long id
    );

    @GetMapping
    PageDto<ResponseTaskDto> getTasks(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    );

    @PostMapping
    ResponseTaskDto createTask(
        @RequestBody UpsertTaskDto taskDto
    );

    @PutMapping("/{id}")
    ResponseTaskDto updateTask(
        @PathVariable Long id,
        @RequestBody UpsertTaskDto taskDto
    );

    @PatchMapping("/{id}/complete")
    ResponseTaskDto completeTask(
        @PathVariable Long id
    );

    @DeleteMapping("/{id}")
    void deleteTask(
        @PathVariable Long id
    );
}
