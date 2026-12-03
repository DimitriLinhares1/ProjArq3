package com.lojajogos.front.view;

import com.lojajogos.front.client.CatalogoException;
import com.lojajogos.front.controller.CadastroJogoController;
import com.lojajogos.front.model.Jogo;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Locale;

public class TelaCadastro extends JFrame {

    private static final Locale BR = Locale.forLanguageTag("pt-BR");

    private final CadastroJogoController controller;

    private final JTextField campoTitulo = new JTextField(15);
    private final JTextField campoGenero = new JTextField(10);
    private final JTextField campoPlataforma = new JTextField(10);
    private final JTextField campoPreco = new JTextField(8);
    private final JTextField campoQuantidade = new JTextField("1", 5);
    private final JTextField campoNovoPreco = new JTextField(8);

    private final DefaultTableModel modeloTabela = new DefaultTableModel(
            new String[]{"ID", "Título", "Gênero", "Plataforma", "Preço (R$)", "Qtd"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modeloTabela);

    public TelaCadastro(CadastroJogoController controller) {
        super("Catálogo - Loja de Jogos");
        this.controller = controller;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(780, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                preencherNovoPrecoComSelecionado();
            }
        });

        add(montarPainelCadastro(), BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(montarPainelOperacoes(), BorderLayout.SOUTH);

        atualizarTabela();
    }

    private JPanel montarPainelCadastro() {
        JPanel painel = new JPanel(new GridLayout(0, 4, 8, 6));
        painel.setBorder(BorderFactory.createTitledBorder("Cadastrar novo jogo"));

        painel.add(new JLabel("Título:"));
        painel.add(campoTitulo);
        painel.add(new JLabel("Gênero:"));
        painel.add(campoGenero);

        painel.add(new JLabel("Plataforma:"));
        painel.add(campoPlataforma);
        painel.add(new JLabel("Preço (R$):"));
        painel.add(campoPreco);

        painel.add(new JLabel("Quantidade:"));
        painel.add(campoQuantidade);
        painel.add(new JLabel());
        JButton btnCadastrar = new JButton("Cadastrar jogo");
        btnCadastrar.addActionListener(e -> aoCadastrar());
        painel.add(btnCadastrar);

        return painel;
    }

    private JPanel montarPainelOperacoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        painel.setBorder(BorderFactory.createTitledBorder("Jogo selecionado na tabela"));

        painel.add(new JLabel("Novo preço (R$):"));
        painel.add(campoNovoPreco);

        JButton btnAtualizarPreco = new JButton("Atualizar preço");
        btnAtualizarPreco.addActionListener(e -> aoAtualizarPreco());
        painel.add(btnAtualizarPreco);

        JButton btnVender = new JButton("Vender (remover do estoque)");
        btnVender.addActionListener(e -> aoVender());
        painel.add(btnVender);

        JButton btnRecarregar = new JButton("Recarregar lista");
        btnRecarregar.addActionListener(e -> atualizarTabela());
        painel.add(btnRecarregar);

        return painel;
    }


    private void aoCadastrar() {
        try {
            String titulo = campoTitulo.getText().trim();
            if (titulo.isEmpty()) {
                aviso("Informe o título do jogo.");
                return;
            }
            double preco = lerPreco(campoPreco.getText());
            int quantidade = Integer.parseInt(campoQuantidade.getText().trim());

            controller.cadastrarJogo(titulo, campoGenero.getText().trim(),
                    campoPlataforma.getText().trim(), preco, quantidade);

            limparCamposCadastro();
            atualizarTabela();
        } catch (NumberFormatException ex) {
            aviso("Preço e quantidade devem ser números válidos.");
        } catch (CatalogoException ex) {
            erro(ex.getMessage());
        }
    }

    private void aoAtualizarPreco() {
        Integer id = idSelecionado();
        if (id == null) {
            aviso("Selecione um jogo na tabela.");
            return;
        }
        try {
            controller.atualizarPreco(id, lerPreco(campoNovoPreco.getText()));
            atualizarTabela();
        } catch (NumberFormatException ex) {
            aviso("Informe um preço válido.");
        } catch (CatalogoException ex) {
            erro(ex.getMessage());
        }
    }

    private void aoVender() {
        Integer id = idSelecionado();
        if (id == null) {
            aviso("Selecione um jogo na tabela.");
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this,
                "Confirmar a venda do jogo #" + id + "?\nEle será removido do estoque.",
                "Confirmar venda", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.venderJogo(id);
            atualizarTabela();
        } catch (CatalogoException ex) {
            erro(ex.getMessage());
        }
    }


    private void atualizarTabela() {
        try {
            List<Jogo> jogos = controller.listarJogos();
            modeloTabela.setRowCount(0);
            for (Jogo j : jogos) {
                modeloTabela.addRow(new Object[]{
                        j.getId(), j.getTitulo(), j.getGenero(), j.getPlataforma(),
                        String.format(BR, "%.2f", j.getPreco()), j.getQuantidadeEstoque()});
            }
            campoNovoPreco.setText("");
        } catch (CatalogoException ex) {
            erro(ex.getMessage());
        }
    }

    private void preencherNovoPrecoComSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha >= 0) {
            campoNovoPreco.setText(String.valueOf(modeloTabela.getValueAt(linha, 4)));
        }
    }

    private Integer idSelecionado() {
        int linha = tabela.getSelectedRow();
        return linha < 0 ? null : (Integer) modeloTabela.getValueAt(linha, 0);
    }

    /** Aceita "199.90", "199,90" e "1.299,90". */
    private double lerPreco(String texto) {
        String t = texto.trim();
        if (t.contains(",")) {
            t = t.replace(".", "").replace(",", ".");
        }
        return Double.parseDouble(t);
    }

    private void limparCamposCadastro() {
        campoTitulo.setText("");
        campoGenero.setText("");
        campoPlataforma.setText("");
        campoPreco.setText("");
        campoQuantidade.setText("1");
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    private void erro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}