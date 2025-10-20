package com.varsha.kaiburr.taskservice.repo;

import com.varsha.kaiburr.taskservice.model.Task;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface TaskRepository extends MongoRepository<Task, String> {
    List<Task> findByNameContainingIgnoreCase(String name);
}
