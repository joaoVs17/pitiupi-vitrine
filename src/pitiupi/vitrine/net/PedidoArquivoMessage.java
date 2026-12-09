package pitiupi.vitrine.net;

import java.io.Serializable;

import pitiupi.models.Messages.Message;

public class PedidoArquivoMessage extends Message {

  private String itemId;

  public PedidoArquivoMessage(String itemId) {
    this.itemId = itemId;
  }

  public String getItemId() {
    return this.itemId;
  }

}
