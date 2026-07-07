package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;
import model.Operador;

public class TelaLogin extends JFrame {

    private static final Color COR_FUNDO = new Color(18, 24, 32);
    private static final Color COR_PAINEL = new Color(28, 36, 48);
    private static final Color COR_CAMPO = new Color(38, 47, 61);
    private static final Color COR_TEXTO = new Color(235, 238, 245);
    private static final Color COR_BORDA = new Color(74, 91, 114);
    private static final Color COR_ENTRAR = new Color(46, 160, 90);
    private static final Color COR_SAIR = new Color(190, 68, 68);

    private JTextField txtUsuario;
    private JPasswordField txtSenha;
    private JButton btnEntrar;
    private JButton btnSair;
    private ArrayList<Operador> operadores;

    public TelaLogin() {
        setTitle("Login do Operador");
        setSize(360, 210);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(COR_FUNDO);

        operadores = new ArrayList<>();
        operadores.add(new Operador(
            "OperadorSenai", 
            "1234", 
            "Operador de Caixa"
        ));

        add(criarPainelCampos(), BorderLayout.CENTER);
        add(criarPainelBotoes(), BorderLayout.SOUTH);
        aplicarTema(getContentPane());
    }

    private JPanel criarPainelCampos() {
        JPanel painelCampos = new JPanel(new GridLayout(2, 2, 10, 10));
        painelCampos.setBorder(criarBorda("Acesso ao Sistema"));

        painelCampos.add(new JLabel("Usuario:"));
        txtUsuario = new JTextField();
        painelCampos.add(txtUsuario);

        painelCampos.add(new JLabel("Senha:"));
        txtSenha = new JPasswordField();
        painelCampos.add(txtSenha);

        txtSenha.addActionListener(e -> entrar());

        return painelCampos;
    }

    private JPanel criarPainelBotoes() {
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        btnEntrar = new JButton("Entrar");
        btnSair = new JButton("Sair");
        estilizarBotao(btnEntrar, COR_ENTRAR);
        estilizarBotao(btnSair, COR_SAIR);

        painelBotoes.add(btnEntrar);
        painelBotoes.add(btnSair);

        btnEntrar.addActionListener(e -> entrar());
        btnSair.addActionListener(e -> System.exit(0));

        return painelBotoes;
    }

    private void entrar() {
        String usuario = txtUsuario.getText().trim();
        String senha = new String(txtSenha.getPassword());

        Operador operador = autenticar(usuario, senha);

        if (operador == null) {
            JOptionPane.showMessageDialog(this, "Usuario ou senha invalidos.");
            txtSenha.setText("");
            txtUsuario.requestFocus();
            return;
        }

        TelaPDV telaPDV = new TelaPDV(operador);
        telaPDV.setVisible(true);
        dispose();
    }

    private Operador autenticar(String usuario, String senha) {
        for (Operador operador : operadores) {
            if (operador.autenticar(usuario, senha)) {
                return operador;
            }
        }

        return null;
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
}
