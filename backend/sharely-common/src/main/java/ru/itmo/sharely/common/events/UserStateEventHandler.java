package ru.itmo.sharely.common.events;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.security.UserStateRepository;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
@ConditionalOnProperty(name = "sharely.security.remote-user-state", havingValue = "true")
public class UserStateEventHandler implements EventHandler {

    public static final String USER_STATE = "USER_STATE";

    private final UserStateRepository states;

    @Override
    public boolean supports(String type) {
        return USER_STATE.equals(type);
    }

    @Override
    public void handle(IncomingEvent event) {
        states.save(event.number("user_id"), event.text("role"), Boolean.TRUE.equals(event.payload().get("blocked")));
    }
}
