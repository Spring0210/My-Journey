package com.myjourney.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import static com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY;
import jakarta.persistence.*;

@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @JsonProperty(access = WRITE_ONLY)
    @Column(nullable = true)  // null for Google OAuth users who have no password
    private String password;

    @JsonProperty(access = WRITE_ONLY)
    @Column(unique = true)
    private String email;

    @Column
    private String avatar;

    // Google OAuth2 subject ID — null for password-based users
    @Column(name = "google_id", unique = true)
    private String googleId;

    // IANA timezone id reported by the user's browser (e.g. "Asia/Shanghai").
    // Null until the web app syncs it; see UserDateService for the fallback.
    @Column(length = 64)
    private String timezone;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public String getGoogleId() { return googleId; }
    public void setGoogleId(String googleId) { this.googleId = googleId; }

    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
}
