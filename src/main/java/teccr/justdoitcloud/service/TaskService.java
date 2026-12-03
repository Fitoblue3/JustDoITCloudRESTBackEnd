package teccr.justdoitcloud.service;

import org.springframework.stereotype.Service;
import teccr.justdoitcloud.data.Task;
import teccr.justdoitcloud.data.User;
import teccr.justdoitcloud.exceptions.ForbiddenTaskAccessException;
import teccr.justdoitcloud.repository.TaskRepository;
import teccr.justdoitcloud.service.external.taskgenerator.TaskGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskGenerator taskGenerator;

    public TaskService(TaskRepository taskRepository,
                       TaskGenerator taskGenerator) {
        this.taskRepository = taskRepository;
        this.taskGenerator = taskGenerator;
    }

    public List<Task> getTasksForUser(User user) {
        return taskRepository.findByUserId(user.getId());
    }

    public Task addTaskToUser(User user, Task task) {
        task.setUserId(user.getId());
        task.setCreatedAt(LocalDateTime.now());
        return taskRepository.save(task);
    }

    public Task autogenerateTaskForUser(User user) {
        Task task = taskGenerator.generateTask();
        if (task == null) {
            throw new RuntimeException("No se pudo generar la tarea automáticamente");
        }

        task.setUserId(user.getId());
        task.setCreatedAt(LocalDateTime.now());

        return taskRepository.save(task);
    }

    public Optional<Task> getTaskByIdForUser(Long userId, Long id){
        if (id == null || id < 0 || userId < 0) {
            return Optional.empty();
        }
        return taskRepository.findById(id)
                .filter(task -> userId.equals(task.getUserId()));
    }

     public Task updateTaskFieldsForUser(Long userId, Long id, Task updatedTask){
        return taskRepository.findById(id)
                .map(existingTask -> {
                    if (!userId.equals(existingTask.getUserId())) {
                        throw new ForbiddenTaskAccessException("Task does not belong to user: " + userId);
                    }
                    if (updatedTask.getDescription() != null && !updatedTask.getDescription().trim().isEmpty()) {
                        existingTask.setDescription(updatedTask.getDescription().trim());
                    }
                    if (updatedTask.getStatus() != null) {
                        existingTask.setStatus(updatedTask.getStatus());
                    }
                    return taskRepository.save(existingTask);
                })
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + id));
    }

    public void deleteTaskByIdForUser(Long userId, Long id) {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + id));

        if (!userId.equals(existingTask.getUserId())) {
            throw new ForbiddenTaskAccessException("Task does not belong to user: " + userId);
        }

        taskRepository.deleteById(id);
    }
}
