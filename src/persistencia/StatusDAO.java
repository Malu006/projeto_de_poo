package persistencia;


import model.UmStatus;
import java.util.ArrayList;
import java.util.List;


public class StatusDAO {
     private Banco banco;


    public StatusDAO() {
        this.banco = new Banco();
    }


    public int salvar(UmStatus status) {
        String sqlStatus = "INSERT INTO umStatus (tipo_status) VALUES (?)";
        List<Object> paramsStatus = new ArrayList<>();
        paramsStatus.add(status.getTipo());
       
        int idGerado = 0;
        try {
            banco.conectar();
            idGerado = banco.executarPreparedStatementRetornandoId(sqlStatus, paramsStatus);
            System.out.println("Status salvo com sucesso! ID: " + idGerado);
        } catch (Exception e) {
            System.err.println("Erro ao salvar status: " + e.getMessage());
            e.printStackTrace();
        } finally {
            banco.fechar();
        }
        return idGerado;
    }
}



