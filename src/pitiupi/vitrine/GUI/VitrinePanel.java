package pitiupi.vitrine.GUI;

import pitiupi.control.ConnectionManager;
import pitiupi.vitrine.model.ItemVitrine;

import javax.swing.*;
import java.awt.*;

public class VitrinePanel extends JPanel {

  private ConnectionManager connectionManager;
  private final JList<ItemVitrine> lista = new JList<>();
  private final JPanel painel = new JPanel();
  private final JButton botaoAcao = new JButton();
  private final MyItemListModel meusItens = new MyItemListModel(this::onClickExcluir);
  private final GeneralItemListModel itensGerais = new GeneralItemListModel(this::onClickBaixar);

  public VitrinePanel(ConnectionManager connectionManager) {
    super(new BorderLayout());
    this.connectionManager = connectionManager;

    configurarLista();
    configurarPainel();
    mostrar(meusItens);

    add(new JScrollPane(lista), BorderLayout.CENTER);
    add(painel, BorderLayout.SOUTH);
  }

  public MyItemListModel getMeusItens() {
    return meusItens;
  }

  public GeneralItemListModel getItensGerais() {
    return itensGerais;
  }

  private void configurarLista() {
    lista.setCellRenderer(new ItemVitrineRenderer());
    lista.setFixedCellHeight(55);
    lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
  }

  private void configurarPainel() {
    painel.setLayout(new GridLayout(1, 4, 8, 0));

    JButton minhaVitrine = new JButton("Minha Vitrine");
    JButton geral = new JButton("Geral");
    JButton upload = new JButton("Upload");

    minhaVitrine.addActionListener(e -> onClickMinhaVitrine());
    geral.addActionListener(e -> onClickGeral());
    upload.addActionListener(e -> onClickUpload());
    botaoAcao.addActionListener(e -> onClickAcao());

    painel.add(minhaVitrine);
    painel.add(geral);
    painel.add(upload);
    painel.add(botaoAcao);
  }

  private void mostrar(DefaultItemListModel modelo) {
    lista.setModel(modelo);
    botaoAcao.setText(modelo.getLabelBotaoAcao());
  }

  private void onClickMinhaVitrine() {
    mostrar(meusItens);
  }

  private void onClickGeral() {
    mostrar(itensGerais);
  }

  private void onClickUpload() {
  }

  private void onClickAcao() {
    ItemVitrine item = lista.getSelectedValue();
    if (item != null) {
      ((DefaultItemListModel) lista.getModel()).executarAcao(item);
    }
  }

  private void onClickExcluir(ItemVitrine item) {
  }

  private void onClickBaixar(ItemVitrine item) {
  }

  private class ItemVitrineRenderer extends JPanel implements ListCellRenderer<ItemVitrine> {

    private final JLabel nome = new JLabel();
    private final JLabel detalhes = new JLabel();

    public ItemVitrineRenderer() {
      setLayout(new GridLayout(2, 1));
      add(nome);
      add(detalhes);
    }

    @Override
    public Component getListCellRendererComponent(
        JList<? extends ItemVitrine> list,
        ItemVitrine item,
        int index,
        boolean isSelected,
        boolean cellHasFocus) {
      DefaultItemListModel modelo = (DefaultItemListModel) list.getModel();

      nome.setText(item.nome);
      detalhes.setText(modelo.isMostraDono()
          ? formatarTamanho(item.tamanho) + " · " + item.donoNome
          : formatarTamanho(item.tamanho));

      setBackground(isSelected
          ? list.getSelectionBackground()
          : list.getBackground());

      nome.setForeground(isSelected
          ? list.getSelectionForeground()
          : list.getForeground());

      detalhes.setForeground(isSelected
          ? list.getSelectionForeground()
          : list.getForeground());

      return this;
    }
  }

  private String formatarTamanho(long tamanho) {
    return String.format("%.1f KB", tamanho / 1024.0);
  }
}
