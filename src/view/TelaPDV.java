package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import controller.VendaController;
import model.ItemVenda;
import model.Operador;
import model.Produto;

public class TelaPDV extends JFrame {

    private static final Color COR_FUNDO = new Color(18, 24, 32);
    private static final Color COR_PAINEL = new Color(28, 36, 48);
    private static final Color COR_CAMPO = new Color(38, 47, 61);
    private static final Color COR_TEXTO = new Color(235, 238, 245);
    private static final Color COR_BORDA = new Color(74, 91, 114);
    private static final Color COR_AZUL = new Color(49, 130, 206);
    private static final Color COR_VERDE = new Color(46, 160, 90);
    private static final Color COR_ROXO = new Color(112, 87, 190);
    private static final Color COR_VERMELHO = new Color(190, 68, 68);
    private static final Color COR_NEUTRA = new Color(91, 105, 135);

    private JTextField txtCodigo;
    private JTextField txtNome;
    private JTextField txtPreco;
    private JTextField txtEstoque;
    private JTextField txtBusca;

    private JTextField txtCodigoVenda;
    private JTextField txtQuantidadeVenda;
    private JTextField txtTotal;
    private JTextField txtValorPago;
    private JTextField txtTroco;

    private JButton btnCadastrar;
    private JButton btnListar;
    private JButton btnBuscar;
    private JButton btnAdicionarCarrinho;
    private JButton btnFinalizarVenda;
    private JButton btnNovaVenda;
    private JButton btnCancelarVenda;

    private JTable tabelaProdutos;
    private JTable tabelaCarrinho;

    private DefaultTableModel modeloProdutos;
    private DefaultTableModel modeloCarrinho;

    private VendaController vendaController;
    private Operador operador;

    public TelaPDV() {
        this(new Operador("operador", "1234", "Operador de Caixa"));
    }

    public TelaPDV(Operador operador) {
        this.operador = operador;

        setTitle("Painel de Vendas - Operador: " + operador.getNome());
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(COR_FUNDO);

        vendaController = new VendaController();

        add(criarPainelCadastro(), BorderLayout.NORTH);
        add(criarPainelCentral(), BorderLayout.CENTER);
        add(criarPainelFinanceiro(), BorderLayout.SOUTH);
        aplicarTema(getContentPane());
    }

    private JPanel criarPainelCadastro() {
        JPanel painelCadastro = new JPanel(new GridLayout(5, 2, 10, 10));
        painelCadastro.setBorder(criarBorda("Cadastro de Produtos"));

        painelCadastro.add(new JLabel("Codigo do Produto:"));
        txtCodigo = new JTextField();
        painelCadastro.add(txtCodigo);

        painelCadastro.add(new JLabel("Produto:"));
        txtNome = new JTextField();
        painelCadastro.add(txtNome);

        painelCadastro.add(new JLabel("Preco:"));
        txtPreco = new JTextField();
        painelCadastro.add(txtPreco);

        painelCadastro.add(new JLabel("Quantidade em Estoque:"));
        txtEstoque = new JTextField();
        painelCadastro.add(txtEstoque);

        btnCadastrar = new JButton("Cadastrar Produto");
        estilizarBotao(btnCadastrar, COR_VERDE);
        painelCadastro.add(btnCadastrar);

        btnListar = new JButton("Listar Produtos");
        estilizarBotao(btnListar, COR_AZUL);
        painelCadastro.add(btnListar);

        btnCadastrar.addActionListener(e -> cadastrarProduto());
        btnListar.addActionListener(e -> listarProdutos());

        return painelCadastro;
    }

    private JPanel criarPainelCentral() {
        JPanel painelCentral = new JPanel(new GridLayout(1, 2, 10, 10));
        painelCentral.add(criarPainelProdutos());
        painelCentral.add(criarPainelCarrinho());
        return painelCentral;
    }

    private JPanel criarPainelProdutos() {
        JPanel painelProdutos = new JPanel(new BorderLayout(5, 5));
        painelProdutos.setBorder(criarBorda("Produtos"));

        JPanel painelBusca = new JPanel(new BorderLayout(5, 5));

        txtBusca = new JTextField();
        btnBuscar = new JButton("Buscar");
        estilizarBotao(btnBuscar, COR_AZUL);

        painelBusca.add(new JLabel("Nome ou codigo:"), BorderLayout.WEST);
        painelBusca.add(txtBusca, BorderLayout.CENTER);
        painelBusca.add(btnBuscar, BorderLayout.EAST);

        modeloProdutos = criarModeloTabela("Codigo", "Produto", "Preco", "Estoque");
        tabelaProdutos = new JTable(modeloProdutos);
        centralizarTabela(tabelaProdutos);
        estilizarTabela(tabelaProdutos);

        painelProdutos.add(painelBusca, BorderLayout.NORTH);
        painelProdutos.add(criarScrollTabela(tabelaProdutos), BorderLayout.CENTER);

        btnBuscar.addActionListener(e -> buscarProdutos());

        return painelProdutos;
    }

    private JPanel criarPainelCarrinho() {
        JPanel painelCarrinho = new JPanel(new BorderLayout(5, 5));
        painelCarrinho.setBorder(criarBorda("Carrinho de Compras"));

        JPanel painelAdicionar = new JPanel(new GridLayout(2, 3, 5, 5));

        painelAdicionar.add(new JLabel("Codigo:"));
        painelAdicionar.add(new JLabel("Quantidade:"));
        painelAdicionar.add(new JLabel(""));

        txtCodigoVenda = new JTextField();
        txtQuantidadeVenda = new JTextField();
        btnAdicionarCarrinho = new JButton("Adicionar");
        estilizarBotao(btnAdicionarCarrinho, COR_ROXO);

        painelAdicionar.add(txtCodigoVenda);
        painelAdicionar.add(txtQuantidadeVenda);
        painelAdicionar.add(btnAdicionarCarrinho);

        modeloCarrinho = criarModeloTabela("Codigo", "Produto", "Qtd", "Preco", "Subtotal");
        tabelaCarrinho = new JTable(modeloCarrinho);
        centralizarTabela(tabelaCarrinho);
        estilizarTabela(tabelaCarrinho);

        painelCarrinho.add(painelAdicionar, BorderLayout.NORTH);
        painelCarrinho.add(criarScrollTabela(tabelaCarrinho), BorderLayout.CENTER);

        btnAdicionarCarrinho.addActionListener(e -> adicionarAoCarrinho());

        return painelCarrinho;
    }

    private JPanel criarPainelFinanceiro() {
        JPanel painelFinanceiro = new JPanel(new BorderLayout(10, 10));
        painelFinanceiro.setBorder(criarBorda("Financeiro"));

        JPanel campos = new JPanel(new GridLayout(2, 3, 10, 5));

        campos.add(new JLabel("Total:"));
        campos.add(new JLabel("Valor Pago:"));
        campos.add(new JLabel("Troco:"));

        txtTotal = new JTextField("0.00");
        txtValorPago = new JTextField();
        txtTroco = new JTextField("0.00");

        txtTotal.setEditable(false);
        txtTroco.setEditable(false);

        campos.add(txtTotal);
        campos.add(txtValorPago);
        campos.add(txtTroco);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        btnNovaVenda = new JButton("Nova Venda");
        btnFinalizarVenda = new JButton("Finalizar Venda");
        btnCancelarVenda = new JButton("Cancelar Venda");
        estilizarBotao(btnNovaVenda, COR_NEUTRA);
        estilizarBotao(btnFinalizarVenda, COR_VERDE);
        estilizarBotao(btnCancelarVenda, COR_VERMELHO);

        botoes.add(btnNovaVenda);
        botoes.add(btnFinalizarVenda);
        botoes.add(btnCancelarVenda);

        painelFinanceiro.add(campos, BorderLayout.CENTER);
        painelFinanceiro.add(botoes, BorderLayout.SOUTH);

        btnNovaVenda.addActionListener(e -> novaVenda());
        btnFinalizarVenda.addActionListener(e -> finalizarVenda());
        btnCancelarVenda.addActionListener(e -> cancelarVenda());

        return painelFinanceiro;
    }

    private DefaultTableModel criarModeloTabela(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void centralizarTabela(JTable tabela) {
        DefaultTableCellRenderer renderizadorCentral = new DefaultTableCellRenderer();
        renderizadorCentral.setHorizontalAlignment(JLabel.CENTER);

        for (int i = 0; i < tabela.getColumnCount(); i++) {
            tabela.getColumnModel().getColumn(i).setCellRenderer(renderizadorCentral);
        }
    }

    private TitledBorder criarBorda(String titulo) {
        return BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(COR_BORDA),
            titulo,
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12),
            COR_TEXTO
        );
    }

    private JScrollPane criarScrollTabela(JTable tabela) {
        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(COR_BORDA));
        scroll.getViewport().setBackground(COR_CAMPO);
        return scroll;
    }

    private void aplicarTema(Container container) {
        for (Component componente : container.getComponents()) {
            if (componente instanceof JPanel) {
                componente.setBackground(COR_PAINEL);
                ((JPanel) componente).setOpaque(true);
            }

            if (componente instanceof JLabel) {
                componente.setForeground(COR_TEXTO);
                ((JLabel) componente).setOpaque(false);
            }

            if (componente instanceof JTextField) {
                JTextField campo = (JTextField) componente;
                campo.setBackground(COR_CAMPO);
                campo.setForeground(COR_TEXTO);
                campo.setCaretColor(COR_TEXTO);
                campo.setBorder(BorderFactory.createLineBorder(COR_BORDA));
                campo.setOpaque(true);
            }

            if (componente instanceof JScrollPane) {
                JScrollPane scroll = (JScrollPane) componente;
                scroll.setBackground(COR_CAMPO);
                scroll.getViewport().setBackground(COR_CAMPO);
            }

            if (componente instanceof Container) {
                aplicarTema((Container) componente);
            }
        }
    }

    private void estilizarBotao(JButton botao, Color cor) {
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setOpaque(true);
        botao.setContentAreaFilled(true);
        botao.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        botao.setFont(new Font("Arial", Font.BOLD, 12));
    }

    private void estilizarTabela(JTable tabela) {
        tabela.setBackground(COR_CAMPO);
        tabela.setForeground(COR_TEXTO);
        tabela.setGridColor(COR_BORDA);
        tabela.setSelectionBackground(COR_ROXO);
        tabela.setSelectionForeground(Color.WHITE);
        tabela.getTableHeader().setBackground(COR_NEUTRA);
        tabela.getTableHeader().setForeground(Color.WHITE);
        tabela.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tabela.setRowHeight(24);
        tabela.setFillsViewportHeight(true);
    }

    private void cadastrarProduto() {
        try {
            int codigo = Integer.parseInt(txtCodigo.getText().trim());
            String nome = txtNome.getText().trim();
            double preco = lerValor(txtPreco);
            int estoque = Integer.parseInt(txtEstoque.getText().trim());

            vendaController.cadastrarProduto(codigo, nome, preco, estoque);

            listarProdutos();
            limparCamposProduto();

            JOptionPane.showMessageDialog(this, "Produto cadastrado com sucesso!");
        } catch (NumberFormatException erro) {
            JOptionPane.showMessageDialog(this, "Preencha codigo, preco e estoque corretamente.");
        } catch (IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(this, erro.getMessage());
        }
    }

    private void listarProdutos() {
        modeloProdutos.setRowCount(0);

        for (Produto produto : vendaController.getProdutos()) {
            adicionarProdutoNaTabela(produto);
        }
    }

    private void buscarProdutos() {
        String termoBusca = txtBusca.getText().trim().toLowerCase();

        modeloProdutos.setRowCount(0);

        for (Produto produto : vendaController.buscarProdutos(termoBusca)) {
            adicionarProdutoNaTabela(produto);
        }
    }

    private void adicionarAoCarrinho() {
        try {
            int codigo = Integer.parseInt(txtCodigoVenda.getText().trim());
            int quantidade = Integer.parseInt(txtQuantidadeVenda.getText().trim());

            ItemVenda item = vendaController.adicionarAoCarrinho(codigo, quantidade);

            adicionarItemNaTabelaCarrinho(item);
            atualizarTotal();

            txtCodigoVenda.setText("");
            txtQuantidadeVenda.setText("");
            txtCodigoVenda.requestFocus();
        } catch (NumberFormatException erro) {
            JOptionPane.showMessageDialog(this, "Informe codigo e quantidade corretamente.");
        } catch (IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(this, erro.getMessage());
        }
    }

    private void finalizarVenda() {
        if (vendaController.carrinhoVazio()) {
            JOptionPane.showMessageDialog(this, "Adicione produtos ao carrinho antes de finalizar.");
            return;
        }

        try {
            double total = vendaController.calcularTotal();
            double valorPago = lerValor(txtValorPago);
            double troco = vendaController.finalizarVenda(valorPago);
            txtTroco.setText(formatarValor(troco));

            listarProdutos();
            emitirComprovante(total, valorPago, troco);
            novaVenda();
        } catch (NumberFormatException erro) {
            JOptionPane.showMessageDialog(this, "Informe o valor pago corretamente.");
        } catch (IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(this, erro.getMessage());
        }
    }

    private void emitirComprovante(double total, double valorPago, double troco) {
        JTextArea areaComprovante = new JTextArea(gerarTextoComprovante(total, valorPago, troco));
        areaComprovante.setEditable(false);
        areaComprovante.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        areaComprovante.setBackground(COR_CAMPO);
        areaComprovante.setForeground(COR_TEXTO);

        JScrollPane scroll = new JScrollPane(areaComprovante);
        scroll.setPreferredSize(new java.awt.Dimension(430, 360));
        scroll.setBorder(BorderFactory.createLineBorder(COR_BORDA));
        scroll.getViewport().setBackground(COR_CAMPO);

        JOptionPane.showMessageDialog(
            this,
            scroll,
            "Comprovante de Venda",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private String gerarTextoComprovante(double total, double valorPago, double troco) {
        StringBuilder comprovante = new StringBuilder();
        String dataHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

        comprovante.append("========================================\n");
        comprovante.append("          COMPROVANTE DE VENDA          \n");
        comprovante.append("========================================\n");
        comprovante.append("Data: ").append(dataHora).append("\n");
        comprovante.append("Operador: ").append(operador.getNome()).append("\n");
        comprovante.append("----------------------------------------\n");
        comprovante.append(String.format("%-18s %5s %8s %9s%n", "Produto", "Qtd", "Preco", "Subtotal"));
        comprovante.append("----------------------------------------\n");

        for (ItemVenda item : vendaController.getVendaAtual().getItens()) {
            Produto produto = item.getProduto();
            comprovante.append(String.format(
                "%-18s %5d %8s %9s%n",
                limitarTexto(produto.getNome(), 18),
                item.getQuantidade(),
                formatarMoeda(produto.getPreco()),
                formatarMoeda(item.getSubtotal())
            ));
        }

        comprovante.append("----------------------------------------\n");
        comprovante.append(String.format("%-22s %17s%n", "TOTAL:", formatarMoeda(total)));
        comprovante.append(String.format("%-22s %17s%n", "VALOR PAGO:", formatarMoeda(valorPago)));
        comprovante.append(String.format("%-22s %17s%n", "TROCO:", formatarMoeda(troco)));
        comprovante.append("========================================\n");
        comprovante.append("Obrigado pela preferencia!\n");

        return comprovante.toString();
    }

    private String limitarTexto(String texto, int tamanhoMaximo) {
        if (texto.length() <= tamanhoMaximo) {
            return texto;
        }

        return texto.substring(0, tamanhoMaximo - 3) + "...";
    }

    private void novaVenda() {
        vendaController.novaVenda();
        modeloCarrinho.setRowCount(0);
        txtCodigoVenda.setText("");
        txtQuantidadeVenda.setText("");
        txtTotal.setText("0.00");
        txtValorPago.setText("");
        txtTroco.setText("0.00");
    }

    private void cancelarVenda() {
        novaVenda();
        JOptionPane.showMessageDialog(this, "Venda cancelada.");
    }

    private void adicionarProdutoNaTabela(Produto produto) {
        modeloProdutos.addRow(new Object[] {
            produto.getCodigo(),
            produto.getNome(),
            formatarValor(produto.getPreco()),
            produto.getEstoque()
        });
    }

    private void adicionarItemNaTabelaCarrinho(ItemVenda item) {
        Produto produto = item.getProduto();

        modeloCarrinho.addRow(new Object[] {
            produto.getCodigo(),
            produto.getNome(),
            item.getQuantidade(),
            formatarValor(produto.getPreco()),
            formatarValor(item.getSubtotal())
        });
    }

    private void atualizarTotal() {
        txtTotal.setText(formatarValor(vendaController.calcularTotal()));
    }

    private double lerValor(JTextField campo) {
        return Double.parseDouble(campo.getText().trim().replace(",", "."));
    }

    private String formatarValor(double valor) {
        return String.format("%.2f", valor);
    }

    private String formatarMoeda(double valor) {
        return "R$ " + formatarValor(valor);
    }

    private void limparCamposProduto() {
        txtCodigo.setText("");
        txtNome.setText("");
        txtPreco.setText("");
        txtEstoque.setText("");
    }
}
