// Maressa Luiza dos Reis Machado - 202421901046
// Carolina Peruare Ferreira - 202412901003


/* Fazer login como policial:
    Para o policial Carlos Augusto Silva:
        PM202400001
        senhaPolicial1
    
    Para a policial Mariana Costa Ramos:
        PM202400002
        senhaPolicial2
    
    Para o policial Roberto Souza Almeida:
        PM202400003
        senhaPolicial3

    Fazer login como cidadão:
        fernanda@gmail.com 
        1234

        maria@gmail.com
        1234
*/

package main;


import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Antecedentes;
import model.UmaClassificacao;
import persistencia.AntecedentesDAO;
import persistencia.BoletimDAO;
import persistencia.ClassificacaoDAO;
import persistencia.HistoricoDAO;
import persistencia.PolicialDAO;
import persistencia.RegistroOcorrenciaDAO;
import persistencia.StatusDAO;
import persistencia.UsuarioDAO;
import model.UmBoletim;
import model.UmHistorico;
import model.UmPolicial;
import model.UmStatus;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import model.UmUsuario;


public class Main {


    // =========================================================================
    //  CONSTANTES DE ESTILO
    // =========================================================================


    private static final Color COR_FUNDO        = Color.WHITE; // Fundo branco solicitado
    private static final Color COR_BOTAO        = new Color(190,  90, 140);
    private static final Color COR_BOTAO_HOVER  = new Color(160,  60, 110);
    private static final Color COR_BORDA        = new Color(180, 100, 140);
    private static final Color COR_TEXTO_BRANCO = Color.WHITE;
    private static final Font  FONTE_TITULO     = new Font("Segoe UI", Font.BOLD,  18);
    private static final Font  FONTE_LABEL      = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font  FONTE_CAMPO      = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font  FONTE_BOTAO      = new Font("Segoe UI", Font.BOLD,  14);
   
    // Define o tamanho padronizado para todas as janelas do sistema
    private static final Dimension TAMANHO_JANELA = new Dimension(500, 600);
   
    private static final DateTimeFormatter FMT_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);



    // =========================================================================
    //  ESTADO DA SESSÃO
    // =========================================================================


    private static UmUsuario  usuarioLogado  = null;
    private static UmPolicial policialLogado = null;


    private static UmBoletim      boletimCadastrado    = null;
    private static UmStatus        statusBoletim        = null;
    private static UmaClassificacao classificacaoBoletim = null;
    private static UmHistorico historicoGeral =
            new UmHistorico(LocalDate.now().toString());
    private static int entradaOuSaida = 0; // 0 = entrada, 1 = saída


    // =========================================================================
    //  INICIALIZAÇÃO
    // =========================================================================


    public static void main(String[] args) {
        aplicarTemaGlobal();
        telaInicial();
    }


    // =========================================================================
    //  TEMA VISUAL GLOBAL
    // =========================================================================


    private static void aplicarTemaGlobal() {
        UIManager.put("OptionPane.background",       COR_FUNDO);
        UIManager.put("Panel.background",            COR_FUNDO);
        UIManager.put("Button.background",           COR_BOTAO);
        UIManager.put("Button.foreground",           COR_TEXTO_BRANCO);
        UIManager.put("Button.font",                 FONTE_BOTAO);
        UIManager.put("Label.font",                  FONTE_LABEL);
        UIManager.put("TextField.font",              FONTE_CAMPO);
        UIManager.put("PasswordField.font",          FONTE_CAMPO);
        UIManager.put("ComboBox.font",               FONTE_CAMPO);
        UIManager.put("TextArea.font",               FONTE_CAMPO);
        UIManager.put("OptionPane.messageFont",      FONTE_LABEL);
        UIManager.put("OptionPane.buttonFont",       FONTE_BOTAO);
        UIManager.put("Button.border", BorderFactory.createEmptyBorder(8, 15, 8, 15));
    }


    // =========================================================================
    //  HELPERS DE UI
    // =========================================================================


    /** Carrega e redimensiona a logo para o Header. */
    private static ImageIcon carregarLogo() {
        java.net.URL url = Main.class.getResource("/logo.png");
        if (url != null) {
            ImageIcon icon = new ImageIcon(url);
            // Redimensiona para caber bonito no header
            Image img = icon.getImage().getScaledInstance(90, 90, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        }
        System.out.println("AVISO: 'logo.png' não encontrado dentro de 'src'.");
        return null;
    }


    /** Carrega a imagem original para ser usada como ícone da janela */
    private static Image carregarIconeJanela() {
        java.net.URL url = Main.class.getResource("/logo.png");
        if (url != null) {
            return new ImageIcon(url).getImage();
        }
        return null;
    }


    /** Cria o Header padrão que aparecerá em todas as telas. */
    private static JPanel criarCabecalho() {
        JPanel painelHeader = new JPanel(new BorderLayout(15, 0));
        painelHeader.setBackground(COR_FUNDO);
        painelHeader.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, COR_BORDA), // Linha sutil embaixo
            new EmptyBorder(10, 20, 10, 20)
        ));


        ImageIcon logo = carregarLogo();
        if (logo != null) {
            painelHeader.add(new JLabel(logo), BorderLayout.WEST);
        }


        JLabel lblTitulo = new JLabel("Fork's Women Police Departament");
        lblTitulo.setFont(FONTE_TITULO);
        lblTitulo.setForeground(COR_BOTAO); // Título na cor do tema
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);


        painelHeader.add(lblTitulo, BorderLayout.CENTER);


        return painelHeader;
    }


    private static JTextField campoCriado() {
        JTextField c = new JTextField(22);
        c.setFont(FONTE_CAMPO);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COR_BORDA, 1, true),
            BorderFactory.createEmptyBorder(6, 8, 6, 8) // Mais padding interno
        ));
        return c;
    }


    private static JPasswordField campaSenha() {
        JPasswordField c = new JPasswordField(22);
        c.setFont(FONTE_CAMPO);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COR_BORDA, 1, true),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        return c;
    }


    private static JLabel labelCriado(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FONTE_LABEL);
        return l;
    }


    /** Monta apenas a grade de campos. */
    private static JPanel criarPainelForm(Object... pares) {
        JPanel painel = new JPanel(new GridLayout(0, 1, 4, 8)); // Maior espaçamento vertical
        painel.setBackground(COR_FUNDO);
       
        for (Object item : pares) {
            if (item instanceof String) {
                painel.add(labelCriado((String) item));
            } else if (item instanceof Component) {
                painel.add((Component) item);
            }
        }
        return painel;
    }


    private static int exibirFormulario(String tituloJanela, JPanel campos) {
        JPanel painelPrincipal = new JPanel(new BorderLayout());
        painelPrincipal.setBackground(COR_FUNDO);
        painelPrincipal.setPreferredSize(TAMANHO_JANELA);


        painelPrincipal.add(criarCabecalho(), BorderLayout.NORTH);


        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(COR_FUNDO);
       
        // AQUI: Reduzimos as margens (Top: 5, Left: 40, Bottom: 5, Right: 40)
        centro.setBorder(new EmptyBorder(5, 40, 5, 40));
        centro.add(campos, BorderLayout.NORTH);


        painelPrincipal.add(centro, BorderLayout.CENTER);


        return JOptionPane.showConfirmDialog(
            null, painelPrincipal, tituloJanela,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
    }


    /** Exibe o Menu Principal padronizado com tamanho fixo. */
    private static int exibirMenu(String titulo, String cabecalhoSecundario, String[] opcoes) {
        final int[] resultado = {-1};


        JFrame frame = new JFrame(titulo);


        Image icone = carregarIconeJanela();
        if (icone != null) {
            frame.setIconImage(icone);
        }


        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(TAMANHO_JANELA); // Tamanho fixo para TODAS as janelas
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(COR_FUNDO);


        // Adiciona o Header Global
        frame.add(criarCabecalho(), BorderLayout.NORTH);


        // Conteúdo central
        JPanel conteudo = new JPanel(new BorderLayout(0, 20));
        conteudo.setBackground(COR_FUNDO);
        conteudo.setBorder(new EmptyBorder(20, 50, 40, 50));


        // Subtítulo do menu (ex: Painel do Cidadão)
        JLabel lblCabecalho = new JLabel("<html><center>" +
                cabecalhoSecundario.replace("\n", "<br>") + "</center></html>");
        lblCabecalho.setFont(FONTE_LABEL);
        lblCabecalho.setHorizontalAlignment(SwingConstants.CENTER);
        conteudo.add(lblCabecalho, BorderLayout.NORTH);


        // Botões bonitos centralizados
        JPanel painelBotoes = new JPanel(new GridLayout(opcoes.length, 1, 0, 12));
        painelBotoes.setBackground(COR_FUNDO);


        for (int i = 0; i < opcoes.length; i++) {
            final int idx = i;
            JButton btn = new JButton(opcoes[i]);
            btn.setFont(FONTE_BOTAO);
            btn.setBackground(COR_BOTAO);
            btn.setForeground(COR_TEXTO_BRANCO);
            btn.setFocusPainted(false);
            btn.setPreferredSize(new Dimension(300, 45)); // Botões mais grossos e bonitos
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));


            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(COR_BOTAO_HOVER); }
                public void mouseExited(java.awt.event.MouseEvent e) { btn.setBackground(COR_BOTAO); }
            });


            btn.addActionListener(e -> {
                resultado[0] = idx;
                frame.dispose();
            });
            painelBotoes.add(btn);
        }


        // Centraliza a grid de botões
        JPanel wrapBotoes = new JPanel(new GridBagLayout());
        wrapBotoes.setBackground(COR_FUNDO);
        wrapBotoes.add(painelBotoes);
       
        conteudo.add(wrapBotoes, BorderLayout.CENTER);
        frame.add(conteudo, BorderLayout.CENTER);


        // Bloqueia até o frame fechar
        Object lock = new Object();
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosed(java.awt.event.WindowEvent e) {
                synchronized (lock) { lock.notifyAll(); }
            }
        });
       
        frame.setVisible(true);
        synchronized (lock) {
            while (frame.isVisible()) {
                try { lock.wait(); } catch (InterruptedException ignored) {}
            }
        }


        return resultado[0];
    }


    private static void erro(String msg, String titulo) {
        JOptionPane.showMessageDialog(null, msg, titulo, JOptionPane.ERROR_MESSAGE);
    }
    private static void aviso(String msg, String titulo) {
        JOptionPane.showMessageDialog(null, msg, titulo, JOptionPane.WARNING_MESSAGE);
    }
    private static void sucesso(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }
    private static void info(String msg, String titulo) {
        JOptionPane.showMessageDialog(null, msg, titulo, JOptionPane.INFORMATION_MESSAGE);
    }


    // =========================================================================
    //  VALIDAÇÃO DE DATA
    // =========================================================================


    private static boolean isDataValida(String data) {
        if (data == null || data.isEmpty()) return false;
        try {
            LocalDate.parse(data, FMT_DATA);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }


    private static LocalDate parseData(String data) {
        return LocalDate.parse(data, FMT_DATA);
    }


    // =========================================================================
    //  TELA INICIAL
    // =========================================================================


    public static void telaInicial() {
    String[] opcoes = {"Fazer Login", "Cadastrar-se", "Sair do Sistema"};
    boolean rodando = true;


    while (rodando) { // 🟢 Mantém o menu vivo
        int escolha = exibirMenu(
            "Início",
            "Bem-vindo ao Sistema de Ocorrências!\nSelecione uma opção abaixo:",
            opcoes
        );


        switch (escolha) {
            case 0:  
                realizarLogin();    
                break;
            case 1:  
                realizarCadastro();
                break;
            default:
                JOptionPane.showMessageDialog(null, "Encerrando o sistema. Até logo!");
                rodando = false;
                System.exit(0);
        }
    }
}


    // =========================================================================
    //  CADASTRO DE CIDADÃO (COM BANCO DE DADOS)
    // =========================================================================


    public static void realizarCadastro() {
        UsuarioDAO usuarioDAO = new UsuarioDAO(); // Instancia o DAO para comunicação com o banco


        while (true) {
            JTextField campoNome     = campoCriado();
            JTextField campoCpf      = campoCriado();
            JTextField campoEmail    = campoCriado();
            JTextField campoDataNasc = campoCriado();
            JPasswordField campoSenha = campaSenha();
            JTextField campoTelefone = campoCriado();


            JPanel form = criarPainelForm(
                "Nome Completo:",                 campoNome,
                "CPF (apenas números):",          campoCpf,
                "E-mail:",                        campoEmail,
                "Data Nasc. (DD/MM/AAAA):",       campoDataNasc,
                "Senha:",                         campoSenha,
                "Telefone (apenas números):",     campoTelefone
            );


            // Usa o novo helper padronizado
            int resultado = exibirFormulario("Cadastro de Novo Cidadão", form);


            if (resultado != JOptionPane.OK_OPTION) break;


            String nome     = campoNome.getText().trim();
            String cpf      = campoCpf.getText().trim();
            String email    = campoEmail.getText().trim();
            String dataNasc = campoDataNasc.getText().trim();
            String senha    = new String(campoSenha.getPassword()).trim();
            String telefone = campoTelefone.getText().trim();


            // --- VALIDAÇÕES DE CAMPOS ---
            if (nome.isEmpty() || cpf.isEmpty() || email.isEmpty() || dataNasc.isEmpty() || senha.isEmpty() || telefone.isEmpty()) {
                aviso("Todos os campos são obrigatórios!", "Campo Obrigatório");
                continue;
            }
            if (!email.contains("@") || !email.contains(".")) {
                erro("O e-mail informado é inválido!", "E-mail Inválido");
                continue;
            }
            if (!isDataValida(dataNasc) || parseData(dataNasc).isAfter(LocalDate.now())) {
                erro("A data de nascimento é inválida ou futura!", "Data Inválida");
                continue;
            }
            if (!cpf.matches("\\d{11}")) {
                erro("O CPF deve conter exatamente 11 dígitos numéricos!", "CPF Inválido");
                continue;
            }
            if (!telefone.matches("\\d+") || telefone.length() < 10 || telefone.length() > 11) {
                erro("Telefone inválido!", "Telefone Inválido");
                continue;
            }


            // --- VERIFICAÇÃO DE DUPLICIDADE NO BANCO ---
            if (usuarioDAO.existeCpf(cpf)) {
                erro("Usuário já cadastrado com este CPF!", "Dados Duplicados");
                continue;
            }


            // --- SALVANDO NO BANCO DE DADOS ---
            try {
                // Cria o objeto modelo baseado no construtor que você utiliza
                UmUsuario novoUsuario = new UmUsuario(0, nome, cpf, email, dataNasc, senha, telefone);
               
                int idGerado = usuarioDAO.salvar(novoUsuario);


                if (idGerado > 0) {
                    sucesso("Cadastro realizado com sucesso!\nVocê já pode fazer login.");
                    break;
                } else {
                    erro("Não foi possível salvar os dados no banco de dados.", "Erro de Persistência");
                }
            } catch (Exception e) {
                erro("Erro ao processar o cadastro: " + e.getMessage(), "Erro Interno");
            }
        }
    }

    // =========================================================================
    //  LOGIN (INTEGRADO AO BANCO DE DADOS)
    // =========================================================================


    public static void realizarLogin() {
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        PolicialDAO policialDAO = new PolicialDAO();


        while (true) {
            JTextField campoLogin = campoCriado();
            JPasswordField campoSenha = campaSenha();


            JPanel form = criarPainelForm(
                "Login (E-mail para Cidadão ou Matrícula para Policial):", campoLogin,
                "Senha:", campoSenha
            );


            int opcao = exibirFormulario("Login — Sistema de Ocorrências", form);


            if (opcao != JOptionPane.OK_OPTION) {
                return;
            }


            String login = campoLogin.getText().trim();
            String senha = new String(campoSenha.getPassword()).trim();


            if (login.isEmpty() || senha.isEmpty()) {
                aviso("Os campos de login e senha não podem estar vazios!", "Atenção");
                continue;
            }


            UmUsuario usuario = usuarioDAO.buscarPorEmailESenha(login, senha);
            if (usuario != null) {
                usuarioLogado = usuario;
                info("Bem-vinda, " + usuario.getNome() + "!\nAcesso liberado.", "Acesso Permitido");
                chamarMenuCidadao();
                return; // Login efetuado com sucesso, encerra a tela de login
            }


            UmPolicial policial = policialDAO.buscarPorMatriculaESenha(login, senha);
            if (policial != null) {
                policialLogado = policial;
                info("Acesso Oficial: " + policial.getNome() + "\nRedirecionando...", "Acesso Policial");
                chamarMenuPolicial();
                return; // Login efetuado com sucesso
            }


            // Se chegou até aqui, os dados estão errados ou não existem
            erro("E-mail/Matrícula ou senha incorretos.", "Falha de Autenticação");
        }
    }


    // =========================================================================
    //  MENU DO POLICIAL
    // =========================================================================


    public static void chamarMenuPolicial() {
        String[] opcoes = {
            "Consultar Boletins",
            "Atualizar Status de Ocorrência",
            "Bater Ponto",
            "Verificar Ficha de Antecedentes",
            "Meu Histórico",
            "Sair"
        };


        while (true) {
            int op = exibirMenu(
                "Painel do Policial",
                "=== PAINEL DO POLICIAL ===\nOficial: " + policialLogado.getNome(), opcoes
            );


            // Se fechar no 'X', invalida a sessão e sai para o menu principal com segurança
            if (op == JOptionPane.CLOSED_OPTION) {
                policialLogado = null;
                return;
            }


            switch (op) {
                case 0:  consultarBoletim();           break;
                case 1:  atualizarOcorrencia();        break;
                case 2:  baterPonto();                 break;
                case 3:  verificarFichaAntecedentes(); break;
                case 4:  verificarHistoricoPolicial(); break;
                default:
                    JOptionPane.showMessageDialog(null, "Sessão encerrada com sucesso.");
                    policialLogado = null;
                    return; // Retorna ao loop da telaInicial() naturalmente sem forçar nova chamada
            }
        }
    }


    public static void consultarBoletim() {
        BoletimDAO bDAO = new BoletimDAO();
        List<UmBoletim> boletinsAtivos = bDAO.buscarBoletinsNaoConcluidos();

        if (boletinsAtivos.isEmpty()) {
            aviso("Nenhum boletim em andamento encontrado no banco de dados.", "Consulta de Ocorrências");
            return;
        }

        StringBuilder relatorio = new StringBuilder();
        relatorio.append("=== OCORRÊNCIAS EM ANDAMENTO (NÃO CONCLUÍDAS) ===\n");
        relatorio.append("Oficial Consultante: ").append(policialLogado.getNome()).append("\n");
        relatorio.append("-----------------------------------------------------------\n\n");

        for (UmBoletim b : boletinsAtivos) {
            String textoClassificacao = "Sem classificação atribuída";
            if (b.getClassificacaoBoletim() != null && !b.getClassificacaoBoletim().isEmpty()) {
                textoClassificacao = b.getClassificacaoBoletim().get(0).getTipoClassificacao();
            }

            relatorio.append("• ID do Boletim:   ").append(b.getId()).append("\n")
                     .append("• Descrição:       ").append(b.getDescricao()).append("\n")
                     .append("• Classificação:   ").append(textoClassificacao).append("\n")
                     .append("• Status Atual:    ").append(b.getStatus().toUpperCase()).append("\n")
                     .append("-----------------------------------------------------------\n");
        }

        javax.swing.JTextArea textArea = new javax.swing.JTextArea(relatorio.toString());
        textArea.setEditable(false);
        textArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
        
        javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(textArea);
        scrollPane.setPreferredSize(new java.awt.Dimension(500, 400));

        javax.swing.JOptionPane.showMessageDialog(
            null, 
            scrollPane, 
            "Acompanhamento Geral de Ocorrências", 
            javax.swing.JOptionPane.INFORMATION_MESSAGE
        );
    }

    public static void atualizarOcorrencia() {
        BoletimDAO bDAO = new BoletimDAO();
        // 1. Busca todos os boletins ativos direto do banco de dados
        List<UmBoletim> boletinsAtivos = bDAO.buscarBoletinsNaoConcluidos();

        if (boletinsAtivos.isEmpty()) {
            aviso("Nenhum boletim em andamento encontrado no banco de dados.", "Atualização de Ocorrências");
            return;
        }

        // 2. Cria um vetor de Strings para o oficial identificar e escolher o boletim
        String[] opcoesBoletins = new String[boletinsAtivos.size()];
        for (int i = 0; i < boletinsAtivos.size(); i++) {
            UmBoletim b = boletinsAtivos.get(i);
            String resumoDesc = b.getDescricao().length() > 30 ? b.getDescricao().substring(0, 30) + "..." : b.getDescricao();
            opcoesBoletins[i] = "ID: " + b.getId() + " | " + resumoDesc + " [" + b.getStatus().toUpperCase() + "]";
        }

        // 3. Abre a caixa de diálogo para selecionar o Boletim de Ocorrência
        String selecaoBoletim = (String) JOptionPane.showInputDialog(
            null,
            "Selecione qual ocorrência você deseja atualizar:",
            "Selecionar Boletim",
            JOptionPane.QUESTION_MESSAGE,
            null,
            opcoesBoletins,
            opcoesBoletins[0]
        );

        if (selecaoBoletim == null) return;

        // 4. Descobre qual objeto da lista corresponde à String que o usuário clicou
        int indiceSelecionado = -1;
        for (int i = 0; i < opcoesBoletins.length; i++) {
            if (opcoesBoletins[i].equals(selecaoBoletim)) {
                indiceSelecionado = i;
                break;
            }
        }
        
        UmBoletim boletimSelecionado = boletinsAtivos.get(indiceSelecionado);

        // 5. Exibe a caixa para escolher o Novo Status (Sua lógica original adaptada)
        String[] opcoesStatus = {"Em Análise", "Em Andamento", "Concluído"};
        String novoStatusTexto = (String) JOptionPane.showInputDialog(
            null,
            "Selecione o novo status para o Boletim #" + boletimSelecionado.getId() + ":",
            "Atualização de Status",
            JOptionPane.QUESTION_MESSAGE,
            null,
            opcoesStatus,
            opcoesStatus[0]
        );

        if (novoStatusTexto != null) {
            UmStatus novoStatusObj = new UmStatus(novoStatusTexto.toLowerCase());
            boletimSelecionado.atualizarStatus(novoStatusObj);
            
            StatusDAO statusDAO = new StatusDAO();
            int idStatusGerado = statusDAO.salvar(novoStatusObj);
            
            bDAO.atualizarStatusBoletim(boletimSelecionado.getId(), idStatusGerado);
            
            model.RegistroOcorrencia novoRegistro = new model.RegistroOcorrencia(
                "Alteração de status realizada pelo oficial para: " + novoStatusTexto,
                java.time.LocalDate.now().toString(),
                "Delegacia Digital",
                policialLogado,
                boletimSelecionado
            );
            RegistroOcorrenciaDAO registroDAO = new RegistroOcorrenciaDAO();
            registroDAO.salvar(novoRegistro);

            sucesso("Boletim #" + boletimSelecionado.getId() + " atualizado para '" + novoStatusTexto + "' com sucesso!");
        }
    }


    public static void baterPonto() {
        String tipo = (entradaOuSaida == 0) ? "REGISTRO DE PONTO (ENTRADA)" : "REGISTRO DE PONTO (SAÍDA)";
        historicoGeral.registrarEventoSimples(policialLogado, tipo);
        entradaOuSaida = (entradaOuSaida == 0) ? 1 : 0;
        info("Ponto registrado com sucesso!", "Ponto Eletrônico");
    }


    public static void verificarFichaAntecedentes() {
        String cpfBusca = JOptionPane.showInputDialog(null, "Digite o CPF do cidadão (apenas números):", "Buscar Ficha", JOptionPane.QUESTION_MESSAGE);
       
        if (cpfBusca == null || cpfBusca.isEmpty()) {
            return;
        }


        // --- BUSCA DIRETA NO BANCO DE DADOS PELO DAO ---
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        UmUsuario alvo = usuarioDAO.buscarPorCpf(cpfBusca);


        if (alvo != null) {
            AntecedentesDAO antDAO = new AntecedentesDAO();
            Antecedentes ficha = antDAO.buscarPorCpfUsuario(alvo.getCpf());


            if (ficha == null) {
                ficha = new Antecedentes(0, false, 101, "N/A", "Nada consta no banco de dados.");
            }
            // 1. Painel principal (fundo branco)
            JPanel painelPrincipal = new JPanel();
            painelPrincipal.setLayout(new BoxLayout(painelPrincipal, BoxLayout.Y_AXIS));
            painelPrincipal.setBackground(java.awt.Color.WHITE);
            painelPrincipal.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
            ));


            // 2. Título
            JLabel lblTitulo = new JLabel("FICHA CRIMINAL");
            lblTitulo.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
            lblTitulo.setForeground(new java.awt.Color(136, 14, 79));
            lblTitulo.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);


            JSeparator separador = new JSeparator();
            separador.setForeground(new java.awt.Color(244, 143, 177));
            separador.setMaximumSize(new java.awt.Dimension(400, 5));


            // 3. Dados do cidadão (alinhados à esquerda)
            JPanel painelDados = new JPanel();
            painelDados.setLayout(new BoxLayout(painelDados, BoxLayout.Y_AXIS));
            painelDados.setBackground(java.awt.Color.WHITE);
            painelDados.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
            painelDados.setMaximumSize(new java.awt.Dimension(400, 80));


            JLabel lblSub = new JLabel("Dados do Cidadão:");
            lblSub.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
           
            JLabel lblNome = new JLabel("Nome: " + alvo.getNome());
            lblNome.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
           
            JLabel lblCpf = new JLabel("CPF: " + alvo.getCpf());
            lblCpf.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));


            painelDados.add(lblSub);
            painelDados.add(Box.createVerticalStrut(5));
            painelDados.add(lblNome);
            painelDados.add(lblCpf);


            // 4. Caixa de Status (Muda de cor dependendo dos antecedentes)
            JPanel painelStatus = new JPanel();
            painelStatus.setLayout(new BoxLayout(painelStatus, BoxLayout.Y_AXIS));
            painelStatus.setBackground(new java.awt.Color(245, 245, 245));
           
            boolean possuiPassagens = ficha.isPossuiAntecedentes();
            java.awt.Color corBorda = possuiPassagens ? new java.awt.Color(211, 47, 47) : new java.awt.Color(76, 175, 80);
            java.awt.Color corTexto = possuiPassagens ? new java.awt.Color(198, 40, 40) : new java.awt.Color(46, 125, 50);


            painelStatus.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, corBorda),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
            painelStatus.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
            painelStatus.setMaximumSize(new java.awt.Dimension(400, 110));


            JLabel lblStatus = new JLabel("Status: " + (possuiPassagens ? "POSSUI PASSAGENS" : "NADA CONSTA"));
            lblStatus.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16));
            lblStatus.setForeground(corTexto);
           
            JLabel lblQtd = new JLabel("Quantidade de registros: " + ficha.getQuantidadeAntecedentes());
            lblQtd.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
           
            JLabel lblUltima = new JLabel("Última Ocorrência: " + ficha.getDataUltimaOcorrencia());
            lblUltima.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
           
            JLabel lblObs = new JLabel("Observações: " + ficha.getObservacoesAntecedentes());
            lblObs.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));


            painelStatus.add(lblStatus);
            painelStatus.add(Box.createVerticalStrut(8));
            painelStatus.add(lblQtd);
            painelStatus.add(lblUltima);
            painelStatus.add(lblObs);


            // 5. Montagem do painel de conteúdo
            painelPrincipal.add(lblTitulo);
            painelPrincipal.add(Box.createVerticalStrut(15));
            painelPrincipal.add(separador);
            painelPrincipal.add(Box.createVerticalStrut(20));
            painelPrincipal.add(painelDados);
            painelPrincipal.add(Box.createVerticalStrut(20));
            painelPrincipal.add(painelStatus);
            painelPrincipal.add(Box.createVerticalGlue());


            // 6. Painel Fundo
            JPanel painelFundo = new JPanel(new java.awt.BorderLayout());
            painelFundo.setBackground(new java.awt.Color(248, 200, 220));
            painelFundo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            painelFundo.setPreferredSize(new java.awt.Dimension(500, 600));
            painelFundo.add(painelPrincipal, java.awt.BorderLayout.CENTER);


            // 7. Exibição da janela
            JOptionPane.showOptionDialog(
                null, painelFundo, "Consulta de Ficha Criminal",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, new Object[]{"Voltar"}, "Voltar"
            );
           
            ficha.listarOcorrencia();
            historicoGeral.registrarEventoSimples(policialLogado, "Consulta de Antecedentes: " + alvo.getNome());
        } else {
            JOptionPane.showMessageDialog(null, "CPF não encontrado no banco de dados.", "Aviso", JOptionPane.WARNING_MESSAGE);
        }
       
    }


    public static void verificarHistoricoPolicial() {
        if (policialLogado == null) {
            aviso("Nenhum policial logado na sessão.", "Erro de Sessão");
            return;
        }

        String matricula = policialLogado.getMatricula();

        // 1. Busca os boletins associados ao policial no banco de dados
        BoletimDAO bDAO = new BoletimDAO();
        List<UmBoletim> ocorrenciasAtendidas = bDAO.buscarBoletinsPorPolicial(matricula);

        // 2. Busca a lista de operações/logs textuais usando o seu HistoricoDAO
        HistoricoDAO hDAO = new HistoricoDAO();
        List<String> operacoesRealizadas = hDAO.buscarOperacoesPorPolicial(matricula);

        // 3. Monta o relatório textual formatado
        StringBuilder historico = new StringBuilder();
        historico.append("===========================================================\n");
        historico.append("          RELATÓRIO DE HISTÓRICO DO OFICIAL                \n");
        historico.append("===========================================================\n");
        historico.append("Policial: ").append(policialLogado.getNome()).append("\n");
        historico.append("Matrícula: ").append(matricula).append("\n");
        historico.append("-----------------------------------------------------------\n\n");

        // SEÇÃO A: Ocorrências Vinculadas
        historico.append("[ BOLETINS DE OCORRÊNCIA ASSUMIDOS ]\n\n");
        if (ocorrenciasAtendidas.isEmpty()) {
            historico.append("Nenhum boletim diretamente associado a este oficial.\n");
        } else {
            for (UmBoletim b : ocorrenciasAtendidas) {
                String descResumida = b.getDescricao().length() > 25 
                    ? b.getDescricao().substring(0, 22) + "..." 
                    : b.getDescricao();
                
                historico.append(String.format("ID: %-6d | Data: %-10s | Status: %-13s | Desc: %s\n", 
                    b.getId(), 
                    b.getData(), 
                    b.getStatus().toUpperCase(),
                    descResumida));
            }
        }
        historico.append("\n-----------------------------------------------------------\n\n");

        // SEÇÃO B: Histórico de Operações (Lista vinda da tabela umHistorico)
        historico.append("[ LOG DE OPERAÇÕES DO SISTEMA ]\n\n");
        if (operacoesRealizadas.isEmpty()) {
            historico.append("Nenhuma operação registrada na tabela de históricos para este oficial.\n");
        } else {
            for (String op : operacoesRealizadas) {
                historico.append("• ").append(op).append("\n");
            }
        }
        historico.append("\n===========================================================");

        // 4. Renderiza em uma caixa com barra de rolagem Swing
        javax.swing.JTextArea textArea = new javax.swing.JTextArea(historico.toString());
        textArea.setEditable(false);
        textArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12)); 
        
        javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(textArea);
        scrollPane.setPreferredSize(new java.awt.Dimension(650, 450));

        javax.swing.JOptionPane.showMessageDialog(
            null, 
            scrollPane, 
            "Meu Histórico Funcional (Banco de Dados)", 
            javax.swing.JOptionPane.INFORMATION_MESSAGE
        );
    }


    // =========================================================================
    //  MENU DO CIDADÃO
    // =========================================================================


   public static void chamarMenuCidadao() {
        // Emojis adicionados para dar uma cara mais moderna
        String[] opcoes = {
           "Registrar Boletim",
            "Verificar Status",
            "Meus Antecedentes",
            "Sair"
        };


        while (true) {
            // Criando uma mensagem de boas-vindas usando HTML para formatar melhor
            String mensagemBoasVindas = "<html><center>"
                    + "<b style='font-size:14px; color:#BE5A8C;'>Painel de Controle</b><br><br>"
                    + "Olá, <b>" + usuarioLogado.getNome() + "</b>!<br>"
                    + "O que você deseja fazer hoje?</center></html>";


            int escolha = exibirMenu(
                "Painel do Cidadão",
                mensagemBoasVindas, // Substituímos o texto antigo por essa variável
                opcoes
            );


            switch (escolha) {
                case 0:  registrarBoletim();             break;
                case 1:  verificarStatusBoletim();       break;
                case 2:  verificarAntecedentesCidadao(); break;
                default:
                    JOptionPane.showMessageDialog(null, "Sessão encerrada com sucesso.");
                    usuarioLogado = null;
                    telaInicial();
                    return;
            }
        }
    }


    public static void registrarBoletim() {
        while (true) {
            JTextField campoData       = campoCriado();
            JTextField campoRelato     = campoCriado();
            JTextField campoEvidencias = campoCriado();
            JComboBox<String> combo = new JComboBox<>(new String[]{"Feminicídio", "Agressão", "Violência Doméstica", "Sequestro"});
            combo.setFont(FONTE_CAMPO);


            JPanel form = criarPainelForm(
                "Data do Ocorrido (DD/MM/AAAA):",   campoData,
                "Relato detalhado do fato:",        campoRelato,
                "Evidências iniciais (se houver):", campoEvidencias,
                "Classificação da Ocorrência:",     combo
            );


            if (exibirFormulario("Boletim de Ocorrência", form) != JOptionPane.OK_OPTION) return;


            String dataInput = campoData.getText().trim();
            String relato = campoRelato.getText().trim();
            String evidencias = campoEvidencias.getText().trim();


            if (dataInput.isEmpty() || relato.isEmpty()) {
                aviso("Data e relato são obrigatórios!", "Erro");
                continue;
            }
            if (!isDataValida(dataInput) || parseData(dataInput).isAfter(LocalDate.now())) {
                erro("Data inválida ou futura!", "Erro");
                continue;
            }

            // Tratamento da conversão de formato de data se vier DD/MM/AAAA para ISO
            String dataFormatada = dataInput;
            if (dataInput.contains("/")) {
                String[] partes = dataInput.split("/");
                dataFormatada = partes[2] + "-" + partes[1] + "-" + partes[0];
            }

            UmaClassificacao.OpcaoViolencia op = UmaClassificacao.OpcaoViolencia.AGRESSAO;
            switch ((String) combo.getSelectedItem()) {
                case "Feminicídio": op = UmaClassificacao.OpcaoViolencia.FEMINICIDIO; break;
                case "Violência Doméstica": op = UmaClassificacao.OpcaoViolencia.VIOLENCIA_DOMESTICA; break;
                case "Sequestro": op = UmaClassificacao.OpcaoViolencia.SEQUESTRO; break;
            }

            // 1. Salvar Classificação no Banco e obter ID
            classificacaoBoletim = new UmaClassificacao(op);
            ClassificacaoDAO classificacaoDAO = new ClassificacaoDAO();
            int idClassificacaoBanco = classificacaoDAO.salvar(classificacaoBoletim);

            // 2. Salvar Status inicial ("registrado") no Banco e obter ID
            statusBoletim = new UmStatus("registrado");
            StatusDAO statusDAO = new StatusDAO();
            int idStatusBanco = statusDAO.salvar(statusBoletim);

            // 3. Gerar instância local temporária e Persistir Boletim final no Banco
            int idAleatorio = (int) (Math.random() * 9000) + 1000;
            boletimCadastrado = new UmBoletim(idAleatorio, relato, dataFormatada, evidencias);
            boletimCadastrado.adicionarClassificacao(classificacaoBoletim);
            boletimCadastrado.atualizarStatus(statusBoletim);

            System.out.println("DEBUG: Tentando salvar Boletim com o idUsuario = " + usuarioLogado.getId());
            BoletimDAO boletimDAO = new BoletimDAO();
            int idBoletimBanco = boletimDAO.salvar(boletimCadastrado, idStatusBanco, idClassificacaoBanco, 0, usuarioLogado.getId(), null);

            if (idBoletimBanco > 0) {
                boletimCadastrado.setId(idBoletimBanco); // Funcionando perfeitamente agora!
                sucesso("Boletim registrado com sucesso no banco de dados! ID: " + idBoletimBanco);
            } else {
                sucesso("Boletim " + idAleatorio + " registrado localmente.");
            }
            return;
        }
    }

   public static void verificarStatusBoletim() {
        BoletimDAO bDAO = new BoletimDAO();
        // 1. Busca TODOS os boletins associados ao id do usuário logado
        List<UmBoletim> meusBoletins = bDAO.buscarTodosPorUsuario(usuarioLogado.getId());

        if (meusBoletins.isEmpty()) {
            JOptionPane.showMessageDialog(
                null,
                "Você não possui nenhum boletim cadastrado no sistema.\nPor favor, registre uma ocorrência primeiro.",
                "Nenhum Registro",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // 2. Prepara o menu para o usuário escolher qual boletim deseja visualizar
        String[] opcoesBoletins = new String[meusBoletins.size()];
        for (int i = 0; i < meusBoletins.size(); i++) {
            UmBoletim b = meusBoletins.get(i);
            String descResumida = b.getDescricao().length() > 25 ? b.getDescricao().substring(0, 25) + "..." : b.getDescricao();
            opcoesBoletins[i] = "BO nº " + b.getId() + " | Status: " + b.getStatus().toUpperCase() + " | " + descResumida;
        }

        String selecao = (String) JOptionPane.showInputDialog(
            null,
            "Selecione qual boletim deseja verificar os detalhes:",
            "Meus Boletins de Ocorrência",
            JOptionPane.QUESTION_MESSAGE,
            null,
            opcoesBoletins,
            opcoesBoletins[0]
        );

        if (selecao == null) return;

        // 3. Encontra o boletim correspondente à seleção
        int indiceSelecionado = -1;
        for (int i = 0; i < opcoesBoletins.length; i++) {
            if (opcoesBoletins[i].equals(selecao)) {
                indiceSelecionado = i;
                break;
            }
        }
        UmBoletim boletimBanco = meusBoletins.get(indiceSelecionado);

        JPanel painelPrincipal = new JPanel();
        painelPrincipal.setLayout(new BoxLayout(painelPrincipal, BoxLayout.Y_AXIS));
        painelPrincipal.setBackground(Color.WHITE);
        painelPrincipal.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblTitulo = new JLabel("STATUS DO BOLETIM (Nº " + boletimBanco.getId() + ")");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(new Color(136, 14, 79));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JSeparator separador = new JSeparator();
        separador.setForeground(new Color(244, 143, 177));
        separador.setMaximumSize(new java.awt.Dimension(400, 5));

        JPanel painelDados = new JPanel();
        painelDados.setLayout(new BoxLayout(painelDados, BoxLayout.Y_AXIS));
        painelDados.setBackground(Color.WHITE);
        painelDados.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelDados.setMaximumSize(new java.awt.Dimension(400, 80));

        JLabel lblSub = new JLabel("Detalhes da Ocorrência:");
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        JLabel lblNome = new JLabel("Cidadão: " + usuarioLogado.getNome());
        lblNome.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        String tipoClass = "Não informada";
        if (boletimBanco.getClassificacaoBoletim() != null && !boletimBanco.getClassificacaoBoletim().isEmpty()) {
            tipoClass = boletimBanco.getClassificacaoBoletim().get(0).getTipoClassificacao();
        }
        JLabel lblClasse = new JLabel("Classificação: " + tipoClass);
        lblClasse.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        painelDados.add(lblSub);
        painelDados.add(Box.createVerticalStrut(5));
        painelDados.add(lblNome);
        painelDados.add(lblClasse);

        JPanel painelStatus = new JPanel();
        painelStatus.setLayout(new BoxLayout(painelStatus, BoxLayout.Y_AXIS));
        painelStatus.setBackground(new Color(227, 242, 253));
        painelStatus.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 5, 0, 0, new Color(33, 150, 243)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        painelStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelStatus.setMaximumSize(new java.awt.Dimension(400, 80));

        String statusAtual = boletimBanco.getStatus().toUpperCase();
        JLabel lblStatus = new JLabel("Status Atual: " + statusAtual);
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblStatus.setForeground(new Color(21, 101, 192));
        
        String explicacao = "O caso está em andamento no sistema.";
        if (statusAtual.contains("REGISTRADO")) {
            explicacao = "O caso foi registrado e aguarda análise da equipe.";
        } else if (statusAtual.contains("CANCELADO")) {
            explicacao = "Este boletim de ocorrência foi cancelado.";
        } else if (statusAtual.contains("CONCLUÍDO") || statusAtual.contains("CONCLUIDO")) {
            explicacao = "As investigações deste caso foram encerradas.";
        }

        JLabel lblInfo = new JLabel(explicacao);
        lblInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        painelStatus.add(lblStatus);
        painelStatus.add(Box.createVerticalStrut(8));
        painelStatus.add(lblInfo);

        painelPrincipal.add(lblTitulo);
        painelPrincipal.add(Box.createVerticalStrut(15));
        painelPrincipal.add(separador);
        painelPrincipal.add(Box.createVerticalStrut(20));
        painelPrincipal.add(painelDados);
        painelPrincipal.add(Box.createVerticalStrut(20));
        painelPrincipal.add(painelStatus);
        painelPrincipal.add(Box.createVerticalGlue());

        JPanel painelFundo = new JPanel(new java.awt.BorderLayout());
        painelFundo.setBackground(new Color(248, 200, 220));
        painelFundo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        painelFundo.setPreferredSize(new java.awt.Dimension(500, 600));
        painelFundo.add(painelPrincipal, java.awt.BorderLayout.CENTER);

        JOptionPane.showOptionDialog(
            null, painelFundo, "Acompanhamento de Ocorrência",
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
            null, new Object[]{"Voltar"}, "Voltar"
        );
    }


    public static void verificarAntecedentesCidadao() {
        // Busca do banco de dados real usando o CPF do usuário logado
        AntecedentesDAO antDAO = new AntecedentesDAO();
        Antecedentes ficha = antDAO.buscarPorCpfUsuario(usuarioLogado.getCpf());


        // Se não encontrar nenhuma linha para o cidadão, gera o objeto limpo por padrão
        if (ficha == null) {
            ficha = new Antecedentes(0, false, 101, "N/A", "Nada consta no banco de dados.");
        }


        JPanel painelPrincipal = new JPanel();
        painelPrincipal.setLayout(new BoxLayout(painelPrincipal, BoxLayout.Y_AXIS));
        painelPrincipal.setBackground(Color.WHITE);
        painelPrincipal.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));


        JLabel lblTitulo = new JLabel("FICHA DE ANTECEDENTES");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(new Color(136, 14, 79));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);


        JSeparator separador = new JSeparator();
        separador.setForeground(new Color(244, 143, 177));
        separador.setMaximumSize(new java.awt.Dimension(400, 5));


        JPanel painelDados = new JPanel();
        painelDados.setLayout(new java.awt.GridLayout(0, 1, 0, 5)); 
        painelDados.setBackground(Color.WHITE);
        painelDados.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelDados.setMaximumSize(new java.awt.Dimension(400, 80));


        JLabel lblSub = new JLabel("Dados do Cidadão:");
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 14));
       
        JLabel lblNome = new JLabel("Nome: " + usuarioLogado.getNome());
        lblNome.setFont(new Font("Segoe UI", Font.PLAIN, 14));
       
        JLabel lblCpf = new JLabel("CPF: " + usuarioLogado.getCpf());
        lblCpf.setFont(new Font("Segoe UI", Font.PLAIN, 14));


        painelDados.add(lblSub);
        painelDados.add(Box.createVerticalStrut(5));
        painelDados.add(lblNome);
        painelDados.add(lblCpf);


        JPanel painelStatus = new JPanel();
        painelStatus.setLayout(new BoxLayout(painelStatus, BoxLayout.Y_AXIS));
        painelStatus.setBackground(new Color(245, 245, 245));
       
        // Define as cores dinamicamente se possuir antecedentes criminais ou não
        Color corBorda = ficha.isPossuiAntecedentes() ? new Color(211, 47, 47) : new Color(76, 175, 80);
        Color corTexto = ficha.isPossuiAntecedentes() ? new Color(198, 40, 40) : new Color(46, 125, 50);
        String stringStatus = ficha.isPossuiAntecedentes() ? "CONSTA HISTÓRICO RECENTE" : "NADA CONSTA";


        painelStatus.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 5, 0, 0, corBorda),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        painelStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelStatus.setMaximumSize(new java.awt.Dimension(400, 90));


        JLabel lblStatus = new JLabel("Status: " + stringStatus);
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblStatus.setForeground(corTexto);
       
        JLabel lblHist = new JLabel("Observações: " + ficha.getObservacoesAntecedentes());
        lblHist.setFont(new Font("Segoe UI", Font.PLAIN, 13));
       
        JLabel lblOcorrencias = new JLabel("Quantidade de registros: " + ficha.getQuantidadeAntecedentes());
        lblOcorrencias.setFont(new Font("Segoe UI", Font.PLAIN, 13));


        painelStatus.add(lblStatus);
        painelStatus.add(Box.createVerticalStrut(8));
        painelStatus.add(lblHist);
        painelStatus.add(lblOcorrencias);


        painelPrincipal.add(lblTitulo);
        painelPrincipal.add(Box.createVerticalStrut(15));
        painelPrincipal.add(separador);
        painelPrincipal.add(Box.createVerticalStrut(20));
        painelPrincipal.add(painelDados);
        painelPrincipal.add(Box.createVerticalStrut(20));
        painelPrincipal.add(painelStatus);
        painelPrincipal.add(Box.createVerticalGlue());


        JPanel painelFundo = new JPanel(new java.awt.BorderLayout());
        painelFundo.setBackground(new Color(248, 200, 220));
        painelFundo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        painelFundo.setPreferredSize(new java.awt.Dimension(500, 600));
        painelFundo.add(painelPrincipal, java.awt.BorderLayout.CENTER);


        JOptionPane.showOptionDialog(
            null, painelFundo, "Consulta de Antecedentes",
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
            null, new Object[]{"Voltar"}, "Voltar"
        );
    }


}