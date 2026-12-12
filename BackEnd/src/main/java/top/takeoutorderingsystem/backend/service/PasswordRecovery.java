package top.takeoutorderingsystem.backend.service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import top.takeoutorderingsystem.backend.pojo.User;
import top.takeoutorderingsystem.backend.repository.UserRepo;
import top.takeoutorderingsystem.backend.util.PasswordHash;

@Service
public class PasswordRecovery {
    private record Challenge(String code, String salt, Instant issued, int attempts) {}
    private final ConcurrentHashMap<Integer, Challenge> challenges = new ConcurrentHashMap<>();
    private final UserRepo users;
    private final EmailService mail;

    public PasswordRecovery(UserRepo users, EmailService mail) {
        this.users = users;
        this.mail = mail;
    }

    public void send(String email) {
        User user = users.findByEmail(email);
        if (user == null || !Integer.valueOf(0).equals(user.getDeleted())) return;
        Instant now = Instant.now();
        challenges.values().removeIf(c -> !now.isBefore(c.issued().plus(Duration.ofMinutes(5))));
        Challenge next = new Challenge(mail.sendVerificationCode(), user.getPassSalt(), now, 5);
        Challenge active = challenges.compute(user.getId(), (id, old) ->
                old != null && now.isBefore(old.issued().plusSeconds(60)) ? old : next);
        if (active != next) return;
        try {
            mail.sendSimpleEmail(user.getEmail(), "点餐系统密码重置",
                    "您的验证码为 " + next.code() + "，5 分钟内有效。若非本人申请，请忽略。");
        } catch (MailException e) {
            challenges.remove(user.getId(), next);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "邮件服务暂时不可用");
        }
    }

    public void reset(String email, String code, String password) {
        User user = users.findByEmail(email);
        AtomicBoolean accepted = new AtomicBoolean();
        if (user != null && Integer.valueOf(0).equals(user.getDeleted())) {
            challenges.computeIfPresent(user.getId(), (id, challenge) -> {
                if (!Instant.now().isBefore(challenge.issued().plus(Duration.ofMinutes(5)))
                        || !challenge.salt().equals(user.getPassSalt())) return null;
                if (challenge.attempts() == 0) return challenge;
                if (!challenge.code().equals(code)) {
                    return new Challenge(challenge.code(), challenge.salt(), challenge.issued(), challenge.attempts() - 1);
                }
                accepted.set(true);
                return null;
            });
        }
        if (!accepted.get()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "验证码错误或已过期");
        PasswordHash hash = PasswordHash.create(password);
        user.setPassword(hash.value());
        user.setPassSalt(hash.salt());
        users.save(user);
    }
}
