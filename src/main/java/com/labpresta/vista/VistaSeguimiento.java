package com.labpresta.vista;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class VistaSeguimiento extends JFrame {

    private static final Object[] COLUMNAS_PRESTAMOS
            = {"Equipo", "Usuario", "Tipo", "Préstamo", "Fecha límite", "Devolución", "Estado"};
    private static final Object[] COLUMNAS_VENCIDOS
            = {"Equipo", "Usuario", "Teléfono", "Días de atraso"};
    private static final Color ROJO = new Color(215, 80, 90);
    private static final Color NARANJA = new Color(235, 130, 40);
    private static final Color VERDE = new Color(46, 160, 100);

    private final JComboBox<String> cmbFiltro = new JComboBox<>(new String[]{"Todos", "Vencidos", "Atrasados"});
    private final Chip chipVencidos = new Chip("Vencidos", ROJO);
    private final Chip chipAtrasados = new Chip("Devueltos con atraso", NARANJA);
    private final DefaultTableModel modelo = new DefaultTableModel(COLUMNAS_PRESTAMOS, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final CardLayout cartas = new CardLayout();
    private final JPanel centro = new JPanel(cartas);
    private final PanelVacio panelVacio = new PanelVacio();
    private boolean modoVencidos = false;

    public VistaSeguimiento() {
        setTitle("LabPresta - Seguimiento de préstamos");
        setSize(1000, 560);
        setMinimumSize(new Dimension(900, 500));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        Estilo.estilizarCombo(cmbFiltro);
        cmbFiltro.setPreferredSize(new Dimension(160, 36));
        aplicarColumnasPrestamos();

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        izquierda.setOpaque(false);
        izquierda.add(Estilo.etiqueta("Mostrar:"));
        izquierda.add(cmbFiltro);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        derecha.setOpaque(false);
        derecha.add(chipVencidos);
        derecha.add(chipAtrasados);

        JPanel filtro = new JPanel(new BorderLayout());
        filtro.setOpaque(false);
        filtro.add(izquierda, BorderLayout.WEST);
        filtro.add(derecha, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        scroll.getViewport().setBackground(Color.WHITE);
        centro.setOpaque(false);
        centro.add(scroll, "tabla");
        centro.add(panelVacio, "vacio");

        JPanel cuerpo = new JPanel(new BorderLayout(0, 14));
        cuerpo.setBackground(Estilo.FONDO);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(20, 28, 24, 28));
        cuerpo.add(filtro, BorderLayout.NORTH);
        cuerpo.add(centro, BorderLayout.CENTER);

        add(Estilo.encabezado("Seguimiento de préstamos",
                "Vea qué préstamos están vencidos y cuáles se devolvieron con atraso", this), BorderLayout.NORTH);
        add(cuerpo, BorderLayout.CENTER);
    }

    public JComboBox<String> getCmbFiltro() {
        return cmbFiltro;
    }

    public void limpiar() {
        modelo.setRowCount(0);
    }

    public void agregarFila(Object... datos) {
        modelo.addRow(datos);
    }

    public void setResumen(int vencidos, int atrasados) {
        chipVencidos.setValor(vencidos);
        chipAtrasados.setValor(atrasados);
    }

    // Columnas de "Todos" y "Atrasados".
    public void usarColumnasPrestamos() {
        if (modoVencidos) {
            modoVencidos = false;
            aplicarColumnasPrestamos();
        }
    }

    // Columnas de "Vencidos": equipo, usuario, teléfono y días de atraso.
    public void usarColumnasVencidos() {
        if (!modoVencidos) {
            modoVencidos = true;
            modelo.setRowCount(0);
            modelo.setColumnIdentifiers(COLUMNAS_VENCIDOS);
            Estilo.estilizarTabla(tabla);
            tabla.getColumnModel().getColumn(0).setPreferredWidth(110);
            tabla.getColumnModel().getColumn(1).setPreferredWidth(320);
            tabla.getColumnModel().getColumn(2).setPreferredWidth(180);
            tabla.getColumnModel().getColumn(3).setPreferredWidth(160);
            tabla.getColumnModel().getColumn(3).setCellRenderer(new RenderDias());
        }
    }

    public void mostrarTabla() {
        cartas.show(centro, "tabla");
    }

    public void mostrarVacio(String mensaje) {
        panelVacio.setMensaje(mensaje);
        cartas.show(centro, "vacio");
    }

    private void aplicarColumnasPrestamos() {
        modelo.setRowCount(0);
        modelo.setColumnIdentifiers(COLUMNAS_PRESTAMOS);
        Estilo.estilizarTabla(tabla);
        int[] anchos = {80, 160, 110, 105, 105, 105, 190};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        tabla.getColumnModel().getColumn(6).setCellRenderer(new RenderEstado());
    }

    // Estado del préstamo con color (la columna "Estado" de Todos y Atrasados).
    private static class RenderEstado extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel,
                                                       boolean foco, int fila, int col) {
            JLabel c = (JLabel) super.getTableCellRendererComponent(t, valor, sel, foco, fila, col);
            String texto = String.valueOf(valor);
            c.setFont(new Font(Estilo.FUENTE, Font.BOLD, 13));
            c.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            if (texto.contains("VENCIDO") || texto.contains("ATRASO")) {
                c.setForeground(new Color(200, 45, 55));
            } else if (texto.contains("a tiempo")) {
                c.setForeground(new Color(30, 140, 85));
            } else {
                c.setForeground(Estilo.GRIS);
            }
            if (!sel) {
                c.setBackground(fila % 2 == 0 ? Color.WHITE : new Color(246, 248, 252));
            }
            return c;
        }
    }

    // Días de atraso dentro de una píldora: roja si son 5 o más, naranja si son menos.
    private static class RenderDias extends DefaultTableCellRenderer {

        private String texto = "";
        private Color acento = NARANJA;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel,
                                                       boolean foco, int fila, int col) {
            JLabel c = (JLabel) super.getTableCellRendererComponent(t, "", sel, foco, fila, col);
            long dias = valor instanceof Number ? ((Number) valor).longValue() : 0;
            texto = dias + (dias == 1 ? " día" : " días");
            acento = dias >= 5 ? ROJO : NARANJA;
            if (!sel) {
                c.setBackground(fila % 2 == 0 ? Color.WHITE : new Color(246, 248, 252));
            }
            return c;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(new Font(Estilo.FUENTE, Font.BOLD, 13));
            int ancho = g2.getFontMetrics().stringWidth(texto) + 26;
            int alto = 24;
            int x = 10;
            int y = (getHeight() - alto) / 2;
            g2.setColor(new Color(acento.getRed(), acento.getGreen(), acento.getBlue(), 38));
            g2.fillRoundRect(x, y, ancho, alto, alto, alto);
            g2.setColor(acento);
            int base = y + (alto + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
            g2.drawString(texto, x + 13, base);
            g2.dispose();
        }
    }

    // Contador redondeado con un número grande y su título.
    private static class Chip extends JPanel {

        private final Color acento;
        private final JLabel numero = new JLabel("0");

        Chip(String titulo, Color acento) {
            this.acento = acento;
            setOpaque(false);
            setLayout(new FlowLayout(FlowLayout.LEFT, 8, 6));
            numero.setFont(new Font(Estilo.FUENTE, Font.BOLD, 20));
            numero.setForeground(acento);
            JLabel etiqueta = new JLabel(titulo);
            etiqueta.setFont(new Font(Estilo.FUENTE, Font.BOLD, 13));
            etiqueta.setForeground(Estilo.TEXTO);
            add(numero);
            add(etiqueta);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        }

        void setValor(int valor) {
            numero.setText(String.valueOf(valor));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(acento.getRed(), acento.getGreen(), acento.getBlue(), 28));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
            g2.setColor(new Color(acento.getRed(), acento.getGreen(), acento.getBlue(), 110));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
            g2.dispose();
        }
    }

    // Pantalla "todo en orden": círculo verde con visto y el mensaje.
    private static class PanelVacio extends JPanel {

        private final JLabel titulo = new JLabel("", SwingConstants.CENTER);

        PanelVacio() {
            setOpaque(false);
            setLayout(new GridBagLayout());

            JPanel icono = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(VERDE.getRed(), VERDE.getGreen(), VERDE.getBlue(), 35));
                    g2.fillOval(0, 0, 84, 84);
                    g2.setColor(VERDE);
                    g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(26, 44, 38, 56);
                    g2.drawLine(38, 56, 60, 30);
                    g2.dispose();
                }
            };
            icono.setOpaque(false);
            icono.setPreferredSize(new Dimension(84, 84));
            icono.setMaximumSize(new Dimension(84, 84));
            icono.setAlignmentX(Component.CENTER_ALIGNMENT);

            titulo.setFont(new Font(Estilo.FUENTE, Font.BOLD, 22));
            titulo.setForeground(Estilo.TEXTO);
            titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel detalle = new JLabel("Ningún préstamo ha pasado su fecha límite.", SwingConstants.CENTER);
            detalle.setFont(new Font(Estilo.FUENTE, Font.PLAIN, 14));
            detalle.setForeground(Estilo.GRIS);
            detalle.setAlignmentX(Component.CENTER_ALIGNMENT);

            JPanel contenido = new JPanel();
            contenido.setOpaque(false);
            contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
            contenido.add(icono);
            contenido.add(Box.createVerticalStrut(16));
            contenido.add(titulo);
            contenido.add(Box.createVerticalStrut(6));
            contenido.add(detalle);
            add(contenido);
        }

        void setMensaje(String mensaje) {
            titulo.setText(mensaje);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(Estilo.BORDE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.dispose();
        }
    }
}