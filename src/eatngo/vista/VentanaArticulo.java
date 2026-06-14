package eatngo.vista;

import eatngo.dao.*;
import eatngo.modelo.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class VentanaArticulo extends JFrame {

    private final V1mArticuloDAO dao = new V1mArticuloDAO();
    private JTextField txtCod, txtNom, txtPre, txtEstReg;
    private JComboBox<GzzTipoArticulo> cmbTipArt;
    private JComboBox<Object> cmbTam;
    private JTable tabla; private DefaultTableModel modelo; private int codSel=-1;

    public VentanaArticulo() {
        setTitle("ARTÍCULO"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(680,540); setLocationRelativeTo(null); setResizable(false);
        initUI(); cargarCombos(); cargarTabla(); setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5,5));
        JPanel pForm=new JPanel(new GridBagLayout()); pForm.setBorder(new TitledBorder("Registro de Artículo"));
        GridBagConstraints g=new GridBagConstraints(); g.insets=new Insets(3,8,3,8); g.anchor=GridBagConstraints.WEST;
        int y=0;
        g.gridx=0;g.gridy=y; pForm.add(new JLabel("Codigo:"),g); txtCod=new JTextField(8); txtCod.setEditable(false); txtCod.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtCod,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Tipo Artículo:"),g); cmbTipArt=new JComboBox<>(); cmbTipArt.setPreferredSize(new Dimension(280,25)); g.gridx=1; pForm.add(cmbTipArt,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Tamaño:"),g); cmbTam=new JComboBox<>(); cmbTam.setPreferredSize(new Dimension(280,25)); g.gridx=1; pForm.add(cmbTam,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Nombre:"),g); txtNom=new JTextField(30); g.gridx=1; pForm.add(txtNom,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Precio Base:"),g); txtPre=new JTextField(12); g.gridx=1; pForm.add(txtPre,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Estado Registro"),g); txtEstReg=new JTextField(4); txtEstReg.setEditable(false); txtEstReg.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtEstReg,g);
        add(pForm,BorderLayout.NORTH);

        modelo=new DefaultTableModel(new String[]{"Cod","TipArt","Tam","Nombre","PrecioBase","EstReg"},0){public boolean isCellEditable(int r,int c){return false;}};
        tabla=new JTable(modelo); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0)cargarEnForm(tabla.getSelectedRow());});
        JPanel pTabla=new JPanel(new BorderLayout()); pTabla.setBorder(new TitledBorder("Tabla_Articulo")); pTabla.add(new JScrollPane(tabla)); add(pTabla,BorderLayout.CENTER);

        JPanel pBtn=new JPanel(new GridLayout(2,4,5,5)); pBtn.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        JButton bAd=new JButton("Adicionar"),bMod=new JButton("Modificar"),bEl=new JButton("Eliminar"),bCan=new JButton("Cancelar"),bIn=new JButton("Inactivar"),bRe=new JButton("Reactivar"),bAct=new JButton("Actualizar"),bSal=new JButton("Salir");
        for(JButton b:new JButton[]{bAd,bMod,bEl,bCan,bIn,bRe,bAct,bSal}) pBtn.add(b); add(pBtn,BorderLayout.SOUTH);
        bAd.addActionListener(e->adicionar()); bMod.addActionListener(e->modificar()); bEl.addActionListener(e->eliminar()); bCan.addActionListener(e->limpiar()); bIn.addActionListener(e->inactivar()); bRe.addActionListener(e->reactivar()); bAct.addActionListener(e->cargarTabla()); bSal.addActionListener(e->dispose());
    }

    private void cargarCombos(){
        cmbTipArt.removeAllItems(); for(GzzTipoArticulo t:new GzzTipoArticuloDAO().listar()) cmbTipArt.addItem(t);
        cmbTam.removeAllItems(); cmbTam.addItem("(Ninguno)"); for(GzzTamano t:new GzzTamanoDAO().listar()) cmbTam.addItem(t);
    }
    private void cargarTabla(){modelo.setRowCount(0);for(V1mArticulo o:dao.listar())modelo.addRow(new Object[]{o.getArtCod(),o.getTipArtCod(),o.getTamCod(),o.getArtNom(),o.getArtPreBas(),o.getEstReg()});}
    private void cargarEnForm(int f){
        txtCod.setText(String.valueOf(modelo.getValueAt(f,0)));
        int tipArt=(int)modelo.getValueAt(f,1);
        for(int i=0;i<cmbTipArt.getItemCount();i++){if(((GzzTipoArticulo)cmbTipArt.getItemAt(i)).getTipArtCod()==tipArt){cmbTipArt.setSelectedIndex(i);break;}}
        Object tamVal=modelo.getValueAt(f,2);
        if(tamVal==null){cmbTam.setSelectedIndex(0);}else{int tamCod=(int)tamVal;for(int i=1;i<cmbTam.getItemCount();i++){if(((GzzTamano)cmbTam.getItemAt(i)).getTamCod()==tamCod){cmbTam.setSelectedIndex(i);break;}}}
        txtNom.setText(String.valueOf(modelo.getValueAt(f,3))); txtPre.setText(String.valueOf(modelo.getValueAt(f,4))); txtEstReg.setText(String.valueOf(modelo.getValueAt(f,5))); codSel=(int)modelo.getValueAt(f,0);
    }
    private void limpiar(){txtCod.setText("");if(cmbTipArt.getItemCount()>0)cmbTipArt.setSelectedIndex(0);cmbTam.setSelectedIndex(0);txtNom.setText("");txtPre.setText("");txtEstReg.setText("");codSel=-1;tabla.clearSelection();}
    private V1mArticulo construir(){
        V1mArticulo o=new V1mArticulo();
        if(cmbTipArt.getSelectedItem()==null)return null; o.setTipArtCod(((GzzTipoArticulo)cmbTipArt.getSelectedItem()).getTipArtCod());
        Object tamSel=cmbTam.getSelectedItem(); o.setTamCod(tamSel instanceof GzzTamano?((GzzTamano)tamSel).getTamCod():null);
        o.setArtNom(txtNom.getText().trim());
        try{o.setArtPreBas(new BigDecimal(txtPre.getText().trim()));}catch(Exception ex){aviso("Precio inválido.");return null;}
        return o;
    }
    private void adicionar(){if(txtNom.getText().trim().isEmpty()){aviso("Nombre y precio son obligatorios.");return;}V1mArticulo o=construir();if(o==null)return;if(dao.insertar(o)){ok("Registro agregado.");cargarTabla();limpiar();}else err("Error al agregar.");}
    private void modificar(){if(codSel<0){aviso("Seleccione un registro.");return;}V1mArticulo o=construir();if(o==null)return;o.setArtCod(codSel);o.setEstReg(txtEstReg.getText());if(dao.actualizar(o)){ok("Registro modificado.");cargarTabla();limpiar();}else err("Error al modificar.");}
    private void eliminar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)if(dao.eliminar(codSel)){ok("Eliminado.");cargarTabla();limpiar();}else err("No se puede eliminar.");}
    private void inactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.inactivar(codSel)){ok("Inactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void reactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.reactivar(codSel)){ok("Reactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void ok(String m){JOptionPane.showMessageDialog(this,m);} private void aviso(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.WARNING_MESSAGE);} private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
