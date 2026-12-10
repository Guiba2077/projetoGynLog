package bancodedados;

import classes.Usuario;
import java.util.ArrayList;
import java.util.List;

public class MockBancoDados {

    /**
     * Retorna uma lista com 20 usuários pré-cadastrados para simulação.
     * O padrão é userX/123.
     * @return Uma lista de objetos Usuario.
     */
    // RF020: Banco de Login
    public static List<Usuario> getUsuariosIniciais() {
        List<Usuario> usuarios = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            String login = "user" + i;
            String senha = "123";
            usuarios.add(new Usuario(login, senha));
        }
        return usuarios;
    }
}
