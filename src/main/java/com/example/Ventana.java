package com.example;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;

public class Ventana {

    private JFrame ventana;
    private JTextArea areaCodigo;
    private JTextArea areaResultado;
    private JTextArea areaConsola;
    private JButton btnNuevo, btnCargar, btnGuardar, btnEjecutar;

    private File archivoActual = null;

    public void iniciar() {
        construirVentana();
    }

    private void construirVentana() {
        ventana = new JFrame("Entorno - Lenguajes y Autómatas 2");
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setSize(1000, 650);
        ventana.setLocationRelativeTo(null);
        ventana.setLayout(new BorderLayout(5, 5));

        areaCodigo = new JTextArea();
        areaCodigo.setFont(new Font("Consolas", Font.PLAIN, 14));
        areaCodigo.setTabSize(4);
        JScrollPane scrollCodigo = new JScrollPane(areaCodigo);
        scrollCodigo.setBorder(BorderFactory.createTitledBorder("Código"));

        areaResultado = new JTextArea();
        areaResultado.setEditable(false);
        areaResultado.setFont(new Font("Consolas", Font.PLAIN, 14));
        JScrollPane scrollResultado = new JScrollPane(areaResultado);
        scrollResultado.setBorder(BorderFactory.createTitledBorder("Resultado"));

        areaConsola = new JTextArea();
        areaConsola.setEditable(false);
        areaConsola.setFont(new Font("Consolas", Font.PLAIN, 13));
        areaConsola.setBackground(new Color(30, 30, 30));
        areaConsola.setForeground(Color.GREEN);
        JScrollPane scrollConsola = new JScrollPane(areaConsola);
        scrollConsola.setBorder(BorderFactory.createTitledBorder("Consola"));

        JSplitPane superior = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollCodigo, scrollResultado);
        superior.setResizeWeight(0.5);

        JSplitPane vertical = new JSplitPane(JSplitPane.VERTICAL_SPLIT, superior, scrollConsola);
        vertical.setResizeWeight(0.65);

        btnNuevo    = new JButton("Nuevo");
        btnCargar   = new JButton("Cargar");
        btnGuardar  = new JButton("Guardar");
        btnEjecutar = new JButton("Ejecutar");

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBotones.add(btnNuevo);
        panelBotones.add(btnCargar);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnEjecutar);

        ventana.add(panelBotones, BorderLayout.NORTH);
        ventana.add(vertical, BorderLayout.CENTER);

        btnNuevo.addActionListener(e -> accionNuevo());
        btnCargar.addActionListener(e -> accionCargar());
        btnGuardar.addActionListener(e -> accionGuardar());
        btnEjecutar.addActionListener(e -> accionEjecutar());

        ventana.setVisible(true);
    }

    private void accionNuevo() {
        if (archivoActual != null && !areaCodigo.getText().trim().isEmpty()) {
            int op = JOptionPane.showConfirmDialog(ventana,
                    "Hay un proyecto abierto. ¿Cerrar y crear uno nuevo?",
                    "Nuevo proyecto", JOptionPane.YES_NO_OPTION);
            if (op != JOptionPane.YES_OPTION) return;
        }

        areaCodigo.setText("");
        areaResultado.setText("");
        areaConsola.setText("");
        archivoActual = null;
        log("Nuevo proyecto creado.");
    }


    private void accionCargar() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Archivo Lenguaje LA (*.lauto)", "lauto"));
        int res = chooser.showOpenDialog(ventana);
        if (res == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                StringBuilder sb = new StringBuilder();
                String linea;
                while ((linea = br.readLine()) != null) sb.append(linea).append("\n");
                areaCodigo.setText(sb.toString());
                archivoActual = f;
                log("Archivo cargado: " + f.getAbsolutePath());
            } catch (IOException ex) {
                log("ERROR al cargar: " + ex.getMessage());
            }
        }
    }


    private void accionGuardar() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Archivo Lenguaje LA (*.lauto)", "lauto"));
        chooser.setSelectedFile(new File("programa.lauto"));

        int res = chooser.showSaveDialog(ventana);
        if (res == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            // Forzar extensión .lauto
            if (!f.getName().toLowerCase().endsWith(".lauto")) {
                f = new File(f.getAbsolutePath() + ".lauto");
            }
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(f))) {
                bw.write(areaCodigo.getText());
                archivoActual = f;
                log("Guardado en: " + f.getAbsolutePath());
            } catch (IOException ex) {
                log("ERROR al guardar: " + ex.getMessage());
            }
        }
    }


    private void accionEjecutar() {
        String codigo = areaCodigo.getText();
        if (codigo.trim().isEmpty()) {
            log("No hay código para ejecutar.");
            return;
        }

        areaConsola.setText("");
        areaResultado.setText("");

        try {
            log(">>> Ejecutando...");

            areaResultado.setText("(Aquí irá el resultado real de tu intérprete)");
            log(">>> Ejecución finalizada.");
        } catch (Exception ex) {
            log("ERROR: " + ex.getMessage());
        }
    }

    private void log(String msg) {
        areaConsola.append(msg + "\n");
        areaConsola.setCaretPosition(areaConsola.getDocument().getLength());
    }

}
