package pitiupi.vitrine.net;

import pitiupi.models.Messages.Message;

public class PedacoArquivoMessage extends Message {

  private String itemId;
  private byte[] dados;
  private boolean ultimo;

  public PedacoArquivoMessage(String itemId, byte[] dados, boolean ultimo) {
    this.itemId = itemId;
    this.dados = dados;
    this.ultimo = ultimo;
  }

  public String getItemId() {
    return itemId;
  }

  public byte[] getDados() {
    return dados;
  }

  public boolean isUltimo() {
    return ultimo;
  }

}
