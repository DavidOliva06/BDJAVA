package eatngo.vista;

import eatngo.dao.*;
import eatngo.modelo.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class VentanaArticuloIngrediente extends JFrame {

    private final V1tArticuloIngredienteDAO dao = new V1tArticuloIngredienteDAO();
    private JComboBox<V1mArticulo> cmbArt;
    private JComboBox<V1mIngrediente> cmbIng;
    private JTextField txtPre, txtCan, txtEstReg;
    private JTable tabla; private DefaultTableModel modelo;
    private int selArt=-1, selIng=-1;

    public VentanaArticuloIngrediente() {
        setTitle("ARTÍCULO-INGREDIENTE"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(680,520); setLocationRelativeTo(null); setResizable(false);
        initUI(); cargarCombos(); cargarTabla(); setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5,5));
        JPanel pForm=new JPanel(new GridBagLayout()); pForm.setBorder(new TitledBorder("Registro Artículo-Ingrediente"));
        GridBagConstraints g=new GridBagConstraints(); g.insets=new Insets(4,10,4,10); g.anchor=GridBagConstraints.WEST;
        int y=0;
        g.gridx=0;g.gridy=y; pForm.add(new JLabel("Artículo:"),g); cmbArt=new JComboBox<>(); cmbArt.setPreferredSize(new Dimension(300,25)); g.gridx=1; pForm.add(cmbArt,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Ingrediente:"),g); cmbIng=new JComboBox<>(); cmbIng.setPreferredSize(new Dimension(300,25)); g.gridx=1; pForm.add(cmbIng,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Precio Ing.:"),g); txtPre=new JTextField(12); g.gridx=1; pForm.add(txtPre,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Cantidad:"),g); txtCan=new JTextField(12); g.gridx=1; pForm.add(txtCan,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Estado Registro"),g); txtEstReg=new JTextField(4); txtEstReg.setEditable(false); txtEstReg.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtEstReg,g);
        add(pForm,BorderLayout.NORTH);

        modelo=new DefaultTableModel(new String[]{"ArtCod","IngCod","PrecioIng","Cantidad","EstReg"},0){public boolean isCellEditable(int r,int c){return false;}};
        tabla=new JTable(modelo); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0)cargarEnForm(tabla.getSelectedRow());});
        JPanel pTabla=new JPanel(new BorderLayout()); pTabla.setBorder(new TitledBorder("Tabla_ArticuloIngrediente")); pTabla.add(new JScrollPane(tabla)); add(pTabla,BorderLayout.CENTER);

        JPanel pBtn=new JPanel(new GridLayout(2,4,5,5)); pBtn.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        JButton bAd=new JButton("Adicionar"),bMod=new JButton("Modificar"),bEl=new JButton("Eliminar"),bCan=new JButton("Cancelar"),bIn=new JButton("Inactivar"),bRe=new JButton("Reactivar"),bAct=new JButton("Actualizar"),bSal=new JButton("Salir");
        for(JButton b:new JButton[]{bAd,bMod,bEl,bCan,bIn,bRe,bAct,bSal}) pBtn.add(b); add(pBtn,BorderLayout.SOUTH);
        bAd.addActionListener(e->adicionar()); bMod.addActionListener(e->modificar()); bEl.addActionListener(e->eliminar()); bCan.addActionListener(e->limpiar()); bIn.addActionListener(e->inactivar()); bRe.addActionListener(e->reactivar()); bAct.addActionListener(e->cargarTabla()); bSal.addActionListener(e->dispose());
    }

    private void cargarCombos(){cmbArt.removeAllItems();for(V1mArticulo a:new V1mArticuloDAO().listar())cmbArt.addItem(a);cmbIng.removeAllItems();for(V1mIngrediente i:new V1mIngredienteDAO().listar())cmbIng.addItem(i);}
    private void cargarTabla(){modelo.setRowCount(0);for(V1tArticuloIngrediente o:dao.listar())modelo.addRow(new Object[]{o.getArtCod(),o.getIngCod(),o.getArtIngPre(),o.getArtIngCan(),o.getEstReg()});}
    private void cargarEnForm(int f){
        int art=(int)modelo.getValueAt(f,0),ing=(int)modelo.getValueAt(f,1);
        for(int i=0;i<cmbArt.getItemCount();i++){if(cmbArt.getItemAt(i).getArtCod()==art){cmbArt.setSelectedIndex(i);break;}}
        for(int i=0;i<cmbIng.getItemCount();i++){if(cmbIng.getItemAt(i).getIngCod()==ing){cmbIng.setSelectedIndex(i);break;}}
        txtPre.setText(sv(modelo.getValueAt(f,2))); txtCan.setText(sv(modelo.getValueAt(f,3))); txtEstReg.setText(sv(modelo.getValueAt(f,4)));
        selArt=art; selIng=ing;
    }
    private void limpiar(){if(cmbArt.getItemCount()>0)cmbArt.setSelectedIndex(0);if(cmbIng.getItemCount()>0)cmbIng.setSelectedIndex(0);txtPre.setText("");txtCan.setText("");txtEstReg.setText("");selArt=-1;selIng=-1;tabla.clearSelection();}
    private String sv(Object o){return o==null?"":String.valueOf(o);}
    private void adicionar(){
        if(cmbArt.getSelectedItem()==null||cmbIng.getSelectedItem()==null){aviso("Artículo e Ingrediente son obligatorios.");return;}
        try{V1tArticuloIngrediente o=new V1tArticuloIngrediente();o.setArtCod(((V1mArticulo)cmbArt.getSelectedItem()).getArtCod());o.setIngCod(((V1mIngrediente)cmbIng.getSelectedItem()).getIngCod());o.setArtIngPre(new BigDecimal(txtPre.getText().trim().isEmpty()?"0":txtPre.getText().trim()));o.setArtIngCan(new BigDecimal(txtCan.getText().trim().isEmpty()?"1":txtCan.getText().trim()));if(dao.insertar(o)){ok("Registro agregado.");cargarTabla();limpiar();}else err("Error al agregar (¿ya existe esa combinación?).");}catch(Exception ex){aviso("Precio o cantidad inválidos.");}
    }
    private void modificar(){
        if(selArt<0||selIng<0){aviso("Seleccione un registro.");return;}
        try{V1tArticuloIngrediente o=new V1tArticuloIngrediente();o.setArtCod(selArt);o.setIngCod(selIng);o.setArtIngPre(new BigDecimal(txtPre.getText().trim()));o.setArtIngCan(new BigDecimal(txtCan.getText().trim()));o.setEstReg(txtEstReg.getText());if(dao.actualizar(o)){ok("Registro modificado.");cargarTabla();limpiar();}else err("Error al modificar.");}catch(Exception ex){aviso("Precio o cantidad inválidos.");}
    }
    private void eliminar(){if(selArt<0||selIng<0){aviso("Seleccione un registro.");return;}if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)if(dao.eliminar(selArt,selIng)){ok("Eliminado.");cargarTabla();limpiar();}else err("No se puede eliminar.");}
    private void inactivar(){if(selArt<0||selIng<0){aviso("Seleccione un registro.");return;}if(dao.inactivar(selArt,selIng)){ok("Inactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void reactivar(){if(selArt<0||selIng<0){aviso("Seleccione un registro.");return;}if(dao.reactivar(selArt,selIng)){ok("Reactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void ok(String m){JOptionPane.showMessageDialog(this,m);} private void aviso(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.WARNING_MESSAGE);} private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
