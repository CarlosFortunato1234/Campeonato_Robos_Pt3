package Exercicio_avalitivo;

import java.io.FileInputStream;
import java.util.Properties;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Segui a classe Conexao.java da aula de banco de dados.
public abstract class Conexao {

    public static Connection getConnection() throws Exception {
        // O arquivo properties guarda a URL, o usuário e a senha fora do código.
        Properties config = new Properties();
        FileInputStream arquivo = new FileInputStream("connection.properties");
        try {
            config.load(arquivo);
        } finally {
            arquivo.close();
        }

        // Abro uma conexão para cada operação. No combate, os dois UPDATEs usam a mesma.
        return DriverManager.getConnection(config.getProperty("url"),
                config.getProperty("usuario"), config.getProperty("senha"));
    }

    // Recebo a conexão que deve ser fechada, em vez de guardar uma conexão global.
    public static void closeConnect(Connection conn) {
        try {
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException e) {
            System.out.println("[LOG] Erro ao fechar a conexão: " + e.getMessage());
        }
    }
}
