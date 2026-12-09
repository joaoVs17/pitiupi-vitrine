package pitiupi.vitrine.net;

import pitiupi.models.Messages.Message;

public class VitrineFechadaMessage extends Message {
  private String donoIp;

  public VitrineFechadaMessage() {
  }

  public VitrineFechadaMessage(String donoIp) {
    this.donoIp = donoIp;
  }

  public String getDonoIp() {
    return donoIp;
  }
}
