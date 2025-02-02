package habittracker.taskservice.mainapp.model.task;

import java.util.List;

public class CategoryManager {
    public List<Task> filterTasksByCategory(List<Task> tasks, String category) {
        return tasks.stream()
                .filter(task -> task.getCategory().equalsIgnoreCase(category))
                .toList();
    }
}

