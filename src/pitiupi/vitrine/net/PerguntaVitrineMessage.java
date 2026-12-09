package pitiupi.vitrine.net;

import pitiupi.models.Messages.Message;

public class PerguntaVitrineMessage extends Message {
  private String quemPerguntouIp;

  public PerguntaVitrineMessage() {
  }

  public PerguntaVitrineMessage(String quemPerguntouIp) {
    this.quemPerguntouIp = quemPerguntouIp;
  }

  public String getQuemPerguntouIp() {
    return quemPerguntouIp;
  }
}
