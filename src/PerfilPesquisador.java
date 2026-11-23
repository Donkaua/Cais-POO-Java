
import java.util.ArrayList;
import java.util.List;
Import java.util.List;

public class PerfilPesquisador implements Matchable {

    private int idPerfil;
    private Usuario usuario;
    private String instituicao;
    private String areaConhecimento;
    private List<String> odsAtuacao = new ArrayList<>();

    public PerfilPesquisador(int idPerfil, Usuario usuario, String instituicao, String areaConhecimento) {

        if (usuario == null) {
            throw new IllegalArgumentException(
                "O perfil precisa de um usuario."
            );
        }

        if (usuario.getTipoConta() != TipoConta.PESQUISADOR) {
            throw new IllegalArgumentException(
                "O usuario precisa ser do tipo PESQUISADOR."
            );
        }

        if (instituicao == null || instituicao.isBlank()) {
            throw new IllegalArgumentException(
                "A instituicao nao pode estar vazia."
            );
        }

            if (areaConhecimento == null || areaConhecimento.isBlank()) {
            throw new IllegalArgumentException(
                "A area de conhecimento nao pode estar vazia."
            );
        }

        this.idPerfil = idPerfil;
        this.usuario = usuario;
        this.instituicao = instituicao;
        this.areaConhecimento = areaConhecimento;
    }

    public String getNomeUsuario() {
        if (usuario != null) {
            return usuario.getNome();
        }

        return "Nenhum usuário associado";
    }

    public boolean possuiUsuarioPesquisador() {
        return usuario != null &&
               usuario.getTipoConta() == TipoConta.PESQUISADOR;
    }


public void adicionarOds(String ods) {

    if (ods == null || ods.isBlank()) {
        throw new IllegalArgumentException(
            "A ODS nao pode estar vazia."
        );
    }

    if (!odsAtuacao.contains(ods)) {
     odsAtuacao.add(ods);
    }

public void listarOds() {

    for (String ods : odsAtuacao) {
        System.out.println(ods);
    }
}

@Override
public List<String> getTagsOds() {
    return List.copyOf(odsAtuacao);
}



@Override
public String getAreaConhecimento() {
    return areaConhecimento;
}

}
