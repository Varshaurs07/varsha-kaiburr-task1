package com.varsha.kaiburr.taskservice.service;

import com.varsha.kaiburr.taskservice.model.Task;
import com.varsha.kaiburr.taskservice.model.TaskExecution;
import com.varsha.kaiburr.taskservice.repo.TaskRepository;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {
    private final TaskRepository repo;
    private final CommandValidator validator;

    public TaskService(TaskRepository repo, CommandValidator validator) {
        this.repo = repo;
        this.validator = validator;
    }

    public List<Task> findAll() { return repo.findAll(); }
    public Optional<Task> findById(String id) { return repo.findById(id); }
    public List<Task> findByName(String name) { return repo.findByNameContainingIgnoreCase(name); }
    public Task upsert(Task task) {
        validator.validate(task.getCommand());
        return repo.save(task);
    }
    public void delete(String id) { repo.deleteById(id); }

    public TaskExecution execute(String id) throws Exception {
        Task task = repo.findById(id).orElseThrow(() -> new RuntimeException("Task not found"));
        validator.validate(task.getCommand());

        Date start = new Date();
        ProcessBuilder pb = new ProcessBuilder("cmd", "/c", task.getCommand());
        pb.redirectErrorStream(true);
        Process p = pb.start();

        StringBuilder output = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null) {
                output.append(line).append(System.lineSeparator());
            }
        }
        int exit = p.waitFor();
        Date end = new Date();

        TaskExecution exec = new TaskExecution(start, end, "ExitCode=" + exit + "\n" + output.toString().trim());
        task.getTaskExecutions().add(exec);
        repo.save(task);
        return exec;
    }
}
