import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Evento implements Serializable {

    private static final long serialVersionUID = 1L; // Esta é a linha que corrige o aviso

    private String nome;
    private String endereco;
    private String cidade;
    private String categoria;
    private LocalDateTime horario;
    private String descricao;
    private List<Usuario> participantes;

    public Evento(String nome, String endereco, String cidade, String categoria, LocalDateTime horario, String descricao) {
        this.nome = nome;
        this.endereco = endereco;
        this.cidade = cidade;
        this.categoria = categoria;
        this.horario = horario;
        this.descricao = descricao;
        this.participantes = new ArrayList<>();
    }

    public String getStatus() {
        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime horarioFim = this.horario.plusHours(2);
        if (this.horario.isAfter(agora)) {
            return "Próximo";
        } else if (agora.isBefore(horarioFim)) {
            return "Acontecendo Agora";
        } else {
            return "Já Ocorrido";
        }
    }
    
    public void adicionarParticipante(Usuario usuario) { this.participantes.add(usuario); }
    public void removerParticipante(Usuario usuario) { this.participantes.remove(usuario); }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public LocalDateTime getHorario() { return horario; }
    public void setHorario(LocalDateTime horario) { this.horario = horario; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public List<Usuario> getParticipantes() { return participantes; }
    public void setParticipantes(List<Usuario> participantes) { this.participantes = participantes; }
}