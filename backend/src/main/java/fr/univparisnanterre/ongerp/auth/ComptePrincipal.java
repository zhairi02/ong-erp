package fr.univparisnanterre.ongerp.auth;

import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

public class ComptePrincipal extends User {
    private final long id;
    private final long organisationId;
    private final int revision;

    public ComptePrincipal(long id, long organisationId, int revision, String identifiant,
                           String hash, boolean actif, List<String> roles) {
        super(identifiant, hash, actif, true, true, true,
                roles.stream().map(role -> new SimpleGrantedAuthority("ROLE_" + role)).toList());
        this.id = id;
        this.organisationId = organisationId;
        this.revision = revision;
    }

    public long id() { return id; }
    public long organisationId() { return organisationId; }
    public int revision() { return revision; }
}
