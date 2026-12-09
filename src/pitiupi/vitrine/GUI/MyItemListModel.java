package pitiupi.vitrine.GUI;

import java.util.function.Consumer;

import pitiupi.vitrine.model.ItemVitrine;

public class MyItemListModel extends DefaultItemListModel {

  public MyItemListModel(Consumer<ItemVitrine> aoExcluir) {
    super(aoExcluir);
  }

  @Override
  public boolean isMostraDono() {
    return false;
  }

  @Override
  public String getLabelBotaoAcao() {
    return "Excluir";
  }

  @Override
  public void executarAcao(ItemVitrine item) {
    removeElement(item);
    super.executarAcao(item);
  }
}
