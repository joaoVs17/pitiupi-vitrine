package pitiupi.vitrine.net;

import java.io.Serializable;
import java.util.List;

import pitiupi.models.Messages.Message;
import pitiupi.vitrine.model.ItemVitrine;


public class VitrineMessage extends Message {
  private String donoNome;
  private String donoIp;
  private int versao;
  private int pagina, totalPaginas;
  private List<ItemVitrine> itens;

  public VitrineMessage() {
  }

  public VitrineMessage(String donoNome, String donoIp, int versao,
      int pagina, int totalPaginas, List<ItemVitrine> itens) {
    this.donoNome = donoNome;
    this.donoIp = donoIp;
    this.versao = versao;
    this.pagina = pagina;
    this.totalPaginas = totalPaginas;
    this.itens = itens;
  }

  public String getDonoNome() {
    return donoNome;
  }

  public String getDonoIp() {
    return donoIp;
  }

  public int getVersao() {
    return versao;
  }

  public int getPagina() {
    return pagina;
  }

  public int getTotalPaginas() {
    return totalPaginas;
  }

  public List<ItemVitrine> getItens() {
    return itens;
  }
}