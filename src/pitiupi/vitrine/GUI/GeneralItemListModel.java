package pitiupi.vitrine.GUI;

import java.util.List;
import java.util.function.Consumer;

import pitiupi.vitrine.model.ItemVitrine;

public class GeneralItemListModel extends DefaultItemListModel {

  public GeneralItemListModel(Consumer<ItemVitrine> aoBaixar) {
    super(aoBaixar);
  }

  @Override
  public boolean isMostraDono() {
    return true;
  }

  @Override
  public String getLabelBotaoAcao() {
    return "Baixar";
  }

  public void substituirItensDoDono(String donoIp, List<ItemVitrine> itens) {
    removerItensDoDono(donoIp);
    for (ItemVitrine item : itens) {
      addElement(item);
    }
  }

  public void removerItensDoDono(String donoIp) {
    for (int i = getSize() - 1; i >= 0; i--) {
      if (donoIp != null && donoIp.equals(getElementAt(i).donoIp)) {
        remove(i);
      }
    }
  }
}
