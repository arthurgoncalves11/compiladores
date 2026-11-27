package compilador;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Set;

public class CompilerFrame extends JFrame {

    private static final String[] EQUIPE = {
            "Integrante 1 - Arthur Santos Gonçalves",
            "Integrante 2 - João Cristofolini",
            "Integrante 3 - João Scottini"
    };

    private static final String MSG_COMPILACAO =
            "compilação de programas ainda não foi implementada";

    private static final int TOOLBAR_WIDTH = 150;
    private static final int STATUS_HEIGHT = 25;
    private static final Dimension BUTTON_SIZE = new Dimension(TOOLBAR_WIDTH - 10, 72);

    private final JTextArea editorArea = new JTextArea();
    private final JTextArea messagesArea = new JTextArea();
    private final JLabel statusLabel = new JLabel(" ");

    private static final Set<Character> SEPARADORES = Set.of(
            '(', ')', '[', ']', '{', '}', ',', ';', '+', '-', '*', '/', '<', '>', '=', ':', '"', '\''
    );

    private File currentFile = null;

    public CompilerFrame() {
        super("Compilador");
        buildUI();
        registerShortcuts();
        configureFrame();
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        add(buildToolBar(), BorderLayout.WEST);
        add(buildSplitPane(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    private JComponent buildToolBar() {
        JPanel toolbar = new JPanel();
        toolbar.setLayout(new BoxLayout(toolbar, BoxLayout.Y_AXIS));
        toolbar.setPreferredSize(new Dimension(TOOLBAR_WIDTH, 0));
        toolbar.setBackground(new Color(245, 245, 245));
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.GRAY));

        toolbar.add(makeButton("novo", "[ctrl-n]", IconFactory.novoIcon(), e -> doNew()));
        toolbar.add(makeButton("abrir", "[ctrl-o]", IconFactory.abrirIcon(), e -> doOpen()));
        toolbar.add(makeButton("salvar", "[ctrl-s]", IconFactory.salvarIcon(), e -> doSave()));
        toolbar.add(makeButton("copiar", "[ctrl-c]", IconFactory.copiarIcon(), e -> editorArea.copy()));
        toolbar.add(makeButton("colar", "[ctrl-v]", IconFactory.colarIcon(), e -> editorArea.paste()));
        toolbar.add(makeButton("recortar", "[ctrl-x]", IconFactory.recortarIcon(), e -> editorArea.cut()));
        toolbar.add(makeButton("compilar", "[F7]", IconFactory.compilarIcon(), e -> doCompilar()));
        toolbar.add(makeButton("equipe", "[F1]", IconFactory.equipeIcon(), e -> doEquipe()));
        toolbar.add(Box.createVerticalGlue());

        return toolbar;
    }

    private JButton makeButton(String nome, String atalho, ImageIcon icon, java.awt.event.ActionListener listener) {
        String html = "<html><center>" + nome + "<br>" + atalho + "</center></html>";
        JButton button = new JButton(html, icon);
        button.setFont(button.getFont().deriveFont(11f));
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        button.setIconTextGap(4);
        button.setMaximumSize(BUTTON_SIZE);
        button.setPreferredSize(BUTTON_SIZE);
        button.setMinimumSize(BUTTON_SIZE);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFocusPainted(false);
        button.addActionListener(listener);
        return button;
    }

    private JSplitPane buildSplitPane() {
        editorArea.setLineWrap(false);
        editorArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        editorArea.setBorder(new NumberedBorder());
        editorArea.setColumns(400);
        editorArea.setRows(200);

        JScrollPane editorScroll = new JScrollPane(editorArea);
        editorScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        editorScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        messagesArea.setEditable(false);
        messagesArea.setLineWrap(false);
        messagesArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        messagesArea.setBackground(new Color(250, 250, 250));
        messagesArea.setColumns(400);
        messagesArea.setRows(100);

        JScrollPane messagesScroll = new JScrollPane(messagesArea);
        messagesScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        messagesScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, editorScroll, messagesScroll);
        splitPane.setResizeWeight(0.75);
        splitPane.setOneTouchExpandable(false);
        splitPane.setContinuousLayout(true);
        splitPane.setDividerSize(6);

        return splitPane;
    }

    private JComponent buildStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setPreferredSize(new Dimension(0, STATUS_HEIGHT));
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        statusBar.add(statusLabel, BorderLayout.WEST);
        return statusBar;
    }

    private void configureFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1500, 800);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void registerShortcuts() {
        InputMap inputMap = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getRootPane().getActionMap();

        bind(inputMap, actionMap, "ctrl N", "novo", e -> doNew());
        bind(inputMap, actionMap, "ctrl O", "abrir", e -> doOpen());
        bind(inputMap, actionMap, "ctrl S", "salvar", e -> doSave());
        bind(inputMap, actionMap, "ctrl C", "copiar", e -> editorArea.copy());
        bind(inputMap, actionMap, "ctrl V", "colar", e -> editorArea.paste());
        bind(inputMap, actionMap, "ctrl X", "recortar", e -> editorArea.cut());
        bind(inputMap, actionMap, "F7", "compilar", e -> doCompilar());
        bind(inputMap, actionMap, "F1", "equipe", e -> doEquipe());
    }

    private void bind(InputMap inputMap, ActionMap actionMap, String keyStroke, String name,
                       java.awt.event.ActionListener listener) {
        inputMap.put(KeyStroke.getKeyStroke(keyStroke), name);
        actionMap.put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                listener.actionPerformed(e);
            }
        });
    }

    private void doNew() {
        editorArea.setText("");
        messagesArea.setText("");
        currentFile = null;
        statusLabel.setText(" ");
    }

    private void doOpen() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Abrir arquivo");
        chooser.setFileFilter(new FileNameExtensionFilter("Arquivos de texto (*.txt)", "txt"));

        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selected = chooser.getSelectedFile();
        try {
            String content;
            try {
                content = Files.readString(selected.toPath(), StandardCharsets.UTF_8);
            } catch (java.nio.charset.MalformedInputException ex) {
                // arquivo salvo em ANSI (ex.: Bloco de Notas antigo)
                content = Files.readString(selected.toPath(), java.nio.charset.Charset.forName("windows-1252"));
            }
            if (content.startsWith("﻿")) {
                content = content.substring(1);
            }
            editorArea.setText(normalizarQuebrasDeLinha(content));
            editorArea.setCaretPosition(0);
            messagesArea.setText("");
            currentFile = selected;
            atualizarBarraStatus();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível abrir o arquivo:\n" + ex.getMessage(),
                    "Erro ao abrir", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doSave() {
        if (currentFile == null) {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Salvar arquivo");
            chooser.setFileFilter(new FileNameExtensionFilter("Arquivos de texto (*.txt)", "txt"));

            int result = chooser.showSaveDialog(this);
            if (result != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File selected = chooser.getSelectedFile();
            if (!selected.getName().toLowerCase().endsWith(".txt")) {
                selected = new File(selected.getParentFile(), selected.getName() + ".txt");
            }

            if (salvarConteudoEm(selected)) {
                currentFile = selected;
                messagesArea.setText("");
                atualizarBarraStatus();
            }
        } else {
            if (salvarConteudoEm(currentFile)) {
                messagesArea.setText("");
            }
        }
    }

    private boolean salvarConteudoEm(File destino) {
        try {
            Files.writeString(destino.toPath(), editorArea.getText(), StandardCharsets.UTF_8);
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível salvar o arquivo:\n" + ex.getMessage(),
                    "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /** O analisador lexico nao aceita '\r': converte quebras de linha do Windows (\r\n) para \n. */
    private static String normalizarQuebrasDeLinha(String texto) {
        return texto.replace("\r\n", "\n").replace('\r', '\n');
    }

    private void doCompilar() {
        if (editorArea.getText().indexOf('\r') >= 0) {
            editorArea.setText(normalizarQuebrasDeLinha(editorArea.getText()));
        }
        Lexico lexico = new Lexico();
        Sintatico sintatico = new Sintatico();
        Semantico semantico = new Semantico();
        lexico.setInput(editorArea.getText());
        try {
            sintatico.parse(lexico, semantico);

            if (currentFile == null) {
                doSave();
                if (currentFile == null) {
                    messagesArea.setText("programa compilado com sucesso, mas o código objeto não foi gerado:\n"
                            + "salve o programa fonte para gerar o arquivo .il");
                    return;
                }
            }

            File arquivoIL = gerarArquivoCodigoObjeto(semantico.getCodigoObjeto());
            if (arquivoIL != null) {
                messagesArea.setText("programa compilado com sucesso");
            }
        } catch (LexicalError e) {
            messagesArea.setText("linha " + calcularLinha(e.getPosition()) + ": erro léxico");
        } catch (SyntaticError e) {
            String tokenEncontrado = obterTokenEncontrado(e.getPosition());
            messagesArea.setText("linha " + calcularLinha(e.getPosition()) + ": encontrado "
                    + tokenEncontrado + ", erro sintático");
        } catch (SemanticError e) {
            messagesArea.setText("linha " + calcularLinha(e.getPosition()) + ": " + e.getMessage());
        }
    }

    /**
     * Grava o código objeto na mesma pasta do programa fonte, com o mesmo nome
     * do arquivo fonte e extensão .il (ex.: C:\pasta\teste.txt -> C:\pasta\teste.il).
     */
    private File gerarArquivoCodigoObjeto(String codigoObjeto) {
        String nomeFonte = currentFile.getName();
        int ponto = nomeFonte.lastIndexOf('.');
        String nomeBase = ponto > 0 ? nomeFonte.substring(0, ponto) : nomeFonte;

        File arquivoIL = new File(currentFile.getAbsoluteFile().getParentFile(), nomeBase + ".il");
        try {
            Files.writeString(arquivoIL.toPath(), "﻿" + codigoObjeto, StandardCharsets.UTF_8);
            return arquivoIL;
        } catch (IOException ex) {
            messagesArea.setText("programa compilado com sucesso, mas não foi possível gerar o código objeto:\n"
                    + ex.getMessage());
            return null;
        }
    }

    /** Lexema do token na posicao do erro sintatico (reanalisa a partir dela); EOF no fim do programa. */
    private String obterTokenEncontrado(int posicao) {
        try {
            Lexico lexico = new Lexico(editorArea.getText());
            lexico.setPosition(posicao);
            Token token = lexico.nextToken();
            return token == null ? "EOF" : token.getLexeme();
        } catch (LexicalError e) {
            return obterTokenEncontradoPorTexto(posicao);
        }
    }

    private String obterTokenEncontradoPorTexto(int posicao) {
        String texto = editorArea.getText();
        if (texto == null || texto.isEmpty()) {
            return "EOF";
        }

        int indice = Math.min(Math.max(posicao, 0), texto.length() - 1);

        while (indice >= 0 && Character.isWhitespace(texto.charAt(indice))) {
            indice--;
        }

        if (indice < 0) {
            return "EOF";
        }

        char atual = texto.charAt(indice);
        if (SEPARADORES.contains(atual)) {
            return String.valueOf(atual);
        }

        int inicio = indice;
        while (inicio > 0 && !Character.isWhitespace(texto.charAt(inicio - 1)) && !SEPARADORES.contains(texto.charAt(inicio - 1))) {
            inicio--;
        }

        int fim = indice;
        while (fim + 1 < texto.length() && !Character.isWhitespace(texto.charAt(fim + 1)) && !SEPARADORES.contains(texto.charAt(fim + 1))) {
            fim++;
        }

        return texto.substring(inicio, fim + 1);
    }

    private int calcularLinha(int posicao) {
        String texto = editorArea.getText();
        if (texto == null || texto.isEmpty()) {
            return 1;
        }

        int linha = 1;
        int limite = Math.min(Math.max(posicao, 0), texto.length());
        for (int i = 0; i < limite; i++) {
            if (texto.charAt(i) == '\n') {
                linha++;
            }
        }
        return linha;
    }

    private void doEquipe() {
        StringBuilder sb = new StringBuilder("Equipe de desenvolvimento:\n");
        for (String nome : EQUIPE) {
            sb.append("- ").append(nome).append("\n");
        }
        messagesArea.setText(sb.toString());
    }

    private void atualizarBarraStatus() {
        String pasta = currentFile.getParent() == null ? "" : currentFile.getParent();
        statusLabel.setText(pasta + File.separator + currentFile.getName());
    }
}
