package pitiupi.vitrine.GUI;

import pitiupi.control.ConnectionManager;
import pitiupi.application.messaging.MessageDispatcher;
import pitiupi.application.messaging.SendTarget;
import pitiupi.application.messaging.TransportMode;
import pitiupi.plugins.remote.Sha256;
import pitiupi.presentation.shell.LocalNetworkInfo;
import pitiupi.models.Messages.Message;
import pitiupi.net.tcp.TcpAttemptListener;
import pitiupi.net.tcp.TcpConnection;
import pitiupi.vitrine.model.ItemVitrine;
import pitiupi.vitrine.net.VitrineFechadaMessage;
import pitiupi.vitrine.net.PedacoArquivoMessage;
import pitiupi.vitrine.net.PedidoArquivoMessage;
import pitiupi.vitrine.net.PerguntaVitrineMessage;
import pitiupi.vitrine.net.VitrineMessage;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class VitrinePanel extends JPanel {

  private ConnectionManager connectionManager;
  private int versao;
  private final JList<ItemVitrine> lista = new JList<>();
  private final JPanel painel = new JPanel();
  private final JButton botaoAcao = new JButton();
  private final MyItemListModel meusItens = new MyItemListModel(this::onClickExcluir);
  private final GeneralItemListModel itensGerais = new GeneralItemListModel(this::onClickBaixar);
  private final Map<String, Path> arquivos = new ConcurrentHashMap<>();
  private final Map<String, Path> downloading = new ConcurrentHashMap<>();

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

  public Path getCaminho(String itemId) {
    return arquivos.get(itemId);
  }

  private void configurarLista() {
    lista.setCellRenderer(new ItemVitrineRenderer());
    lista.setFixedCellHeight(55);
    lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    lista.addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
        int indice = lista.locationToIndex(e.getPoint());
        if (indice < 0 || !lista.getCellBounds(indice, indice).contains(e.getPoint())) {
          lista.clearSelection();
        }
      }
    });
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
    JFileChooser seletor = new JFileChooser();
    seletor.setFileFilter(new FileNameExtensionFilter("PDF", "pdf"));
    seletor.setAcceptAllFileFilterUsed(false);
    if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
      return;
    }

    Path caminho = seletor.getSelectedFile().toPath();
    try {
      ItemVitrine item = new ItemVitrine();
      item.itemId = Sha256.of(caminho);
      item.nome = caminho.getFileName().toString();
      item.tamanho = Files.size(caminho);
      item.donoNome = connectionManager.getUserName();
      item.donoIp = LocalNetworkInfo.bestLocalIpv4();

      arquivos.put(item.itemId, caminho);
      meusItens.adicionarOuAtualizar(item);
      mostrar(meusItens);
      enviarVitrine();
    } catch (IOException e) {
      JOptionPane.showMessageDialog(this, "Não foi possível adicionar o arquivo: " + e.getMessage());
    }
  }

  public void perguntarVitrines() {
    PerguntaVitrineMessage pergunta = new PerguntaVitrineMessage(LocalNetworkInfo.bestLocalIpv4());
    MessageDispatcher.send(connectionManager, pergunta,
        SendTarget.broadcastAll(), TransportMode.MULTICAST_UDP);
  }

  public void enviarVitrine() {
    Message mensagem;
    if (meusItens.isEmpty()) {
      mensagem = new VitrineFechadaMessage(LocalNetworkInfo.bestLocalIpv4());
    } else {
      versao++;
      mensagem = new VitrineMessage(
          connectionManager.getUserName(),
          LocalNetworkInfo.bestLocalIpv4(),
          versao, 1, 1,
          new ArrayList<>(Collections.list(meusItens.elements())));
    }
    MessageDispatcher.send(connectionManager, mensagem,
        SendTarget.broadcastAll(), TransportMode.MULTICAST_UDP);
  }

  private void onClickAcao() {
    ItemVitrine item = lista.getSelectedValue();
    if (item != null) {
      ((DefaultItemListModel) lista.getModel()).executarAcao(item);
    }
  }

  private void onClickExcluir(ItemVitrine item) {
    arquivos.remove(item.itemId);
    enviarVitrine();
  }

  private void onClickBaixar(ItemVitrine item) {
    JFileChooser seletor = new JFileChooser();
    seletor.setSelectedFile(new File(item.nome));
    if (seletor.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
      return;
    
    try {
      Files.write(seletor.getSelectedFile().toPath(), new byte[0]);
    } catch (IOException e) {
      msg("Não foi possível salvar em " + seletor.getSelectedFile().toPath() + ": " + e.getMessage());
      return;
    }
    downloading.put(item.itemId, seletor.getSelectedFile().toPath());
    connectionManager.connectPluginTcpAsync(item.donoIp, "pitiupi.vitrine", "pitiupi.vitrine",
        new TcpAttemptListener() {
          public void onConnecting(String arg0) {
            // Um dia...
          };

          public void onSuccess(pitiupi.net.tcp.TcpConnection arg0) {
            try {
              arg0.send(new PedidoArquivoMessage(item.itemId).toByteArray());
            } catch (Exception e) {
              downloading.remove(item.itemId);
              msg("Houve um erro baixando o arquivo -> " + item.nome + ": " + e.getMessage());
            }
          };

          public void onFailure(String arg0) {
            downloading.remove(item.itemId);
            msg("Não foi possível baixar o arquivo -> " + item.nome + ": " + arg0);
          };

        });
  }

  private void msg(String str) {
    JOptionPane.showMessageDialog(this, str);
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

      Color fundo = isSelected ? list.getSelectionBackground() : list.getBackground();
      Color texto = isSelected ? list.getSelectionForeground() : list.getForeground();

      setBackground(new Color(fundo.getRGB()));
      nome.setForeground(new Color(texto.getRGB()));
      detalhes.setForeground(new Color(texto.getRGB()));

      return this;
    }
  }

  private String formatarTamanho(long tamanho) {
    return String.format("%.1f KB", tamanho / 1024.0);
  }

  // Não sei se devia estar aqui, mas tá mais fácil assim
  public void enviarArquivo(TcpConnection conexao, PedidoArquivoMessage pedido) {
    Path caminho = getCaminho(pedido.getItemId());
    if (caminho == null)
      return;
    try (InputStream entrada = Files.newInputStream(caminho)) {
      byte[] dados;
      while ((dados = entrada.readNBytes(64 * 1024)).length > 0) {
        conexao.send(new PedacoArquivoMessage(pedido.getItemId(), dados, false).toByteArray());
      }
      conexao.send(new PedacoArquivoMessage(pedido.getItemId(), new byte[0], true).toByteArray()); // Essa é a última
                                                                                                   // parte
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  public void receberPedaco(PedacoArquivoMessage pedaco) {
    Path destino = downloading.get(pedaco.getItemId());
    if (destino == null) return;
    try {
      Files.write(destino, pedaco.getDados(), StandardOpenOption.APPEND);
      if (!pedaco.isUltimo()) return;
      downloading.remove(pedaco.getItemId());
      if (Sha256.of(destino).equals(pedaco.getItemId())) {
        SwingUtilities.invokeLater(() -> msg("Download concluído: " + destino.getFileName()));
      } else {
        Files.delete(destino);
        SwingUtilities.invokeLater(() -> msg("Arquivo corrompido, download descartado: " + destino.getFileName()));
      }
    } catch (Exception e) {
      downloading.remove(pedaco.getItemId());
      SwingUtilities.invokeLater(() -> msg("Erro ao gravar " + destino.getFileName() + ": " + e.getMessage()));
    }
  }
}
