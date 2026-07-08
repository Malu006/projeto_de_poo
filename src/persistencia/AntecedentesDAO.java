package persistencia;


import model.Antecedentes;
import java.util.ArrayList;
import java.util.List;


public class AntecedentesDAO {
   
    private Banco banco;


    public AntecedentesDAO() {
        this.banco = new Banco();
    }


    public int salvar(Antecedentes antecedentes, int idUsuario) {
        String sql = "INSERT INTO umAntecedente (quantidade_antecedentes, possui_antecedentes, data_ultima_ocorrencia, observacoes_antecedentes, usuario_id) VALUES (?, ?, ?, ?, ?)";


        List<Object> parametros = new ArrayList<>();
        parametros.add(antecedentes.getQuantidadeAntecedentes());
        parametros.add(antecedentes.isPossuiAntecedentes());
       
        try {
            parametros.add(java.sql.Date.valueOf(antecedentes.getDataUltimaOcorrencia()));
        } catch (Exception e) {
            parametros.add(new java.sql.Date(System.currentTimeMillis()));
        }
       
        parametros.add(antecedentes.getObservacoesAntecedentes());
        parametros.add(idUsuario > 0 ? idUsuario : null);


        int idAntecedenteGerado = 0;


        try {
            banco.conectar();
            idAntecedenteGerado = banco.executarPreparedStatementRetornandoId(sql, parametros);
            System.out.println("Registro de antecedentes salvo com sucesso! ID: " + idAntecedenteGerado);
        } catch (Exception e) {
            System.err.println("Erro ao salvar antecedentes: " + e.getMessage());
            e.printStackTrace();
        } finally {
            banco.fechar();
        }


        return idAntecedenteGerado;
    }


    public Antecedentes buscarPorCpfUsuario(String cpf) {
        String sql = "SELECT a.* FROM antecedentes a " +
             "JOIN umUsuario u ON a.id_usuario_ant = u.id_usuario " +
             "JOIN umaPessoa p ON u.cpf_pessoa = p.cpf " +
             "WHERE p.cpf = ?";
        Antecedentes ficha = null;


        try {
            banco.conectar();
            java.sql.PreparedStatement pstm = banco.getConexao().prepareStatement(sql);
            pstm.setString(1, cpf);
           
            java.sql.ResultSet rs = pstm.executeQuery();
            if (rs.next()) {
                ficha = new Antecedentes(
                    rs.getInt("quantidade_antecedentes"),
                    rs.getBoolean("possui_antecedentes"),
                    101,
                    rs.getString("data_ultima_ocorrencia"),
                    rs.getString("observacoes_antecedentes")
                );
            }
            rs.close();
            pstm.close();
        } catch (Exception e) {
            System.err.println("Erro ao buscar antecedentes por CPF: " + e.getMessage());
        } finally {
            banco.fechar();
        }
        return ficha;
    }
}

