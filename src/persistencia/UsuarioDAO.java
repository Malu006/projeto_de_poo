package persistencia;


import java.util.ArrayList;
import java.util.List;


import model.UmUsuario;


public class UsuarioDAO {
    private Banco banco;


    public UsuarioDAO() {
        this.banco = new Banco();
    }


    public int salvar(UmUsuario usuario) {
        String sqlPessoa = "INSERT INTO umaPessoa (cpf, nome, email, dataNasc, senha, telefone, autenticado, endereco_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        List<Object> paramsPessoa = new ArrayList<>();
        paramsPessoa.add(usuario.getCpf());
        paramsPessoa.add(usuario.getNome());
        paramsPessoa.add(usuario.getEmail());
       
        try {
            paramsPessoa.add(java.sql.Date.valueOf(usuario.getdata_Nasc()));
        } catch (Exception e) {
            paramsPessoa.add(null);
        }
       
        paramsPessoa.add(usuario.getSenha());
        paramsPessoa.add(usuario.getTelefone());
        paramsPessoa.add(usuario.isAutenticado());
       
        if (usuario.getEnderecoId() > 0) {
            paramsPessoa.add(usuario.getEnderecoId());
        } else {
            paramsPessoa.add(null);
        }


        String sqlUsuario = "INSERT INTO umUsuario (cpf_pessoa) VALUES (?)";
        List<Object> paramsUsuario = new ArrayList<>();
        paramsUsuario.add(usuario.getCpf());


        int idUsuarioGerado = 0;


        try {
            banco.conectar();
           
            banco.executarPreparedStatement(sqlPessoa, paramsPessoa);
           
            idUsuarioGerado = banco.executarPreparedStatementRetornandoId(sqlUsuario, paramsUsuario);
           
            System.out.println("Usuário cadastrado com sucesso! ID do Usuário: " + idUsuarioGerado);
           
        } catch (Exception e) {
            System.err.println("Erro ao salvar usuário: " + e.getMessage());
            e.printStackTrace();
        } finally {
            banco.fechar();
        }


        return idUsuarioGerado;
    }


    public boolean existeCpf(String cpf) {
        String sql = "SELECT COUNT(*) FROM umaPessoa WHERE cpf = ?";
        try {
            banco.conectar();
            java.sql.PreparedStatement ps = banco.getConexao().prepareStatement(sql);
            ps.setString(1, cpf);
            java.sql.ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            System.err.println("Erro ao verificar CPF: " + e.getMessage());
        } finally {
            banco.fechar();
        }
        return false;
    }


    public UmUsuario buscarPorEmailESenha(String email, String senha) {
        String sql = "SELECT * FROM umaPessoa WHERE email = ? AND senha = ?";
        UmUsuario usuario = null;


        try {
            banco.conectar();
            java.sql.PreparedStatement pstm = banco.getConexao().prepareStatement(sql);
            pstm.setString(1, email);
            pstm.setString(2, senha);
           
            java.sql.ResultSet rs = pstm.executeQuery();
            if (rs.next()) {
                usuario = new UmUsuario(
                    rs.getString("nome"),
                    rs.getString("cpf"),
                    rs.getString("email"),
                    rs.getString("dataNasc"),
                    rs.getString("senha"),
                    rs.getString("telefone")
                );
            }
            rs.close();
            pstm.close();
        } catch (Exception e) {
            System.err.println("Erro ao autenticar usuário: " + e.getMessage());
            e.printStackTrace();
        } finally {
            banco.fechar();
        }
        return usuario;
    }


    public UmUsuario buscarPorCpf(String cpf) {
    String sql = "SELECT * FROM umaPessoa WHERE cpf = ?";
    UmUsuario usuario = null;
    try {
        banco.conectar();
        java.sql.PreparedStatement pstm = banco.getConexao().prepareStatement(sql);
        pstm.setString(1, cpf);
        java.sql.ResultSet rs = pstm.executeQuery();
        if (rs.next()) {
            usuario = new UmUsuario(
                rs.getString("nome"),
                rs.getString("cpf"),
                rs.getString("email"),
                rs.getString("dataNasc"),
                rs.getString("senha"),
                rs.getString("telefone")
            );
        }
        rs.close();
        pstm.close();
    } catch (Exception e) {
        e.printStackTrace();
    } finally {
        banco.fechar();
    }
    return usuario;
}
}



