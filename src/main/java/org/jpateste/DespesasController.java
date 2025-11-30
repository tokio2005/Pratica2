package org.jpateste;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.dao.DespesaDao;
import org.model.Despesa;

import java.time.LocalDate;

public class DespesasController {

    // --- VARIÁVEIS DE INTERFACE (fx:id do FXML) ---
    @FXML private TextField descricaoField;
    @FXML private TextField valorField;
    @FXML private DatePicker dataPicker;
    @FXML private ComboBox<String> categoriaCombo;
    @FXML private TableView<Despesa> despesasTable;
    @FXML private Label totalLabel;

    // --- LÓGICA DE DADOS ---
    private final DespesaDao despesaDao = new DespesaDao();
    private final ObservableList<Despesa> despesasData = FXCollections.observableArrayList();
    private final String[] CATEGORIAS = {"Alimentação", "Transporte", "Lazer", "Contas", "Outros"};

    // --- INICIALIZAÇÃO ---

    @FXML
    public void initialize() {
        categoriaCombo.getItems().addAll(CATEGORIAS);
        configurarColunasTabela();
        carregarDespesas();

        despesasTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        preencherCampos(newSelection);
                    } else {
                        limparCampos();
                    }
                }
        );
    }

    // --- MÉTODOS AUXILIARES ---

    private void configurarColunasTabela() {
        TableColumn<Despesa, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Despesa, String> descCol = new TableColumn<>("Descrição");
        descCol.setCellValueFactory(new PropertyValueFactory<>("descricao"));

        TableColumn<Despesa, Double> valorCol = new TableColumn<>("Valor (R$)");
        valorCol.setCellValueFactory(new PropertyValueFactory<>("valor"));

        TableColumn<Despesa, LocalDate> dataCol = new TableColumn<>("Data");
        dataCol.setCellValueFactory(new PropertyValueFactory<>("data"));

        TableColumn<Despesa, String> catCol = new TableColumn<>("Categoria");
        catCol.setCellValueFactory(new PropertyValueFactory<>("categoria"));

        despesasTable.getColumns().addAll(idCol, descCol, valorCol, dataCol, catCol);
        despesasTable.setItems(despesasData);
    }

    private void carregarDespesas() {
        despesasData.clear();
        despesasData.addAll(despesaDao.listarDespesas());
        atualizarTotal();
    }

    private void atualizarTotal() {
        double total = despesaDao.calcularTotalDespesas();
        totalLabel.setText(String.format("Total de Despesas: R$ %.2f", total));
    }

    private void preencherCampos(Despesa despesa) {
        descricaoField.setText(despesa.getDescricao());
        valorField.setText(String.valueOf(despesa.getValor()));
        dataPicker.setValue(despesa.getData());
        categoriaCombo.setValue(despesa.getCategoria());
    }

    private void limparCampos() {
        descricaoField.clear();
        valorField.clear();
        dataPicker.setValue(null);
        categoriaCombo.getSelectionModel().clearSelection();
        despesasTable.getSelectionModel().clearSelection();
    }

    private void exibirAlerta(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    // --- MÉTODOS CRUD (onAction do FXML) ---

    @FXML
    private void adicionarDespesa() {
        String descricao = descricaoField.getText();
        String categoria = categoriaCombo.getValue();
        LocalDate data = dataPicker.getValue();

        if (descricao.isEmpty() || categoria == null || data == null || valorField.getText().isEmpty()) {
            exibirAlerta("Erro", "Preencha todos os campos.");
            return;
        }

        try {
            double valor = Double.parseDouble(valorField.getText().replace(",", "."));
            if (valor <= 0) { exibirAlerta("Erro", "O valor deve ser positivo."); return; }

            Despesa novaDespesa = new Despesa(0, descricao, valor, data, categoria);
            despesaDao.salvarDespesa(novaDespesa);

            carregarDespesas();
            limparCampos();

        } catch (NumberFormatException e) {
            exibirAlerta("Erro de Formato", "O campo Valor deve ser um número válido.");
        }
    }

    @FXML
    private void atualizarDespesa() {
        Despesa despesaSelecionada = despesasTable.getSelectionModel().getSelectedItem();
        if (despesaSelecionada == null) { exibirAlerta("Erro", "Selecione uma despesa na tabela."); return; }

        String descricao = descricaoField.getText();
        String categoria = categoriaCombo.getValue();
        LocalDate data = dataPicker.getValue();

        if (descricao.isEmpty() || categoria == null || data == null || valorField.getText().isEmpty()) { exibirAlerta("Erro", "Preencha todos os campos para a atualização."); return; }

        try {
            double valor = Double.parseDouble(valorField.getText().replace(",", "."));

            Despesa despesaAtualizada = new Despesa(
                    despesaSelecionada.getId(),
                    descricao, valor, data, categoria
            );

            despesaDao.atualizarDespesa(despesaAtualizada);
            carregarDespesas();
            limparCampos();

        } catch (NumberFormatException e) {
            exibirAlerta("Erro de Formato", "O campo Valor deve ser um número válido.");
        }
    }

    @FXML
    private void excluirDespesa() {
        Despesa despesaSelecionada = despesasTable.getSelectionModel().getSelectedItem();
        if (despesaSelecionada == null) { exibirAlerta("Erro", "Selecione uma despesa na tabela para excluir."); return; }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmação");
        confirmacao.setHeaderText("Tem certeza que deseja excluir esta despesa?");

        if (confirmacao.showAndWait().get() == ButtonType.OK) {
            despesaDao.excluirDespesa(despesaSelecionada.getId());
            carregarDespesas();
            limparCampos();
        }
    }
}