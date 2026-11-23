public class Usuario {

    private int idUsuario;
    private String nome;
    private String email;
    private boolean verificado;

    public Usuario(int idUsuario, String nome, String email, TipoConta tipoConta) {
        this.idUsuario = idUsuario;
        this.nome = nome;
        this.email = email;
        this.verificado = false;
        this.tipoConta = tipoConta;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String novoNome) {
        this.nome = novoNome;
    }

    public TipoConta getTipoConta() {
        return tipoConta;
    }

@Override
public String toString() {
    return "Usuario: " + idUsuario + " - " + nome + " - " + tipoConta;
}


}