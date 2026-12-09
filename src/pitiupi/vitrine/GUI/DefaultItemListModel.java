package pitiupi.vitrine.GUI;

import java.util.function.Consumer;

import javax.swing.DefaultListModel;

import pitiupi.vitrine.model.ItemVitrine;

public abstract class DefaultItemListModel extends DefaultListModel<ItemVitrine> {

  private final Consumer<ItemVitrine> acao;

  protected DefaultItemListModel(Consumer<ItemVitrine> acao) {
    this.acao = acao;
  }

  public abstract boolean isMostraDono();

  public abstract String getLabelBotaoAcao();

  public void executarAcao(ItemVitrine item) {
    if (acao != null) {
      acao.accept(item);
    }
  }

  public void adicionarOuAtualizar(ItemVitrine item) {
    int indice = getIndice(item.itemId);
    if (indice >= 0) {
      set(indice, item);
    } else {
      addElement(item);
    }
  }

  public int getIndice(String itemId) {
    if (itemId == null) {
      return -1;
    }
    for (int i = 0; i < getSize(); i++) {
      if (itemId.equals(getElementAt(i).itemId)) {
        return i;
      }
    }
    return -1;
  }
}
