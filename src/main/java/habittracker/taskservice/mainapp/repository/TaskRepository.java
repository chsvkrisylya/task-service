package habittracker.taskservice.mainapp.repository;

import habittracker.taskservice.mainapp.model.task.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface TaskRepository extends JpaRepository<Task, Integer> {

    Optional<Task> findTaskByName(String name);
}
