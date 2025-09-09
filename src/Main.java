import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static List<Usuario> usuarios = new ArrayList<>();
    private static List<Evento> eventos = new ArrayList<>();
    private static Usuario usuarioLogado = null;

    private static final String ADMIN_EMAIL = "admin@dev.com";

    public static void main(String[] args) {
        
        carregarDados();
        
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            if (usuarioLogado == null) {
                // --- MENU DESLOGADO ---
                System.out.println("\n--- Bem-vindo(a) ao Sistema de Eventos ---");
                System.out.println("1. Login / Identificar-se");
                System.out.println("2. Cadastrar-se como Novo Usuário");
                System.out.println("0. Sair");
                System.out.print("Escolha uma opção: ");
                
                try {
                    int opcao = Integer.parseInt(scanner.nextLine().trim());
                    switch (opcao) {
                        case 1: fazerLogin(scanner); break;
                        case 2: cadastrarUsuario(scanner); break;
                        case 0: salvarDados(); System.out.println("Saindo..."); scanner.close(); return;
                        default: System.out.println("Opção inválida."); break;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Entrada inválida. Digite um número.");
                }
            } else {
                // --- LÓGICA DE MENUS SEPARADOS ---
                boolean isAdmin = usuarioLogado.getEmail().equalsIgnoreCase(ADMIN_EMAIL);
                
                if (isAdmin) {
                    // --- MENU DE ADMINISTRADOR ---
                    System.out.println("\n--- Menu Principal (Admin) ---");
                    System.out.println("Usuário: " + usuarioLogado.getNome());
                    System.out.println("---------------------------------------------");
                    System.out.println("1. Cadastrar Novo Evento");
                    System.out.println("2. Editar Evento");
                    System.out.println("3. Editar Usuário");
                    System.out.println("4. Ver Eventos");
                    System.out.println("5. Eventos Confirmados");
                    System.out.println("6. Cancelar Presença");
                    System.out.println("7. Logout / Trocar Usuário");
                    System.out.println("0. Sair");
                    System.out.print("Escolha uma opção: ");

                    try {
                        int opcao = Integer.parseInt(scanner.nextLine().trim());
                        switch (opcao) {
                            case 1: cadastrarEvento(scanner); break;
                            case 2: editarEvento(scanner); break;
                            case 3: editarUsuario(scanner); break;
                            case 4: listarEventos(scanner); break;
                            case 5: verMeusEventos(scanner); break;
                            case 6: cancelarPresenca(scanner); break;
                            case 7: fazerLogout(); break;
                            case 0: salvarDados(); System.out.println("Saindo..."); scanner.close(); return;
                            default: System.out.println("Opção inválida."); break;
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Entrada inválida. Digite um número.");
                    }
                } else {
                    // --- MENU DE USUÁRIO COMUM ---
                    System.out.println("\n--- Menu Principal ---");
                    System.out.println("Usuário: " + usuarioLogado.getNome());
                    System.out.println("---------------------------------------------");
                    System.out.println("1. Ver Eventos");
                    System.out.println("2. Eventos Confirmados");
                    System.out.println("3. Cancelar Presença");
                    System.out.println("4. Logout / Trocar Usuário");
                    System.out.println("0. Sair");
                    System.out.print("Escolha uma opção: ");

                    try {
                        int opcao = Integer.parseInt(scanner.nextLine().trim());
                        switch (opcao) {
                            case 1: listarEventos(scanner); break;
                            case 2: verMeusEventos(scanner); break;
                            case 3: cancelarPresenca(scanner); break;
                            case 4: fazerLogout(); break;
                            case 0: salvarDados(); System.out.println("Saindo..."); scanner.close(); return;
                            default: System.out.println("Opção inválida."); break;
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Entrada inválida. Digite um número.");
                    }
                }
            }
        }
    }

    // --- MÉTODOS DE PERSISTÊNCIA ---
    private static void salvarDados() { try (ObjectOutputStream oosUsers = new ObjectOutputStream(new FileOutputStream("users.data"))) { oosUsers.writeObject(usuarios); } catch (IOException e) { System.out.println("Erro ao salvar dados dos usuários: " + e.getMessage()); } try (ObjectOutputStream oosEvents = new ObjectOutputStream(new FileOutputStream("events.data"))) { oosEvents.writeObject(eventos); } catch (IOException e) { System.out.println("Erro ao salvar dados dos eventos: " + e.getMessage()); } System.out.println("\nDados salvos com sucesso."); }
    @SuppressWarnings("unchecked")
    private static void carregarDados() { try (ObjectInputStream oisUsers = new ObjectInputStream(new FileInputStream("users.data"))) { usuarios = (List<Usuario>) oisUsers.readObject(); } catch (FileNotFoundException e) { /* Silencioso */ } catch (IOException | ClassNotFoundException e) { System.out.println("Erro ao carregar dados dos usuários: " + e.getMessage()); } try (ObjectInputStream oisEvents = new ObjectInputStream(new FileInputStream("events.data"))) { eventos = (List<Evento>) oisEvents.readObject(); } catch (FileNotFoundException e) { /* Silencioso */ } catch (IOException | ClassNotFoundException e) { System.out.println("Erro ao carregar dados dos eventos: " + e.getMessage()); } }
    
    // --- MÉTODOS DE LOGIN E CADASTRO ---
    private static void fazerLogin(Scanner scanner) { System.out.println("\n--- Login do Usuário ---"); if (usuarios.isEmpty()) { System.out.println("Nenhum usuário cadastrado. Cadastre-se primeiro."); return; } System.out.print("Digite o seu e-mail para se identificar: "); String email = scanner.nextLine(); for (Usuario u : usuarios) { if (u.getEmail().equalsIgnoreCase(email)) { usuarioLogado = u; System.out.println("Login realizado com sucesso! Bem-vindo(a), " + usuarioLogado.getNome() + "!"); return; } } System.out.println("Usuário com o e-mail '" + email + "' não encontrado."); }
    private static void fazerLogout() { if (usuarioLogado != null) { System.out.println("\n" + usuarioLogado.getNome() + " deslogado com sucesso."); usuarioLogado = null; } else { System.out.println("\nNenhum usuário estava logado."); } }
    public static void cadastrarUsuario(Scanner scanner) { System.out.println("\n--- Cadastro de Novo Usuário ---"); System.out.print("Nome: "); String nome = scanner.nextLine(); System.out.print("E-mail: "); String email = scanner.nextLine(); LocalDate dataNascimento = null; while (dataNascimento == null) { System.out.print("Data de Nascimento (formato dd/MM/yyyy): "); String dataStr = scanner.nextLine(); try { DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy"); dataNascimento = LocalDate.parse(dataStr, formatter); } catch (DateTimeParseException e) { System.out.println("Formato de data inválido. Por favor, use o formato dd/MM/yyyy."); } } System.out.print("Cidade: "); String cidade = scanner.nextLine(); Usuario novoUsuario = new Usuario(nome, email, dataNascimento, cidade); usuarios.add(novoUsuario); System.out.println("\nUsuário '" + nome + "' cadastrado com sucesso!"); }
    public static void cadastrarEvento(Scanner scanner) { System.out.println("\n--- Cadastro de Novo Evento ---"); System.out.print("Nome do Evento: "); String nome = scanner.nextLine(); System.out.print("Endereço (Ex: Rua, Número, Bairro): "); String endereco = scanner.nextLine(); System.out.print("Cidade do Evento: "); String cidade = scanner.nextLine(); List<String> categoriasValidas = Arrays.asList("Festa", "Show", "Esportivo", "Feira", "Teatro", "Festival", "Outros"); String categoriaSelecionada = ""; while (true) { System.out.println("\nCategorias Válidas: " + String.join(", ", categoriasValidas)); System.out.print("Digite a categoria do evento: "); String categoriaDigitada = scanner.nextLine(); boolean encontrada = false; for (String valida : categoriasValidas) { if (valida.equalsIgnoreCase(categoriaDigitada)) { categoriaSelecionada = valida; encontrada = true; break; } } if (encontrada) { break; } else { System.out.println("Categoria inválida. Por favor, digite uma das opções listadas."); } } LocalDateTime horario = null; while (horario == null) { System.out.print("\nData e Horário (formato dd/MM/yyyy HH:mm): "); String horarioStr = scanner.nextLine(); try { DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"); horario = LocalDateTime.parse(horarioStr, formatter); } catch (DateTimeParseException e) { System.out.println("Formato de data/hora inválido. Por favor, use o formato dd/MM/yyyy HH:mm."); } } System.out.print("Descrição: "); String descricao = scanner.nextLine(); Evento novoEvento = new Evento(nome, endereco, cidade, categoriaSelecionada, horario, descricao); eventos.add(novoEvento); System.out.println("\nEvento '" + nome + "' cadastrado com sucesso!"); }

    // --- MÉTODOS DE EDIÇÃO ---
    private static void editarEvento(Scanner scanner) { System.out.println("\n--- Editar Evento ---"); if (eventos.isEmpty()) { System.out.println("Nenhum evento cadastrado para editar."); return; } System.out.println("Selecione o evento que deseja editar:"); for (int i = 0; i < eventos.size(); i++) { System.out.println((i + 1) + ". " + eventos.get(i).getNome()); } System.out.print("\nDigite o número do evento (ou 0 para voltar): "); int escolhaEvento; try { escolhaEvento = Integer.parseInt(scanner.nextLine().trim()); if (escolhaEvento == 0) return; if (escolhaEvento < 1 || escolhaEvento > eventos.size()) { System.out.println("Seleção inválida."); return; } } catch (NumberFormatException e) { System.out.println("Entrada inválida."); return; } Evento eventoSelecionado = eventos.get(escolhaEvento - 1); while (true) { System.out.println("\nEditando evento: " + eventoSelecionado.getNome()); System.out.println("1. Nome"); System.out.println("2. Endereço"); System.out.println("3. Cidade"); System.out.println("0. Concluir Edição"); System.out.print("Escolha uma opção: "); try { int escolhaCampo = Integer.parseInt(scanner.nextLine().trim()); if (escolhaCampo == 0) { System.out.println("Evento atualizado com sucesso!"); break; } switch (escolhaCampo) { case 1: System.out.print("Digite o novo nome: "); eventoSelecionado.setNome(scanner.nextLine()); break; case 2: System.out.print("Digite o novo endereço: "); eventoSelecionado.setEndereco(scanner.nextLine()); break; case 3: System.out.print("Digite a nova cidade: "); eventoSelecionado.setCidade(scanner.nextLine()); break; default: System.out.println("Opção inválida."); break; } } catch (NumberFormatException e) { System.out.println("Entrada inválida."); } } }
    private static void editarUsuario(Scanner scanner) { System.out.println("\n--- Editar Usuário ---"); if (usuarios.isEmpty()) { System.out.println("Nenhum usuário cadastrado para editar."); return; } System.out.println("Selecione o usuário que deseja editar:"); for (int i = 0; i < usuarios.size(); i++) { System.out.println((i + 1) + ". " + usuarios.get(i).getNome() + " (" + usuarios.get(i).getEmail() + ")"); } System.out.print("\nDigite o número do usuário (ou 0 para voltar): "); int escolhaUsuario; try { escolhaUsuario = Integer.parseInt(scanner.nextLine().trim()); if (escolhaUsuario == 0) return; if (escolhaUsuario < 1 || escolhaUsuario > usuarios.size()) { System.out.println("Seleção inválida."); return; } } catch (NumberFormatException e) { System.out.println("Entrada inválida."); return; } Usuario usuarioSelecionado = usuarios.get(escolhaUsuario - 1); while (true) { System.out.println("\nEditando usuário: " + usuarioSelecionado.getNome()); System.out.println("1. Nome"); System.out.println("2. E-mail"); System.out.println("3. Cidade"); System.out.println("0. Concluir Edição"); System.out.print("Escolha uma opção: "); try { int escolhaCampo = Integer.parseInt(scanner.nextLine().trim()); if (escolhaCampo == 0) { System.out.println("Usuário atualizado com sucesso!"); break; } switch (escolhaCampo) { case 1: System.out.print("Digite o novo nome: "); usuarioSelecionado.setNome(scanner.nextLine()); break; case 2: System.out.print("Digite o novo e-mail: "); usuarioSelecionado.setEmail(scanner.nextLine()); break; case 3: System.out.print("Digite a nova cidade: "); usuarioSelecionado.setCidade(scanner.nextLine()); break; default: System.out.println("Opção inválida."); break; } } catch (NumberFormatException e) { System.out.println("Entrada inválida."); } } }
    
    // --- MÉTODOS DE INTERAÇÃO COM EVENTOS ---
    public static void listarEventos(Scanner scanner) { if (usuarioLogado == null) { System.out.println("\nÉ necessário fazer o login para ver os eventos."); return; } while (true) { System.out.println("\n--- Ver Eventos ---"); System.out.println("Onde você gostaria de procurar eventos?"); System.out.println("1. Ver eventos em " + usuarioLogado.getCidade()); System.out.println("2. Ver eventos em outras localidades"); System.out.println("0. Voltar ao Menu Principal"); System.out.print("Escolha uma opção: "); try { int escolhaLocal = Integer.parseInt(scanner.nextLine().trim()); if (escolhaLocal == 0) return; List<Evento> eventosFiltrados = new ArrayList<>(); if (escolhaLocal == 1 || escolhaLocal == 2) { for (Evento evento : eventos) { boolean naCidade = evento.getCidade().equalsIgnoreCase(usuarioLogado.getCidade()); if (!evento.getParticipantes().contains(usuarioLogado) && (escolhaLocal == 1 ? naCidade : !naCidade)) { eventosFiltrados.add(evento); } } exibirListaDeEventos(scanner, eventosFiltrados); return; } else { System.out.println("Opção inválida."); } } catch (NumberFormatException e) { System.out.println("Entrada inválida. Digite um número."); } } }
    private static void exibirListaDeEventos(Scanner scanner, List<Evento> listaDeEventos) { if (listaDeEventos.isEmpty()) { System.out.println("\nNenhum evento encontrado nesta localidade."); return; } listaDeEventos.sort(Comparator.comparing(Evento::getHorario)); while (true) { System.out.println("\n--- Eventos Disponíveis ---"); DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"); String formatoTabela = "%-5s | %-20s | %-30s | %-18s | %-17s%n"; System.out.format(formatoTabela, "#", "Horário", "Nome do Evento", "Status", "Cidade"); System.out.println("---------------------------------------------------------------------------------------------------------------"); for (int i = 0; i < listaDeEventos.size(); i++) { Evento evento = listaDeEventos.get(i); System.out.format(formatoTabela, (i + 1), evento.getHorario().format(formatter), evento.getNome(), evento.getStatus(), evento.getCidade()); } System.out.println("---------------------------------------------------------------------------------------------------------------"); System.out.print("\nDigite o número do evento para mais ações (ou 0 para voltar): "); try { int escolha = Integer.parseInt(scanner.nextLine().trim()); if (escolha == 0) return; if (escolha > 0 && escolha <= listaDeEventos.size()) { Evento eventoSelecionado = listaDeEventos.get(escolha - 1); System.out.println("\n--- Detalhes do Evento: " + eventoSelecionado.getNome() + " ---"); System.out.println("Status: " + eventoSelecionado.getStatus()); System.out.println("Endereço Completo: " + eventoSelecionado.getEndereco()); System.out.println("Descrição: " + eventoSelecionado.getDescricao()); System.out.println("----------------------------------------------------"); if (eventoSelecionado.getStatus().equals("Próximo")) { System.out.println("1. Confirmar presença | 0. Voltar à lista"); System.out.print("Escolha uma opção: "); int acao = Integer.parseInt(scanner.nextLine().trim()); if (acao == 1) { eventoSelecionado.adicionarParticipante(usuarioLogado); System.out.println("\nSucesso! Presença confirmada."); return; } } else { System.out.println("\nAVISO: Inscrições não disponíveis para este evento."); System.out.print("Pressione Enter para voltar à lista."); scanner.nextLine(); } } else { System.out.println("Número de evento inválido."); } } catch (NumberFormatException e) { System.out.println("Entrada inválida."); } } }
    public static void verMeusEventos(Scanner scanner) { if (usuarioLogado == null) { System.out.println("\nÉ necessário fazer o login para ver seus eventos."); return; } System.out.println("\n--- Eventos Confirmados ---"); List<Evento> meusEventos = new ArrayList<>(); for (Evento evento : eventos) { if (evento.getParticipantes().contains(usuarioLogado)) { meusEventos.add(evento); } } if (meusEventos.isEmpty()) { System.out.println("Você ainda não confirmou presença em nenhum evento."); return; } meusEventos.sort(Comparator.comparing(Evento::getHorario)); System.out.println("\nVocê confirmou presença nos seguintes eventos:"); DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm"); for (Evento evento : meusEventos) { System.out.println("----------------------------------------"); System.out.println("Nome: " + evento.getNome()); System.out.println("Status: " + evento.getStatus()); System.out.println("Categoria: " + evento.getCategoria()); System.out.println("Horário: " + evento.getHorario().format(formatter)); System.out.println("Local: " + evento.getEndereco() + ", " + evento.getCidade()); System.out.println("Descrição: " + evento.getDescricao()); } System.out.println("----------------------------------------"); }
    private static void cancelarPresenca(Scanner scanner) { if (usuarioLogado == null) { System.out.println("\nÉ necessário fazer o login para cancelar a presença."); return; } System.out.println("\n--- Cancelar Presença em Evento ---"); List<Evento> meusEventos = new ArrayList<>(); for (Evento evento : eventos) { if (evento.getParticipantes().contains(usuarioLogado)) { meusEventos.add(evento); } } if (meusEventos.isEmpty()) { System.out.println("Você não está inscrito em nenhum evento para cancelar."); return; } System.out.println("Você está com presença confirmada nos seguintes eventos:"); for (int i = 0; i < meusEventos.size(); i++) { System.out.println((i + 1) + ". " + meusEventos.get(i).getNome()); } System.out.print("\nDigite o número do evento para cancelar a presença (ou 0 para voltar): "); try { int escolha = Integer.parseInt(scanner.nextLine().trim()); if (escolha == 0) { return; } if (escolha > 0 && escolha <= meusEventos.size()) { Evento eventoEscolhido = meusEventos.get(escolha - 1); eventoEscolhido.removerParticipante(usuarioLogado); System.out.println("\nSua participação no evento '" + eventoEscolhido.getNome() + "' foi cancelada com sucesso."); } else { System.out.println("Número de evento inválido."); } } catch (NumberFormatException e) { System.out.println("Entrada inválida. Por favor, digite um número."); } }
}