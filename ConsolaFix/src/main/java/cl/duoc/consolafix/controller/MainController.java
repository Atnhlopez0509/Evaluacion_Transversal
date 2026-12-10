package cl.duoc.consolafix.controller;

import cl.duoc.consolafix.dao.OrdenReparacionDAO;
import cl.duoc.consolafix.dao.OrdenReparacionDaoImpl;
import cl.duoc.consolafix.dao.PersistenciaException;
import cl.duoc.consolafix.model.ConsolaPortatil;
import cl.duoc.consolafix.model.ConsolaSobreMesa;
import cl.duoc.consolafix.model.Dispositivo;
import cl.duoc.consolafix.model.Control;
import cl.duoc.consolafix.model.OrdenReparacion;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/** Controla el formulario de ingreso y la tabla de órdenes del taller. */
public class MainController {
    private final OrdenReparacionDAO dao = new OrdenReparacionDaoImpl();

    @FXML private TextField txtRut, txtNombreCliente, txtCorreo, txtTelefono, txtCsi, txtModelo, txtAnio;
    @FXML private TextField txtAlmacenamiento, txtPantalla;
    @FXML private ComboBox<String> cbTipo, cbMarca, cbFalla, cbEstado, cbEdicion, cbBateria, cbConexion;
    @FXML private CheckBox chkLectorDiscos, chkControlesDesmontables, chkFallaDrift, chkHaptica;
    @FXML private Button btnRegistrar, btnCancelar;
    @FXML private TableView<OrdenReparacion> tabla;
    @FXML private TableColumn<OrdenReparacion, String> colCsi, colTipo, colModelo, colFalla, colEstado, colCosto;
    @FXML private Label lblMensaje;

    private OrdenReparacion ordenEnEdicion;

    @FXML private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("Consola de sobremesa", "Consola portátil", "Control / mando"));
        cbMarca.setItems(FXCollections.observableArrayList("Sony", "Microsoft", "Nintendo", "Otra"));
        cbFalla.setItems(FXCollections.observableArrayList("No enciende", "Problema de imagen", "Sobrecalentamiento", "Drift", "Otro"));
        cbEstado.setItems(FXCollections.observableArrayList("Recibida", "En diagnóstico", "En reparación", "Lista para retiro"));
        cbEdicion.setItems(FXCollections.observableArrayList("Estándar", "Slim", "Pro", "Especial"));
        cbBateria.setItems(FXCollections.observableArrayList("Óptima", "Degradada", "Hinchada"));
        cbConexion.setItems(FXCollections.observableArrayList("Alámbrico", "Inalámbrico"));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        colCsi.setCellValueFactory(c -> prop(c.getValue().getCsi()));
        colTipo.setCellValueFactory(c -> prop(c.getValue().getTipo()));
        colModelo.setCellValueFactory(c -> prop(c.getValue().getModelo()));
        colFalla.setCellValueFactory(c -> prop(c.getValue().getFalla()));
        colEstado.setCellValueFactory(c -> prop(c.getValue().getEstado()));
        colCosto.setCellValueFactory(c -> prop(c.getValue().getCosto()));
        tabla.setPlaceholder(new Label("No hay órdenes para mostrar."));
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        cargarTabla();
    }

    @FXML private void onRegistrar() {
        OrdenReparacion orden;
        try { orden = crearDesdeFormulario(); }
        catch (IllegalArgumentException e) { mostrar(e.getMessage(), "#8a1f1f"); return; }
        try {
            if (ordenEnEdicion == null) {
                if (existeCsi(orden.getCsi())) { mostrar("Ya existe un dispositivo con ese CSI.", "#8a1f1f"); return; }
                if (cbEstado.getValue() == null) orden.setEstado("Recibida");
                dao.insertar(orden);
                mostrar("Orden registrada correctamente.", "#1e4620");
            } else {
                orden.setId(ordenEnEdicion.getId());
                orden.setEstado(cbEstado.getValue() == null ? ordenEnEdicion.getEstado() : cbEstado.getValue());
                dao.actualizar(orden);
                mostrar("Orden actualizada correctamente.", "#1e4620");
            }
            cargarTabla(); limpiarFormulario();
        } catch (PersistenciaException e) { mostrar(e.getMessage(), "#8a1f1f"); }
    }

    @FXML private void onEditar() {
        OrdenReparacion o = tabla.getSelectionModel().getSelectedItem();
        if (o == null) { mostrar("Selecciona una orden de la tabla para editar.", "#8a1f1f"); return; }
        ordenEnEdicion = o;
        txtCsi.setText(o.getCsi()); txtRut.setText(o.getRut()); txtNombreCliente.setText(o.getNombreCliente());
        txtCorreo.setText(o.getCorreo()); txtTelefono.setText(o.getTelefono()); txtModelo.setText(o.getModelo());
        txtAnio.setText(texto(o.getAnio())); txtAlmacenamiento.setText(texto(o.getAlmacenamiento()));
        txtPantalla.setText(texto(o.getPantalla())); cbTipo.setValue(o.getTipo()); cbMarca.setValue(o.getMarca());
        cbFalla.setValue(o.getFalla()); cbEstado.setValue(o.getEstado()); cbEdicion.setValue(o.getEdicion());
        cbBateria.setValue(o.getBateria()); cbConexion.setValue(o.getConexion());
        chkLectorDiscos.setSelected(o.isLectorDiscos()); chkControlesDesmontables.setSelected(o.isControlesDesmontables());
        chkFallaDrift.setSelected(o.isFallaDrift()); chkHaptica.setSelected(o.isHaptica());
        btnRegistrar.setText("Guardar cambios"); btnCancelar.setDisable(false);
        actualizarCamposPorTipo(); mostrar("Editando orden " + o.getCsi() + ".", "#1f3a56");
    }

    @FXML private void onCancelar() { limpiarFormulario(); mostrar("Edición cancelada.", "#1f3a56"); }

    @FXML private void onAvanzarEstado() {
        OrdenReparacion o = tabla.getSelectionModel().getSelectedItem();
        if (o == null) { mostrar("Selecciona una orden para avanzar su estado.", "#8a1f1f"); return; }
        int i = cbEstado.getItems().indexOf(o.getEstado());
        String nuevo = cbEstado.getItems().get(Math.min(i + 1, cbEstado.getItems().size() - 1));
        try { dao.actualizarEstado(o.getId(), nuevo); cargarTabla(); mostrar("Estado actualizado: " + nuevo + ".", "#1e4620"); }
        catch (PersistenciaException e) { mostrar(e.getMessage(), "#8a1f1f"); }
    }
