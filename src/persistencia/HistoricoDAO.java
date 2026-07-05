package persistencia;


import model.UmHistorico;
import model.UmPolicial;
import java.util.ArrayList;
import java.util.List;


public class HistoricoDAO {


    private Banco banco;


    public HistoricoDAO() {
        this.banco = new Banco();
    }


    // Passamos o histórico e o policial específico ao qual esse registro de atividade pertence
    public int salvar(UmHistorico historico, UmPolicial policial) {
       
        String sqlHistorico = "INSERT INTO umHistorico (lista_ocorrencias, ultima_atividade, lista_operacoes, matricula_policial_historico) VALUES (?, ?, ?, ?)";


        // Converter a lista de operações em uma única String para caber no VARCHAR do banco
        String operacoesTexto = String.join(" | ", historico.getListaOperacoes());
       
        // Você pode fazer uma lógica parecida para mapear as ocorrências se necessário,
        // por enquanto vamos mandar um texto padrão ou vazio caso esteja criando o histórico inicial
        String ocorrenciasTexto = "Lista de ocorrências vinculadas";


        List<Object> paramsHistorico = new ArrayList<>();
        paramsHistorico.add(ocorrenciasTexto);
       
        // Tratamento da Data de última atividade
        try {
            // Se a sua string vier com barras (Ex: "dd/MM/yyyy"), é preciso converter para o formato ISO ("yyyy-MM-dd") do MySQL
            String dataFormatada = historico.getDataUltimaAtividade();
            if (dataFormatada.contains("/") && dataFormatada.length() >= 10) {
                String[] partes = dataFormatada.split(" ")[0].split("/");
                dataFormatada = partes[2] + "-" + partes[1] + "-" + partes[0];
            }
            paramsHistorico.add(java.sql.Date.valueOf(dataFormatada));
        } catch (Exception e) {
            paramsHistorico.add(new java.sql.Date(System.currentTimeMillis())); // Fallback para a data atual se falhar
        }
       
        paramsHistorico.add(operacoesTexto);
        paramsHistorico.add(policial.getMatricula()); // Garante o vínculo da FK com a tabela umPolicial


        int idGerado = 0;


        try {
            banco.conectar();
            idGerado = banco.executarPreparedStatementRetornandoId(sqlHistorico, paramsHistorico);
            System.out.println("Histórico registrado com sucesso no banco de dados! ID: " + idGerado);
        } catch (Exception e) {
            System.err.println("Erro ao salvar histórico: " + e.getMessage());
            e.printStackTrace();
        } finally {
            banco.fechar();
        }


        return idGerado;
    }


    public List<String> buscarOperacoesPorPolicial(String matricula) {
        String sql = "SELECT lista_operacoes FROM umHistorico WHERE matricula_policial_historico = ?";
        List<String> operacoes = new ArrayList<>();


        try {
            banco.conectar();
            java.sql.PreparedStatement pstm = banco.getConexao().prepareStatement(sql);
            pstm.setString(1, matricula);
           
            java.sql.ResultSet rs = pstm.executeQuery();
            while (rs.next()) {
                String textoCompleto = rs.getString("lista_operacoes");
                if (textoCompleto != null && !textoCompleto.isEmpty()) {
                    // Divide a string salva usando o delimitador " | " e adiciona na lista
                    for (String op : textoCompleto.split(" \\| ")) {
                        operacoes.add(op);
                    }
                }
            }
            rs.close();
            pstm.close();
        } catch (Exception e) {
            System.err.println("Erro ao carregar histórico: " + e.getMessage());
        } finally {
            banco.fechar();
        }
        return operacoes;
    }


    public void atualizarOperacoes(String matricula, String novaOperacao) {
        // Este método adiciona uma nova operação concatenando no registro existente do banco
        String sqlBuscar = "SELECT id_historico, lista_operacoes FROM umHistorico WHERE matricula_policial_historico = ? ORDER BY id_historico DESC LIMIT 1";
        String sqlUpdate = "UPDATE umHistorico SET lista_operacoes = ?, ultima_atividade = ? WHERE id_historico = ?";
       
        try {
            banco.conectar();
            // 1. Busca o último histórico registrado
            java.sql.PreparedStatement pstmBuscar = banco.getConexao().prepareStatement(sqlBuscar);
            pstmBuscar.setString(1, matricula);
            java.sql.ResultSet rs = pstmBuscar.executeQuery();
           
            String operacoesAtualizadas = novaOperacao;
            int idHistorico = -1;
           
            if (rs.next()) {
                idHistorico = rs.getInt("id_historico");
                String antigas = rs.getString("lista_operacoes");
                if (antigas != null && !antigas.isEmpty()) {
                    operacoesAtualizadas = antigas + " | " + novaOperacao;
                }
            }
            rs.close();
            pstmBuscar.close();
           
            // 2. Se achou um histórico, atualiza-o. Se não, você pode criar um novo usando seu método salvar()
            if (idHistorico != -1) {
                java.sql.PreparedStatement pstmUpdate = banco.getConexao().prepareStatement(sqlUpdate);
                pstmUpdate.setString(1, operacoesAtualizadas);
                pstmUpdate.setDate(2, new java.sql.Date(System.currentTimeMillis()));
                pstmUpdate.setInt(3, idHistorico);
                pstmUpdate.executeUpdate();
                pstmUpdate.close();
            }
        } catch (Exception e) {
            System.err.println("Erro ao atualizar operações do histórico: " + e.getMessage());
        } finally {
            banco.fechar();
        }
    }
}

