package eatngo.vista;

import eatngo.dao.GzzTipoArticuloDAO;
import eatngo.modelo.GzzTipoArticulo;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentanaTipoArticulo extends JFrame {

    private final GzzTipoArticuloDAO dao = new GzzTipoArticuloDAO();
    private JTextField txtCod, txtDes, txtEstReg;
    private JTable tabla;
    private DefaultTableModel modelo;
    private int codSel = -1;

    public VentanaTipoArticulo() {
        setTitle("TIPO DE ARTÍCULO");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(560, 480);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
        cargarTabla();
        setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5, 5));

        JPanel pForm = new JPanel(new GridBagLayout());
        pForm.setBorder(new TitledBorder("Registro de Tipo Artículo"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4,10,4,10); g.anchor = GridBagConstraints.WEST;

        g.gridx=0;g.gridy=0; pForm.add(new JLabel("Codigo:"),g);
        txtCod = new JTextField(8); txtCod.setEditable(false); txtCod.setBackground(new Color(220,220,220));
        g.gridx=1; pForm.add(txtCod,g);

        g.gridx=0;g.gridy=1; pForm.add(new JLabel("Descripcion:"),g);
        txtDes = new JTextField(28);
        g.gridx=1; pForm.add(txtDes,g);

        g.gridx=0;g.gridy=2; pForm.add(new JLabel("Estado Registro"),g);
        txtEstReg = new JTextField(4); txtEstReg.setEditable(false); txtEstReg.setBackground(new Color(220,220,220));
        g.gridx=1; pForm.add(txtEstReg,g);
        add(pForm, BorderLayout.NORTH);

        modelo = new DefaultTableModel(new String[]{"Codigo","Descripcion","Estado Registro"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(60);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(260);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(110);
        tabla.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0) cargarEnForm(tabla.getSelectedRow());
        });
        JPanel pTabla = new JPanel(new BorderLayout());
        pTabla.setBorder(new TitledBorder("Tabla_TipoArticulo"));
        pTabla.add(new JScrollPane(tabla));
        add(pTabla, BorderLayout.CENTER);

        JPanel pBtn = new JPanel(new GridLayout(2,4,5,5));
        pBtn.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        JButton bAd=new JButton("Adicionar"),bMod=new JButton("Modificar"),
                bEl=new JButton("Eliminar"),bCan=new JButton("Cancelar"),
                bIn=new JButton("Inactivar"),bRe=new JButton("Reactivar"),
                bAct=new JButton("Actualizar"),bSal=new JButton("Salir");
        for(JButton b:new JButton[]{bAd,bMod,bEl,bCan,bIn,bRe,bAct,bSal}) pBtn.add(b);
        add(pBtn, BorderLayout.SOUTH);

        bAd.addActionListener(e->adicionar()); bMod.addActionListener(e->modificar());
        bEl.addActionListener(e->eliminar()); bCan.addActionListener(e->limpiar());
        bIn.addActionListener(e->inactivar()); bRe.addActionListener(e->reactivar());
        bAct.addActionListener(e->cargarTabla()); bSal.addActionListener(e->dispose());
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        for(GzzTipoArticulo o:dao.listar())
            modelo.addRow(new Object[]{o.getTipArtCod(),o.getTipArtDes(),o.getEstReg()});
    }

    private void cargarEnForm(int fila) {
        txtCod.setText(String.valueOf(modelo.getValueAt(fila,0)));
        txtDes.setText(String.valueOf(modelo.getValueAt(fila,1)));
        txtEstReg.setText(String.valueOf(modelo.getValueAt(fila,2)));
        codSel = (int)modelo.getValueAt(fila,0);
    }

    private void limpiar() { txtCod.setText(""); txtDes.setText(""); txtEstReg.setText(""); codSel=-1; tabla.clearSelection(); }

    private void adicionar() {
        if(txtDes.getText().trim().isEmpty()){aviso("La descripción es obligatoria.");return;}
        GzzTipoArticulo o=new GzzTipoArticulo(); o.setTipArtDes(txtDes.getText().trim());
        if(dao.insertar(o)){ok("Registro agregado.");cargarTabla();limpiar();}else err("Error al agregar.");
    }
    private void modificar() {
        if(codSel<0){aviso("Seleccione un registro.");return;}
        GzzTipoArticulo o=new GzzTipoArticulo(); o.setTipArtCod(codSel); o.setTipArtDes(txtDes.getText().trim()); o.setEstReg(txtEstReg.getText());
        if(dao.actualizar(o)){ok("Registro modificado.");cargarTabla();limpiar();}else err("Error al modificar.");
    }
    private void eliminar() {
        if(codSel<0){aviso("Seleccione un registro.");return;}
        if(JOptionPane.showConfirmDialog(this,"¿Eliminar el registro seleccionado?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
            if(dao.eliminar(codSel)){ok("Registro eliminado.");cargarTabla();limpiar();}else err("No se puede eliminar (dependencias).");
    }
    private void inactivar() {
        if(codSel<0){aviso("Seleccione un registro.");return;}
        if(dao.inactivar(codSel)){ok("Registro inactivado.");cargarTabla();limpiar();}else err("Error al inactivar.");
    }
    private void reactivar() {
        if(codSel<0){aviso("Seleccione un registro.");return;}
        if(dao.reactivar(codSel)){ok("Registro reactivado.");cargarTabla();limpiar();}else err("Error al reactivar.");
    }
    private void ok(String m){JOptionPane.showMessageDialog(this,m);}
    private void aviso(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.WARNING_MESSAGE);}
    private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
