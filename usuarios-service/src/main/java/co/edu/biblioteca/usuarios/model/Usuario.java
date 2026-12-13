package co.edu.biblioteca.usuarios.model;

import jakarta.persistence.*;

/** Cuenta de acceso. Si el rol es LECTOR, apunta a su ficha de lector. */
@Entity
@Table(name = "usuarios")
public class Usuario {

    public enum Rol { ADMIN, BIBLIOTECARIO, LECTOR }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;

    @OneToOne
    @JoinColumn(name = "lector_id")
    private Lector lector;

    protected Usuario() { }

    public Usuario(String email, String passwordHash, Rol rol, Lector lector) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.lector = lector;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public Lector getLector() { return lector; }
}
