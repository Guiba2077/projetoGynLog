package classes;

// RF019: Login
public class Usuario {

    private String login;
    private String senha;

    public Usuario(String login, String senha) {
        this.login = login;
        this.senha = senha;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    /**
     * Valida se a senha fornecida é igual à senha do usuário.
     * @param inputSenha A senha a ser validada.
     * @return true se a senha for igual, false caso contrário.
     */
    // RF019: Login
    public boolean validarSenha(String inputSenha) {
        return this.senha.equals(inputSenha);
    }
}