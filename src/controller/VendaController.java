package controller;

import java.util.ArrayList;
import model.ItemVenda;
import model.Produto;
import model.Venda;
import service.Caixa;

public class VendaController {

    private ArrayList<Produto> produtos;
    private Venda vendaAtual;
    private Caixa caixa;

    public VendaController() {
        produtos = new ArrayList<>();
        vendaAtual = new Venda();
        caixa = new Caixa();
    }

    public Produto cadastrarProduto(int codigo, String nome, double preco, int estoque) {
        if (nome.isEmpty()) {
            throw new IllegalArgumentException("Informe o nome do produto.");
        }

        if (preco <= 0 || estoque < 0) {
            throw new IllegalArgumentException("Preco e estoque devem ser validos.");
        }

        if (buscarProdutoPorCodigo(codigo) != null) {
            throw new IllegalArgumentException("Ja existe um produto com esse codigo.");
        }

        Produto produto = new Produto(codigo, nome, preco, estoque);
        produtos.add(produto);
        return produto;
    }

    public ArrayList<Produto> getProdutos() {
        return produtos;
    }

    public ArrayList<Produto> buscarProdutos(String termoBusca) {
        ArrayList<Produto> resultado = new ArrayList<>();
        String termo = termoBusca.trim().toLowerCase();

        if (termo.isEmpty()) {
            resultado.addAll(produtos);
            return resultado;
        }

        for (Produto produto : produtos) {
            String codigo = String.valueOf(produto.getCodigo());
            String nome = produto.getNome().toLowerCase();

            if (codigo.equals(termo) || nome.contains(termo)) {
                resultado.add(produto);
            }
        }

        return resultado;
    }

    public ItemVenda adicionarAoCarrinho(int codigo, int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        Produto produto = buscarProdutoPorCodigo(codigo);

        if (produto == null) {
            throw new IllegalArgumentException("Produto nao encontrado.");
        }

        int quantidadeNoCarrinho = calcularQuantidadeNoCarrinho(produto);

        if (quantidade + quantidadeNoCarrinho > produto.getEstoque()) {
            throw new IllegalArgumentException("Estoque insuficiente para esse produto.");
        }

        ItemVenda item = new ItemVenda(produto, quantidade);
        vendaAtual.adicionarItem(item);
        return item;
    }

    public double calcularTotal() {
        return vendaAtual.calcularTotal();
    }

    public double finalizarVenda(double valorPago) {
        if (vendaAtual.getItens().isEmpty()) {
            throw new IllegalArgumentException("Adicione produtos ao carrinho antes de finalizar.");
        }

        double total = calcularTotal();

        if (valorPago < total) {
            throw new IllegalArgumentException("Valor pago insuficiente.");
        }

        for (ItemVenda item : vendaAtual.getItens()) {
            item.getProduto().baixarEstoque(item.getQuantidade());
        }

        return caixa.calcularTroco(valorPago, total);
    }

    public void novaVenda() {
        vendaAtual = new Venda();
    }

    public Venda getVendaAtual() {
        return vendaAtual;
    }

    public boolean carrinhoVazio() {
        return vendaAtual.getItens().isEmpty();
    }

    private Produto buscarProdutoPorCodigo(int codigo) {
        for (Produto produto : produtos) {
            if (produto.getCodigo() == codigo) {
                return produto;
            }
        }

        return null;
    }

    private int calcularQuantidadeNoCarrinho(Produto produto) {
        int quantidade = 0;

        for (ItemVenda item : vendaAtual.getItens()) {
            if (item.getProduto().getCodigo() == produto.getCodigo()) {
                quantidade += item.getQuantidade();
            }
        }

        return quantidade;
    }
}
