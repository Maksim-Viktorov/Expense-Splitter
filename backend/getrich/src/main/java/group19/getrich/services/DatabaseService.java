package group19.getrich.Services;

import java.math.BigDecimal;
import java.util.List;

import group19.getrich.Models.Session;
import group19.getrich.Models.SessionMember;
import group19.getrich.Models.User;
import group19.getrich.Repositories.SessionMemberRepository;
import group19.getrich.Repositories.SessionRepository;
import group19.getrich.Repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

//@Service
@Transactional
@RequiredArgsConstructor
public class DatabaseService {
    public class NicknameAmount {
        public String nickname;
        public BigDecimal amount;

        public NicknameAmount(String nickname, BigDecimal amount) {
            this.nickname = nickname;
            this.amount = amount;
        }
    }

    private final UserRepository userRepo;
    private final SessionRepository sessionRepo;
    private final SessionMemberRepository memberRepo;

    @Transactional
    public void addUser(String username) {
        if (userRepo.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }
        User user = new User();
        user.setUsername(username);
        userRepo.saveAndFlush(user);  // CRITICAL: forces immediate DB write
    }

    public Long newSession(String username, String home, String location, List<String> nicks) {
        if (nicks == null || nicks.isEmpty()) {
            throw new IllegalArgumentException("At least one nickname required");
        }

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Session oldSession = sessionRepo.findByUserUsername(username).orElse(null);
        if (oldSession != null) {
            sessionRepo.delete(oldSession);
            sessionRepo.flush();
        }
        Session session = new Session();
        session.setUser(user);
        session.setHomeCurrency(home);
        session.setLocationCurrency(location);

        for (String nick : nicks) {
            SessionMember member = new SessionMember();
            member.setSession(session);
            member.setNickname(nick);
            member.setAmount(BigDecimal.ZERO);
            session.getMembers().add(member);
        }
        sessionRepo.save(session);
        sessionRepo.flush();
        return session.getId();
    }

    public void addPayment(String username, String nick, BigDecimal amt) {
        if (amt.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Amount must be > 0");
        Session s = sessionRepo.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        SessionMember m = memberRepo.findBySessionAndNickname(s, nick)
                .orElseThrow(() -> new IllegalArgumentException("Nickname not found"));
        m.setAmount(m.getAmount().add(amt));
        memberRepo.save(m);
    }

    public List<NicknameAmount> getSessionMembers(String username) {
        Session s = sessionRepo.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<SessionMember> members = memberRepo.findAllBySessionUserUsername(username);
        return members.stream()
                .map(m -> new NicknameAmount(m.getNickname(), m.getAmount()))
                .toList();
    }

    public String getHomeCurrency(String username) {
        Session s = sessionRepo.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return s.getHomeCurrency();
    }

    public String getLocationCurrency(String username) {
        Session s = sessionRepo.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return s.getLocationCurrency();
    }
}
