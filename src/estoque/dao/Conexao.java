package estoque.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class Conexao {

    private static final Path CONFIG = Paths.get("config", "db.properties");
    private static final Path SCRIPT = Paths.get("sql", "schema.sql");
    private static final String BANCO = "estoque";

    private static Properties config;

    private Conexao() {
    }

    public static Connection abrir() throws SQLException {
        return conectar(BANCO, "");
    }

    public static void criarTabelas() throws SQLException, IOException {
        String script = new String(Files.readAllBytes(SCRIPT), "UTF-8");
        try (Connection c = conectar("", "&allowMultiQueries=true"); Statement st = c.createStatement()) {
            st.execute(script);
        }
    }

    private static Connection conectar(String banco, String opcoes) throws SQLException {
        Properties p = carregarConfig();
        String url = "jdbc:mysql://" + p.getProperty("host", "localhost") + ":" + p.getProperty("porta", "3306")
                + "/" + banco + "?useSSL=false&allowPublicKeyRetrieval=true" + opcoes;
        return DriverManager.getConnection(url, p.getProperty("usuario", "root"), p.getProperty("senha", ""));
    }

    private static Properties carregarConfig() throws SQLException {
        if (config == null) {
            Properties p = new Properties();
            try (InputStream in = Files.newInputStream(CONFIG)) {
                p.load(in);
            } catch (IOException e) {
                throw new SQLException("Não foi possível ler " + CONFIG, e);
            }
            config = p;
        }
        return config;
    }
}
