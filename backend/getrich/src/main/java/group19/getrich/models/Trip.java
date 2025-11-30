package group19.getrich.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trips")
@Data
public class Trip {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "date_time")
    private LocalDateTime dateTime;

    @Column(name = "home_currency")
    private String homeCurrency;

    @Column(name = "location_currency")
    private String locationCurrency;

    @Column(name = "description")
    private String description;

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Member> members = new ArrayList<>();

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Expense> expenses = new ArrayList<>();

    public void addMember(Member m) {
        if (m == null) return;
        if (members == null) members = new ArrayList<>();
        if (!members.contains(m)) {
            members.add(m);
        }
        m.setTrip(this);
    }

    public void removeMember(Member m) {
        if (m == null || members == null) return;
        if (members.remove(m)) {
            m.setTrip(null);
        }
    }

}
