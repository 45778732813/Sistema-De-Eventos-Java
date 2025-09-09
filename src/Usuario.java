import java.io.Serializable;
import java.time.LocalDate;

public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L; // <-- LINHA ADICIONADA PARA CORRIGIR O AVISO

    private String nome;
    private String email;
    private LocalDate dataNascimento;
    private String cidade;

    public Usuario(String nome, String email, LocalDate dataNascimento, String cidade) {
        this.nome = nome;
        this.email = email;
        this.dataNascimento = dataNascimento;
        this.cidade = cidade;
    }

    // ... getters e setters ...
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
}