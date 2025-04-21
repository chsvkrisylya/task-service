package habittracker.taskservice.mainapp.model.task;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import habittracker.taskservice.mainapp.model.pomodoro.Pomodoro;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "task")
@Builder
@AllArgsConstructor
@ToString
@EqualsAndHashCode
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name")
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "status")
    private Status status;

    @Column(name = "category")
    private String category;

    @Column(name = "time_added")
    private String timeAdded;

    @Column(name = "pomodoro_count")
    private int pomodoroCount;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "stop_date")
    private LocalDateTime stopDate;

    @Column(name = "work_duration")
    private int workDuration;

    @Column(name = "break_duration_first")
    private int breakDurationFirst;

    @Column(name = "break_duration_second")
    private int breakDurationSecond;

    @Column(name = "chill_duration")
    private int chillDuration;

    @Column(name = "n_cycles")
    private int nCycles;

    @Column(name = "num_of_cycles_for_chill_period")
    private int numOfCyclesForChillPeriod;

    @Column(name = "user_id")
    private Long userId;

    @Builder.Default
    @JsonManagedReference
    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Pomodoro> pomodoros = new ArrayList<>();
}
