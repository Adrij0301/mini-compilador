package compilador;

import com.formdev.flatlaf.FlatIntelliJLaf;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import compilerTools.Functions;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import javax.swing.Timer;

public class Compilador extends javax.swing.JFrame {

    private String titulo;
    private Timer t;

    public Compilador() {
        initComponents();
        init();
    }

    private void init() {
        titulo = "COMPILADOR - JAOC";
        setLocationRelativeTo(null);
        setTitle(titulo);
        setResizable(false);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });
        Functions.setLineNumberOnJTextComponent(TextoCodigo);
        t = new Timer(300, (ActionEvent e) -> {
            t.stop();
            int posicion = TextoCodigo.getCaretPosition();
            TextoCodigo.setText(TextoCodigo.getText().replaceAll("[\r]+", ""));
            TextoCodigo.setCaretPosition(posicion);
        });
        Functions.insertAsteriskInName(this, TextoCodigo, () -> {
            t.restart();
        });

        Functions.setAutocompleterJTextComponent(
                new String[]{
                    "class",
                    "public",
                    "void",
                    "ICO",
                    "int",
                    "string",
                    "if",
                    "else",
                    "Pantalla"
                },
                TextoCodigo,
                () -> t.restart()
        );
        jComboBox1.setModel(
                new javax.swing.DefaultComboBoxModel<>(
                        CodigosEjemplos.obtenerTitulos()
                )
        );

        jComboBox1.setSelectedIndex(-1);

        ColoresSintaxis.configurarTabla(TablaTokens);

    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        rootPanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        TextoCodigo = new javax.swing.JTextPane();
        jScrollPane3 = new javax.swing.JScrollPane();
        TablaTokens = new javax.swing.JTable();
        AnalizarBoton = new javax.swing.JButton();
        LimpiarTodo = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        BTNanalizarsintactico = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        TextoSintactico = new javax.swing.JTextArea();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        getContentPane().setLayout(new javax.swing.BoxLayout(getContentPane(), javax.swing.BoxLayout.LINE_AXIS));

        rootPanel.setBackground(new java.awt.Color(38, 38, 38));

        jScrollPane1.setViewportView(TextoCodigo);

        TablaTokens.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Id_Token", "Token", "Lexema", "Linea"
            }
        ));
        TablaTokens.getTableHeader().setReorderingAllowed(false);
        jScrollPane3.setViewportView(TablaTokens);

        AnalizarBoton.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        AnalizarBoton.setText("ANALIZADOR LEXICO");
        AnalizarBoton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AnalizarBotonActionPerformed(evt);
            }
        });

        LimpiarTodo.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        LimpiarTodo.setText("LIMPIAR");
        LimpiarTodo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                LimpiarTodoActionPerformed(evt);
            }
        });

        jButton3.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jButton3.setText("SALIR");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jLabel1.setBackground(new java.awt.Color(255, 255, 255));
        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 0, 10)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel1.setText("Selecciona un código de ejemplo:");

        BTNanalizarsintactico.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        BTNanalizarsintactico.setText("ANALIZADOR SINTACTICO");
        BTNanalizarsintactico.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BTNanalizarsintacticoActionPerformed(evt);
            }
        });

        TextoSintactico.setColumns(20);
        TextoSintactico.setRows(5);
        jScrollPane2.setViewportView(TextoSintactico);

        jLabel2.setBackground(new java.awt.Color(255, 255, 255));
        jLabel2.setFont(new java.awt.Font("Segoe UI Black", 0, 36)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("COMPILADOR");

        jLabel3.setBackground(new java.awt.Color(255, 255, 255));
        jLabel3.setFont(new java.awt.Font("Segoe UI Black", 0, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("INGRESAR CODIGO");

        jLabel4.setBackground(new java.awt.Color(255, 255, 255));
        jLabel4.setFont(new java.awt.Font("Segoe UI Black", 0, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("ANALISIS SINTACTICO");

        jLabel5.setBackground(new java.awt.Color(255, 255, 255));
        jLabel5.setFont(new java.awt.Font("Segoe UI Black", 0, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("TABLA TOKENS");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox1.setToolTipText("Seleccione un código de ejemplo");
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout rootPanelLayout = new javax.swing.GroupLayout(rootPanel);
        rootPanel.setLayout(rootPanelLayout);
        rootPanelLayout.setHorizontalGroup(
            rootPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(rootPanelLayout.createSequentialGroup()
                .addGroup(rootPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(rootPanelLayout.createSequentialGroup()
                        .addGroup(rootPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(rootPanelLayout.createSequentialGroup()
                                .addGap(43, 43, 43)
                                .addGroup(rootPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(rootPanelLayout.createSequentialGroup()
                                        .addGroup(rootPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(jScrollPane1)
                                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 419, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addGroup(rootPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 430, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 424, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addGroup(rootPanelLayout.createSequentialGroup()
                                        .addGap(4, 4, 4)
                                        .addGroup(rootPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 291, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 867, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 867, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(rootPanelLayout.createSequentialGroup()
                                .addGap(392, 392, 392)
                                .addGroup(rootPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(LimpiarTodo, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                        .addGap(0, 42, Short.MAX_VALUE))
                    .addGroup(rootPanelLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(rootPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, rootPanelLayout.createSequentialGroup()
                                .addComponent(BTNanalizarsintactico)
                                .addGap(18, 18, 18)
                                .addComponent(AnalizarBoton, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(267, 267, 267)))))
                .addContainerGap())
        );
        rootPanelLayout.setVerticalGroup(
            rootPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(rootPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addGroup(rootPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(rootPanelLayout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 265, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(rootPanelLayout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 265, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 219, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(rootPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(AnalizarBoton)
                    .addComponent(BTNanalizarsintactico))
                .addGap(12, 12, 12)
                .addComponent(LimpiarTodo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton3)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        getContentPane().add(rootPanel);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void AnalizarBotonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AnalizarBotonActionPerformed

        analizarCodigo();
    }//GEN-LAST:event_AnalizarBotonActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        dispose();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void LimpiarTodoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LimpiarTodoActionPerformed
        jComboBox1.setSelectedIndex(-1);

        TextoSintactico.setText("");
        TextoCodigo.setText("");

        DefaultTableModel modeloTablaTokens
                = (DefaultTableModel) TablaTokens.getModel();

        modeloTablaTokens.setRowCount(0);

        ColoresSintaxis.limpiarResaltado(TextoCodigo);

        TextoCodigo.requestFocusInWindow();
    }//GEN-LAST:event_LimpiarTodoActionPerformed

    private void BTNanalizarsintacticoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BTNanalizarsintacticoActionPerformed
        analizarSintaxis();
    }//GEN-LAST:event_BTNanalizarsintacticoActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        Object seleccion = jComboBox1.getSelectedItem();

        if (seleccion == null) {
            return;
        }

        String titulo = seleccion.toString();
        String codigo = CodigosEjemplos.obtenerCodigo(titulo);

        TextoCodigo.setText(codigo);
        TextoCodigo.setCaretPosition(0);
        TextoSintactico.setText("");

        llenarTablaTokens(codigo);
    }//GEN-LAST:event_jComboBox1ActionPerformed


    private void analizarSintaxis() {
        String codigo = TextoCodigo.getText();

        llenarTablaTokens(codigo);

        AnalizadorSintactico analizador
                = new AnalizadorSintactico(
                        TextoSintactico
                );

        analizador.analizarSintaxis(codigo);

        TextoSintactico.setCaretPosition(0);
    }

    private void analizarCodigo() {
        String codigo = TextoCodigo.getText();

        List<AnalizadorLexico.Token> tokens
                = llenarTablaTokens(codigo);

        TextoSintactico.setText("ANALISIS LEXICO\n\n");

        if (codigo == null || codigo.trim().isEmpty()) {
            TextoSintactico.append("error encontrado\n");
            TextoSintactico.append("posicion --> 0\n");
            TextoSintactico.append("simbolo --> $\n");
            TextoSintactico.append("linea --> 1\n");
            TextoSintactico.append("columna --> 1\n");
            TextoSintactico.append("tipo de error --> lexico\n");
            TextoSintactico.append(
                    "detalle --> No se ingreso codigo para analizar\n"
            );
            TextoSintactico.append("cadena rechazada\n");

            TextoSintactico.setCaretPosition(0);
            return;
        }

        int errores = 0;

        for (int i = 0; i < tokens.size(); i++) {
            AnalizadorLexico.Token token = tokens.get(i);

            if (!token.esError()) {
                continue;
            }

            errores++;

            TextoSintactico.append("error encontrado\n");
            TextoSintactico.append(
                    "posicion --> " + i + "\n"
            );
            TextoSintactico.append(
                    "simbolo --> " + token.getLexema() + "\n"
            );
            TextoSintactico.append(
                    "linea --> " + token.getLinea() + "\n"
            );
            TextoSintactico.append(
                    "columna --> " + token.getColumna() + "\n"
            );
            TextoSintactico.append(
                    "tipo de error --> lexico\n"
            );
            TextoSintactico.append(
                    "detalle --> " + token.getMensajeError() + "\n"
            );
            TextoSintactico.append("cadena rechazada\n\n");
        }

        TextoSintactico.append(
                "tokens encontrados --> " + tokens.size() + "\n"
        );

        TextoSintactico.append(
                "errores lexicos --> " + errores + "\n"
        );

        if (errores == 0) {
            TextoSintactico.append(
                    "analisis lexico aceptado\n"
            );
        }

        TextoSintactico.setCaretPosition(0);
    }

    private List<AnalizadorLexico.Token> llenarTablaTokens(
            String codigo
    ) {
        DefaultTableModel modelo
                = (DefaultTableModel) TablaTokens.getModel();

        modelo.setRowCount(0);

        AnalizadorLexico analizadorLexico
                = new AnalizadorLexico();

        List<AnalizadorLexico.Token> tokens
                = analizadorLexico.analizarTexto(codigo);

        for (AnalizadorLexico.Token token : tokens) {
            modelo.addRow(
                    new Object[]{
                        TokenID.obtenerId(
                                token.getNombreToken()
                        ),
                        token.getNombreToken(),
                        token.getLexema(),
                        token.getLinea()
                    }
            );
        }

        ColoresSintaxis.configurarTabla(TablaTokens);
        ColoresSintaxis.resaltarCodigo(TextoCodigo, tokens);

        TablaTokens.repaint();
        TextoCodigo.repaint();

        return tokens;
    }

    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(new FlatIntelliJLaf());
            } catch (UnsupportedLookAndFeelException ex) {
                System.out.println("LookAndFeel no soportado: " + ex);
            }
            new Compilador().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton AnalizarBoton;
    private javax.swing.JButton BTNanalizarsintactico;
    private javax.swing.JButton LimpiarTodo;
    private javax.swing.JTable TablaTokens;
    private javax.swing.JTextPane TextoCodigo;
    private javax.swing.JTextArea TextoSintactico;
    private javax.swing.JButton jButton3;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JPanel rootPanel;
    // End of variables declaration//GEN-END:variables
}
