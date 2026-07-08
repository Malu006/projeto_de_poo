package persistencia;


import model.UmBoletim;
import model.UmStatus;
import model.UmaClassificacao;

import java.util.ArrayList;
import java.util.List;


public class BoletimDAO {
   
    private Banco banco;


    public BoletimDAO() {
        this.banco = new Banco();
    }
   
    public int salvar(UmBoletim boletim, int idStatus, int idClassificacao, int idEndereco, int idUsuario, String matriculaPolicial) {
        String sql = "INSERT INTO umBoletim (descricao_boletim, data_boletim, evidencias_boletim, ativo, status_id, classificacao_id, endereco_id, usuario_id, matricula_policial) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        List<Object> parametros = new ArrayList<>();
        parametros.add(boletim.getDescricao()); 
        
        try {
            parametros.add(java.sql.Date.valueOf(boletim.getData())); 
        } catch (Exception e) {
            parametros.add(new java.sql.Date(System.currentTimeMillis())); 
        }
        
        parametros.add(boletim.getEvidencias()); 
        parametros.add(boletim.isAtivo());        
        
        parametros.add(idStatus > 0 ? idStatus : null);              
        parametros.add(idClassificacao > 0 ? idClassificacao : null); 
        parametros.add(idEndereco > 0 ? idEndereco : null);           
        parametros.add(idUsuario > 0 ? idUsuario : null);             
        parametros.add(matriculaPolicial != null && !matriculaPolicial.trim().isEmpty() ? matriculaPolicial : null); 

        int idBoletimGerado = 0;
        try {
            banco.conectar();
            idBoletimGerado = banco.executarPreparedStatementRetornandoId(sql, parametros);
            System.out.println("Boletim de Ocorrência registrado no banco de dados com sucesso! ID: " + idBoletimGerado);
        } catch (Exception e) {
            System.err.println("Erro ao salvar boletim de ocorrência: " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            banco.fechar();
        }

        return idBoletimGerado;
    }


    public void atualizarStatusBoletim(int idBoletim, int idNovoStatus) {
        String sql = "UPDATE umBoletim SET status_id = ? WHERE id_boletim = ?";
       
        try {
            banco.conectar();
            java.sql.PreparedStatement pstm = banco.getConexao().prepareStatement(sql);
            pstm.setInt(1, idNovoStatus);
            pstm.setInt(2, idBoletim);
           
            pstm.executeUpdate();
            pstm.close();
            System.out.println("Sucesso: Status do Boletim ID " + idBoletim + " atualizado no banco.");
        } catch (Exception e) {
            System.err.println("Erro ao atualizar status do boletim no banco: " + e.getMessage());
            e.printStackTrace();
        } finally {
            banco.fechar();
        }
    }

    public UmBoletim buscarUltimoPorUsuario(int idUsuario) {
        String sql = "SELECT b.id_boletim, b.descricao_boletim, b.data_boletim, b.evidencias_boletim, " +
                    "       c.tipo_classificacao, s.tipo_status " +
                    "FROM umBoletim b " +
                    "LEFT JOIN umaClassificacao c ON b.classificacao_id = c.id_classificacao " +
                    "LEFT JOIN umStatus s ON b.status_id = s.id_status " +
                    "WHERE b.usuario_id = ? " +
                    "ORDER BY b.id_boletim DESC LIMIT 1";

        UmBoletim boletim = null;

        try {
            banco.conectar();
            java.sql.PreparedStatement pstm = banco.getConexao().prepareStatement(sql);
            pstm.setInt(1, idUsuario);
            java.sql.ResultSet rs = pstm.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id_boletim");
                String desc = rs.getString("descricao_boletim");
                String data = rs.getString("data_boletim");
                String ev = rs.getString("evidencias_boletim");
                
                boletim = new UmBoletim(id, desc, data, ev);
                
                String tipoClass = rs.getString("tipo_classificacao");
                if (tipoClass != null) {
                    try {
                        UmaClassificacao.OpcaoViolencia op = UmaClassificacao.OpcaoViolencia.valueOf(tipoClass.toUpperCase());
                        boletim.adicionarClassificacao(new UmaClassificacao(op));
                    } catch(Exception e) {
                    }
                }
                
                String tipoStatus = rs.getString("tipo_status");
                if (tipoStatus != null) {
                    boletim.atualizarStatus(new UmStatus(tipoStatus));
                }
            }
            rs.close();
            pstm.close();
        } catch (Exception e) {
            System.err.println("Erro ao buscar status do boletim: " + e.getMessage());
            e.printStackTrace();
        } finally {
            banco.fechar();
        }

        return boletim;
    }

    public List<UmBoletim> buscarBoletinsNaoConcluidos() {
        // Busca os boletins filtrando para ignorar o status 'CONCLUIDO' ou 'CONCLUÍDO'
        String sql = "SELECT b.id_boletim, b.descricao_boletim, b.data_boletim, b.evidencias_boletim, " +
                    "       c.tipo_classificacao, s.tipo_status " +
                    "FROM umBoletim b " +
                    "LEFT JOIN umaClassificacao c ON b.classificacao_id = c.id_classificacao " +
                    "LEFT JOIN umStatus s ON b.status_id = s.id_status " +
                    "WHERE s.tipo_status NOT IN ('CONCLUIDO', 'CONCLUÍDO', 'Concluído', 'concluido') " +
                    "ORDER BY b.id_boletim DESC";

        List<UmBoletim> lista = new ArrayList<>();

        try {
            banco.conectar();
            java.sql.PreparedStatement pstm = banco.getConexao().prepareStatement(sql);
            java.sql.ResultSet rs = pstm.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id_boletim");
                String desc = rs.getString("descricao_boletim");
                String data = rs.getString("data_boletim");
                String ev = rs.getString("evidencias_boletim");
                
                UmBoletim b = new UmBoletim(id, desc, data, ev);
                
                // Recupera a classificação
                String tipoClass = rs.getString("tipo_classificacao");
                if (tipoClass != null) {
                    // Instancie de acordo com as regras da sua model UmaClassificacao
                    try {
                        UmaClassificacao.OpcaoViolencia op = UmaClassificacao.OpcaoViolencia.valueOf(tipoClass.toUpperCase());
                        b.adicionarClassificacao(new UmaClassificacao(op));
                    } catch(Exception e) {
                        // Fallback caso use String direta
                    }
                }
                
                // Recupera o Status
                String tipoStatus = rs.getString("tipo_status");
                if (tipoStatus != null) {
                    b.atualizarStatus(new UmStatus(tipoStatus));
                }
                
                lista.add(b);
            }
            rs.close();
            pstm.close();
        } catch (Exception e) {
            System.err.println("Erro ao listar boletins não concluídos: " + e.getMessage());
            e.printStackTrace();
        } finally {
            banco.fechar();
        }

        return lista;
    }
   
    public List<UmBoletim> buscarBoletinsPorPolicial(String matricula) {
        String sql = "SELECT b.id_boletim, b.descricao_boletim, b.data_boletim, s.tipo_status " +
                    "FROM umBoletim b " +
                    "LEFT JOIN umStatus s ON b.status_id = s.id_status " +
                    "WHERE b.matricula_policial = ? " +
                    "ORDER BY b.id_boletim DESC";
        
        List<UmBoletim> lista = new ArrayList<>();
        try {
            banco.conectar();
            java.sql.PreparedStatement pstm = banco.getConexao().prepareStatement(sql);
            pstm.setString(1, matricula);
            java.sql.ResultSet rs = pstm.executeQuery();
            
            while (rs.next()) {
                UmBoletim b = new UmBoletim(
                    rs.getInt("id_boletim"),
                    rs.getString("descricao_boletim"),
                    rs.getString("data_boletim"),
                    ""
                );
                String status = rs.getString("tipo_status");
                if (status != null) b.atualizarStatus(new UmStatus(status));
                lista.add(b);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            banco.fechar();
        }
        return lista;
    }

    public List<UmBoletim> buscarTodosPorUsuario(int idUsuario) {
        String sql = "SELECT b.id_boletim, b.descricao_boletim, b.data_boletim, s.tipo_status, c.tipo_classificacao " +
                    "FROM umBoletim b " +
                    "LEFT JOIN umStatus s ON b.status_id = s.id_status " +
                    "LEFT JOIN umaClassificacao c ON b.classificacao_id = c.id_classificacao " +
                    "WHERE b.usuario_id = ? " +
                    "ORDER BY b.id_boletim DESC";
        
        List<UmBoletim> lista = new ArrayList<>();
        try {
            banco.conectar();
            java.sql.PreparedStatement pstm = banco.getConexao().prepareStatement(sql);
            pstm.setInt(1, idUsuario);
            java.sql.ResultSet rs = pstm.executeQuery();
            
            while (rs.next()) {
                UmBoletim b = new UmBoletim(
                    rs.getInt("id_boletim"),
                    rs.getString("descricao_boletim"),
                    rs.getString("data_boletim"),
                    ""
                );
                
                String status = rs.getString("tipo_status");
                if (status != null) b.atualizarStatus(new UmStatus(status));
                
                String classe = rs.getString("tipo_classificacao");
                if (classe != null) {
                    try {
                        b.adicionarClassificacao(new UmaClassificacao(UmaClassificacao.OpcaoViolencia.valueOf(classe.toUpperCase())));
                    } catch(Exception e) {
                        // Fallback caso sua model trate de outra forma
                    }
                }
                lista.add(b);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            banco.fechar();
        }
        return lista;
    }
}

