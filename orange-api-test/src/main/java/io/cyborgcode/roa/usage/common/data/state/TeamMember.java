package io.cyborgcode.roa.usage.common.data.state;

import io.cyborgcode.roa.usage.api.authentication.OrangeHrmSession;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;

/** Ownership data for an auxiliary employee and optional account. */
@Getter
public final class TeamMember {
    private final String marker;
    private int employee;
    private int account;
    @Getter(AccessLevel.NONE)
    private OrangeHrmSession session;

    TeamMember(String marker) {
        this.marker = marker;
    }

    public void recordEmployee(int id) {
        employee = id;
    }

    public void recordAccount(int id) {
        account = id;
    }

    public void recordSession(OrangeHrmSession session) {
        this.session = session;
    }

    public OrangeHrmSession session() {
        return Objects.requireNonNull(session, "Supervisor must be signed in");
    }
}
