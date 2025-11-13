package group19.getrich.Models;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "sessions")
@Data
public class Session {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "home_currency")
    private String homeCurrency;

    @Column(name = "location_currency")
    private String locationCurrency;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    // ---- One-to-Many with SessionMember (non-owning) ----
    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SessionMember> members = new ArrayList<>();
}
