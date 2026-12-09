package pitiupi.vitrine.plugin;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.List;

import javax.swing.SwingUtilities;

import pitiupi.api.plugin.PluginWorkspace;
import pitiupi.control.ConnectionManager;
import pitiupi.models.Plugin;
import pitiupi.models.Messages.Message;
import pitiupi.net.tcp.TcpConnection;
import pitiupi.presentation.shell.LocalNetworkInfo;
import pitiupi.vitrine.GUI.VitrinePanel;
import pitiupi.vitrine.net.PedacoArquivoMessage;
import pitiupi.vitrine.net.PedidoArquivoMessage;
import pitiupi.vitrine.net.PerguntaVitrineMessage;
import pitiupi.vitrine.net.VitrineFechadaMessage;
import pitiupi.vitrine.net.VitrineMessage;

public class VitrinePlugin extends Plugin {

  private PluginWorkspace workspace;

  private VitrinePanel panel;

  @Override
  public List<Class<? extends Message>> getMessages() {
    return List.of(VitrineMessage.class, PerguntaVitrineMessage.class, VitrineFechadaMessage.class);
  }

  @Override
  public void receiveMessage(Message message) {
    SwingUtilities.invokeLater(() -> {
      if (message instanceof VitrineMessage vitrine) {
        if (vitrine.getDonoIp().equals(LocalNetworkInfo.bestLocalIpv4()))
          return;
        panel.getItensGerais().substituirItensDoDono(vitrine.getDonoIp(), vitrine.getItens());
      }
      if (message instanceof VitrineFechadaMessage fechada) {
        if (fechada.getDonoIp().equals(LocalNetworkInfo.bestLocalIpv4()))
          return;
        panel.getItensGerais().removerItensDoDono(fechada.getDonoIp());
      }
      if (message instanceof PerguntaVitrineMessage pergunta) {
        if (pergunta.getQuemPerguntouIp().equals(LocalNetworkInfo.bestLocalIpv4()))
          return;
        if (!panel.getMeusItens().isEmpty())
          panel.enviarVitrine();
      }
    });
  }

  @Override
  public boolean receiveBytes(TcpConnection connection, byte[] bytes) {
    try (ObjectInputStream entrada = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
      Object obj = entrada.readObject();
      if (obj instanceof PedidoArquivoMessage pedido) {
        panel.enviarArquivo(connection, pedido);        
      }
      if (obj instanceof PedacoArquivoMessage pedaco) {
        panel.receberPedaco(pedaco);
      }
      return true;

    } catch (Exception e) {
      return false;
    }
    // return super.receiveBytes(connection, bytes);
  }

  @Override
  public void createPlugin(ConnectionManager arg0, PluginWorkspace arg1) {
    this.workspace = arg1;
    this.panel = new VitrinePanel(arg0);
    bindShellWorkspaceContent(panel);
    installPeerActions(workspace.peerActions());
    panel.perguntarVitrines();
  }

  @Override
  public String getName() {
    return "Vitrine";
  }

  @Override
  public String getDisplayName() {
    return "É uma Vitrine meu";
  }

  @Override
  public String getAuthor() {
    return "Ja1";
  }

  @Override
  public String getVersion() {
    return "1.0.0";
  }

  @Override
  public String getDescription() {
    return "É uma vitrine, véi. Olha o q tem dentro e sla, vai e faz alguma coisa. Tem uns botão tb, ent clica neles";
  }

  @Override
  public String getIdentifier() {
    return "pitiupi.vitrine";
  }

}