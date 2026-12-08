package Exercicio_avalitivo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class RoboDAO {

 // Variável utilizada para testar o rollback.
    private boolean falhaaipramimverumnegocio = false;

    // INSERT: os pontos de interrogação recebem os valores pelos setters do PreparedStatement.
    public void incluir(Robo robo) throws Exception {
        String sql = "INSERT INTO robo (codigo, nome, ataque, defesa, energia, vitorias, derrotas, empates, pontos, tipo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conexao = null;
        PreparedStatement comando = null;
        try {
            conexao = Conexao.getConnection();
            comando = conexao.prepareStatement(sql);
            comando.setInt(1, robo.getCodigo());
            comando.setString(2, robo.getNome());
            comando.setInt(3, robo.getAtaque());
            comando.setInt(4, robo.getDefesa());
            comando.setInt(5, robo.getEnergia());
            comando.setInt(6, robo.getVitorias());
            comando.setInt(7, robo.getDerrotas());
            comando.setInt(8, robo.getEmpates());
            comando.setInt(9, robo.getPontos());
            comando.setString(10, robo.getTipo().toLowerCase());
            if (comando.executeUpdate() != 1) {
                throw new Exception("O cadastro não foi realizado.");
            }
        } finally {
            fecharComando(comando);
            Conexao.closeConnect(conexao);
        }
    }

    // SELECT: semelhante ao getUsuarios() da aula, percorro o ResultSet com while.
    public ArrayList<Robo> listar() throws Exception {
        ArrayList<Robo> robos = new ArrayList<>();
        String sql = "SELECT * FROM robo ORDER BY codigo";
        Connection conexao = null;
        PreparedStatement comando = null;
        ResultSet resultado = null;
        try {
            conexao = Conexao.getConnection();
            comando = conexao.prepareStatement(sql);
            resultado = comando.executeQuery();
            while (resultado.next()) {
                robos.add(reconstruirRobo(resultado));
            }
        } finally {
            fecharResultado(resultado);
            fecharComando(comando);
            Conexao.closeConnect(conexao);
        }
        return robos;
    }

    private Robo reconstruirRobo(ResultSet resultado) throws Exception {
        int codigo = resultado.getInt("codigo");
        String nome = resultado.getString("nome");
        int ataque = resultado.getInt("ataque");
        int defesa = resultado.getInt("defesa");
        String tipo = resultado.getString("tipo");
        Robo robo;

        // O tipo é verificado somente para reconstruir a subclasse.
        if (tipo.equals("ofensivo")) {
            robo = new RoboOfensivo(codigo, nome, ataque, defesa);
        } else if (tipo.equals("defensivo")) {
            robo = new RoboDefensivo(codigo, nome, ataque, defesa);
        } else if (tipo.equals("equilibrado")) {
            robo = new RoboEquilibrado(codigo, nome, ataque, defesa);
        } else {
            throw new Exception("Tipo de robô inválido no banco: " + tipo);
        }
        robo.restaurarEstado(resultado.getInt("energia"), resultado.getInt("vitorias"),
                resultado.getInt("derrotas"), resultado.getInt("empates"), resultado.getInt("pontos"));
        return robo;
    }

    // Recuperação e ponto de folga alteram apenas um participante.
    public void atualizar(Robo robo) throws Exception {
        Connection conexao = null;
        try {
            conexao = Conexao.getConnection();
            atualizar(conexao, robo);
        } finally {
            Conexao.closeConnect(conexao);
        }
    }

    // Recebe a conexão para permitir que dois UPDATEs usem a mesma transação.
    private void atualizar(Connection conexao, Robo robo) throws Exception {
        String sql = "UPDATE robo SET energia = ?, vitorias = ?, derrotas = ?, empates = ?, pontos = ? WHERE codigo = ?";
        PreparedStatement comando = null;
        try {
            comando = conexao.prepareStatement(sql);
            comando.setInt(1, robo.getEnergia());
            comando.setInt(2, robo.getVitorias());
            comando.setInt(3, robo.getDerrotas());
            comando.setInt(4, robo.getEmpates());
            comando.setInt(5, robo.getPontos());
            comando.setInt(6, robo.getCodigo());
            if (comando.executeUpdate() != 1) {
                throw new Exception("Não foi possível atualizar o robô " + robo.getCodigo());
            }
        } finally {
            fecharComando(comando);
        }
    }

public void atualizarCombate(Robo robo1, Robo robo2) throws Exception {
    Connection conexao = null;

    try {
        conexao = Conexao.getConnection();

        // Desativa a confirmação automática das alterações.
        conexao.setAutoCommit(false);

        try {
            // Atualiza o primeiro robô.
            atualizar(conexao, robo1);

            // Simula uma falha para demonstrar o rollback.
            if (falhaaipramimverumnegocio == true) {
                throw new Exception("Falha controlada durante o combate!");
            }

            // Atualiza o segundo robô.
            atualizar(conexao, robo2);

            // Confirma as duas atualizações no banco.
            conexao.commit();

        } catch (Exception e) {

            // Desfaz as alterações caso aconteça algum erro.
            conexao.rollback();

            throw new Exception("Combate cancelado. Rollback executado: "
                    + e.getMessage());
        }

    } finally {
        // Encerra a conexão com o banco.
        Conexao.closeConnect(conexao);
    }
}

    public void excluir(int codigo) throws Exception {
        // A Main valida a regra. O WHERE também protege contra exclusão indevida.
        String sql = "DELETE FROM robo WHERE codigo = ? AND vitorias = 0 AND derrotas = 0 AND empates = 0";
        Connection conexao = null;
        PreparedStatement comando = null;
        try {
            conexao = Conexao.getConnection();
            comando = conexao.prepareStatement(sql);
            comando.setInt(1, codigo);
            if (comando.executeUpdate() != 1) {
                throw new Exception("Robô inexistente ou com combates registrados.");
            }
        } finally {
            fecharComando(comando);
            Conexao.closeConnect(conexao);
        }
    }

    // O finally chama estes métodos mesmo quando ocorre um erro no SQL.
    // Cada fechamento trata seu próprio erro para não impedir os demais.
    private void fecharComando(PreparedStatement comando) {
        try {
            if (comando != null) {
                comando.close();
            }
        } catch (SQLException e) {
            System.out.println("[LOG] Erro ao fechar o comando: " + e.getMessage());
        }
    }

    private void fecharResultado(ResultSet resultado) {
        try {
            if (resultado != null) {
                resultado.close();
            }
        } catch (SQLException e) {
            System.out.println("[LOG] Erro ao fechar o resultado: " + e.getMessage());
        }
    }
}
