/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sistemadeventasparcial2;

import modelo.ItemCarrito;
import modelo.Producto;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * FXML Controller class
 *
 * @author zrond
 */
public class VistaSistemaDeVentasParcial2Controller implements Initializable {

    List<Producto> listaProductos = new ArrayList<>();
    List<ItemCarrito> listaCarrito = new ArrayList<>();
    
    private File archivoDat = new File("productos.dat");
    private File archivoTxt = new File("ticket.txt");

    @FXML
    private TableView<Producto> tablaProductos;
    
    @FXML
    private TableColumn<Producto, String> colNombre;
    
    @FXML
    private TableColumn<Producto, Double> colPrecio;
            
    @FXML
    private TableColumn<Producto, Integer> colStock;
    
    @FXML
    private Label lblMensaje;
    
    @FXML
    private TextField txtCantidad;
    
    @FXML
    private ListView<String> listViewCarrito;
    
    @FXML
    private void agregar(ActionEvent event){
        
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        //validar que haya selección:
        if (seleccionado == null) {
            lblMensaje.setText("Selecciona un producto para agregar al carrito");            
            return;
        }
        
        String cantidadTexto = txtCantidad.getText();
        
        // Convertir cantidad en int (con control de error)
        int cantidad;
        try {
            cantidad = Integer.parseInt(cantidadTexto);
        } catch (NumberFormatException e) {
            lblMensaje.setText("Cantidad inválida");
        return;
        }
        
        if(cantidad <= 0){
           lblMensaje.setText("Cantidad inválida");
           return;
        }
        
        if(cantidad > seleccionado.getStock()){   
            lblMensaje.setText("Stock insuficiente");
            return;
        }

        //Se crea un nuevo Item
        ItemCarrito carrito = new ItemCarrito(seleccionado,cantidad);
        listaCarrito.add(carrito);
        listViewCarrito.getItems().add(seleccionado.getNombre() + "----------" + cantidad);
        lblMensaje.setText("Producto agregado correctamente al carrito..!");
    }
    
    @FXML
    private void confirmarCompra(ActionEvent event) {
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar compra");
        alert.setHeaderText(null);
        alert.setContentText("¿Estás seguro de que quieres realizar la compra?");

        Optional<ButtonType> result = alert.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
        
            if (listaCarrito.isEmpty()) {
                lblMensaje.setText("El carrito está vacío");
                return;
            }

            double total = 0;

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivoTxt))) {
                
                bw.write("=== TICKET DE COMPRA ===");
                bw.newLine();
                
                for (ItemCarrito item : listaCarrito) {
                    Producto p = item.getProducto();
                    int cantidad = item.getCantidad();
                    double subTotal = p.getPrecio()*cantidad;
                    total += subTotal;
                    
                    bw.write(item.toString() + " $ "+subTotal );
                    bw.newLine();
                                        
                }
                bw.newLine();
                bw.write("TOTAL A PAGAR: $"+ total);
     
            }catch (IOException e) {
                lblMensaje.setText("Error al generar ticket");
                return;   
            }
            actualizarStock();
            guardarProductos();
            tablaProductos.refresh();
            
            
            listaCarrito.clear();
            listViewCarrito.getItems().clear();
            lblMensaje.setText("Compra realizada con exito...!");
        }
    }
    
    private void actualizarStock() {

        for (ItemCarrito item : listaCarrito) {

            Producto producto = item.getProducto();
            producto.setStock(producto.getStock() - item.getCantidad());
        }
    }
    
    private void guardarProductos() {

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(archivoDat))) {

            oos.writeObject(listaProductos);

        } catch (IOException e) {
            lblMensaje.setText("Error al guardar productos");
        }
    }
    
    
    private void cargarProductos() {

        if (!archivoDat.exists()) {
            listaProductos = new ArrayList<>();
            tablaProductos.setItems(FXCollections.observableArrayList(listaProductos));
            return;
        }

        try (ObjectInputStream ois =
                new ObjectInputStream(new FileInputStream(archivoDat))) {

            listaProductos = (List<Producto>) ois.readObject();
            tablaProductos.setItems(FXCollections.observableArrayList(listaProductos));

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            lblMensaje.setText("Error al leer la lista");
            listaProductos = new ArrayList<>();
            tablaProductos.setItems(FXCollections.observableArrayList(listaProductos));
        }
    }
    
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        //Conectar columnas con atributos de tabla productos:
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        
        //Cargo los productos a la listView
        cargarProductos();
                
    }    
    
}
