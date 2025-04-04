package habittracker.taskservice.mainapp.model.task;

import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode
public class CategoryManager {
    public List<Task> filterTasksByCategory(List<Task> tasks, String category) {
        return tasks.stream()
                .filter(task -> (category == null && task.getCategory() == null)
                        || (category != null && category.equalsIgnoreCase(task.getCategory())))
                .toList();
    }
}

