package persistencia;


import model.UmPolicial;
import java.util.ArrayList;
import java.util.List;


public class PolicialDAO {
    private Banco banco;


    public PolicialDAO() {
        this.banco = new Banco();
    }


    public void salvar(UmPolicial policial) {
        String sqlPessoa = "INSERT INTO umaPessoa (cpf, nome, email, dataNasc, senha, telefone, autenticado, endereco_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        List<Object> paramsPessoa = new ArrayList<>();
        paramsPessoa.add(policial.getCpf());
        paramsPessoa.add(policial.getNome());
        paramsPessoa.add(policial.getEmail());
       
        try {
            paramsPessoa.add(java.sql.Date.valueOf(policial.getdata_Nasc()));
        } catch (Exception e) {
            paramsPessoa.add(null);
        }
       
        paramsPessoa.add(policial.getSenha());
        paramsPessoa.add(policial.getTelefone());
        paramsPessoa.add(policial.isAutenticado());
       
        if (policial.getEnderecoId() > 0) {
            paramsPessoa.add(policial.getEnderecoId());
        } else {
            paramsPessoa.add(null);
        }


        String sqlPolicial = "INSERT INTO umPolicial (matricula, patente, emServico, cpf_pessoa) VALUES (?, ?, ?, ?)";
        List<Object> paramsPolicial = new ArrayList<>();
        paramsPolicial.add(policial.getMatricula());
        paramsPolicial.add(policial.getPatente());
        paramsPolicial.add(policial.isEmServico());
        paramsPolicial.add(policial.getCpf());


        try {
            banco.conectar();
            banco.executarPreparedStatement(sqlPessoa, paramsPessoa);
            banco.executarPreparedStatement(sqlPolicial, paramsPolicial);
            System.out.println("Policial e seus dados de Pessoa salvos com sucesso!");
        } catch (Exception e) {
            System.err.println("Erro ao salvar policial: " + e.getMessage());
            e.printStackTrace();
        } finally {
            banco.fechar();
        }
    }


    public UmPolicial buscarPorMatriculaESenha(String matricula, String senha) {
    String sql = "SELECT p.*, pol.* FROM umPolicial pol " +
                 "JOIN umaPessoa p ON pol.cpf_pessoa = p.cpf " +
                 "WHERE pol.matricula = ? AND p.senha = ?";
    UmPolicial policial = null;


    try {
        banco.conectar();
        java.sql.PreparedStatement pstm = banco.getConexao().prepareStatement(sql);
        pstm.setString(1, matricula);
        pstm.setString(2, senha);
       
        java.sql.ResultSet rs = pstm.executeQuery();
        if (rs.next()) {
            // Pegando os dados do banco
            String nome = rs.getString("nome");
            String cpf = rs.getString("cpf");
            String email = rs.getString("email");
            String dataNasc = rs.getString("dataNasc");
            String senhaBanco = rs.getString("senha");
            String telefone = rs.getString("telefone");
            String mat = rs.getString("matricula");
            String patente = rs.getString("patente");
            boolean emServico = rs.getBoolean("emServico");


            policial = new UmPolicial(nome, cpf, email, dataNasc, senhaBanco, telefone, mat, patente, emServico, false);
        }
        rs.close();
        pstm.close();
    } catch (Exception e) {
        System.err.println("Erro ao autenticar policial: " + e.getMessage());
        e.printStackTrace();
    } finally {
        banco.fechar();
    }
    return policial;
}
}

