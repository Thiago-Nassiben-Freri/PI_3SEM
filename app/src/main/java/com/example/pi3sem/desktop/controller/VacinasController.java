package com.example.pi3sem.desktop.controller;

import java.time.format.DateTimeFormatter;
import java.util.Optional;

import com.example.pi3sem.desktop.Tema;
import com.example.pi3sem.desktop.model.ProximaDose;
import com.example.pi3sem.desktop.model.Vacina;
import com.example.pi3sem.desktop.service.ApiService;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Controla a tela de vacinas: catálogo de vacinas e doses próximas ou vencidas.
 */
public class VacinasController {
    // Tamanho padrão da janela de cadastro, para todos os campos aparecerem sem cortar
    private static final double LARGURA_FORM = 520;
    private static final double ALTURA_FORM = 650;

    // O que a tela está mostrando
    private static final String CATALOGO = "CATALOGO";
    private static final String PROXIMAS = "PROXIMAS";
    private static final String VENCIDAS = "VENCIDAS";

    @FXML
    private Label lblFiltro;
    @FXML
    private Button btnNovaVacina;
    @FXML
    private HBox boxAcoesCatalogo;
    @FXML
    private Label lblMensagem;

    // Catálogo
    @FXML
    private TableView<Vacina> tabelaCatalogo;
    @FXML
    private TableColumn<Vacina, String> colNome;
    @FXML
    private TableColumn<Vacina, String> colTipo;
    @FXML
    private TableColumn<Vacina, String> colDosagem;
    @FXML
    private TableColumn<Vacina, Integer> colPeriodicidade;
    @FXML
    private TableColumn<Vacina, String> colFabricante;

    // Doses
    @FXML
    private TableView<ProximaDose> tabelaDoses;
    @FXML
    private TableColumn<ProximaDose, String> colAnimal;
    @FXML
    private TableColumn<ProximaDose, String> colTutor;
    @FXML
    private TableColumn<ProximaDose, String> colVacina;
    @FXML
    private TableColumn<ProximaDose, String> colDose;
    @FXML
    private TableColumn<ProximaDose, String> colUltima;
    @FXML
    private TableColumn<ProximaDose, String> colProxima;
    @FXML
    private TableColumn<ProximaDose, String> colSituacao;

    private DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Guarda o que está sendo mostrado, para recarregar a mesma lista depois de salvar
    private String modo = CATALOGO;

    @FXML
    public void initialize() {
        // Colunas do catálogo
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colDosagem.setCellValueFactory(new PropertyValueFactory<>("dosagem"));
        colPeriodicidade.setCellValueFactory(new PropertyValueFactory<>("periodicidadeDias"));
        colFabricante.setCellValueFactory(new PropertyValueFactory<>("fabricante"));
        tabelaCatalogo.setPlaceholder(new Label("Nenhuma vacina cadastrada. Clique em Nova vacina."));

        // Colunas das doses
        colAnimal.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPet()));
        colTutor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTutor()));
        colVacina.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVacina()));
        colDose.setCellValueFactory(c -> {
            String texto = "";
            if (c.getValue().getNumeroDose() != null) {
                texto = String.valueOf(c.getValue().getNumeroDose());
            }
            return new SimpleStringProperty(texto);
        });
        colUltima.setCellValueFactory(c -> {
            String texto = "";
            if (c.getValue().getUltimaAplicacao() != null) {
                texto = c.getValue().getUltimaAplicacao().format(formato);
            }
            return new SimpleStringProperty(texto);
        });
        colProxima.setCellValueFactory(c -> {
            String texto = "";
            if (c.getValue().getProximaDose() != null) {
                texto = c.getValue().getProximaDose().format(formato);
            }
            return new SimpleStringProperty(texto);
        });
        colSituacao.setCellValueFactory(c -> new SimpleStringProperty(textoSituacao(c.getValue())));

        // A tela abre mostrando o catálogo
        mostrar(CATALOGO);
    }

    @FXML
    private void catalogo() {
        mostrar(CATALOGO);
    }

    @FXML
    private void proximas() {
        mostrar(PROXIMAS);
    }

    @FXML
    private void vencidas() {
        mostrar(VENCIDAS);
    }

    @FXML
    private void novaVacina() {
        abrirFormularioVacina(null);
    }

    @FXML
    private void editarVacina() {
        Vacina selecionada = tabelaCatalogo.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            lblMensagem.setText("Selecione uma vacina na tabela.");
            return;
        }
        abrirFormularioVacina(selecionada);
    }

    @FXML
    private void excluirVacina() {
        Vacina selecionada = tabelaCatalogo.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            lblMensagem.setText("Selecione uma vacina na tabela.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        Tema.configurarDialogo(alerta.getDialogPane());
        alerta.setTitle("Excluir vacina");
        alerta.setHeaderText("Deseja excluir a vacina " + selecionada.getNome() + "?");
        Optional<ButtonType> resposta = alerta.showAndWait();
        if (resposta.isEmpty() || resposta.get() != ButtonType.OK) {
            return;
        }

        lblMensagem.setText("");
        new Thread(() -> {
            try {
                ApiService.delete("/vacinas/" + selecionada.getIdVacina());
                Platform.runLater(() -> carregar());
            } catch (Exception e) {
                // Ex.: vacina que já foi aplicada em algum animal pode não ser excluída
                Platform.runLater(() -> lblMensagem.setText(e.getMessage()));
            }
        }).start();
    }

    @FXML
    private void registrarAplicacao() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/aplicacao-form.fxml"));
            criarJanela(loader, "Registrar aplicação").showAndWait();
            carregar();
        } catch (Exception e) {
            lblMensagem.setText("Não foi possível abrir a janela.");
        }
    }

    // Troca o que aparece na tela: catálogo ou doses
    private void mostrar(String novoModo) {
        modo = novoModo;
        boolean catalogo = modo.equals(CATALOGO);

        tabelaCatalogo.setVisible(catalogo);
        tabelaCatalogo.setManaged(catalogo);
        boxAcoesCatalogo.setVisible(catalogo);
        boxAcoesCatalogo.setManaged(catalogo);
        btnNovaVacina.setVisible(catalogo);
        btnNovaVacina.setManaged(catalogo);
        tabelaDoses.setVisible(!catalogo);
        tabelaDoses.setManaged(!catalogo);

        if (catalogo) {
            lblFiltro.setText("Mostrando: catálogo de vacinas");
        } else if (modo.equals(VENCIDAS)) {
            lblFiltro.setText("Mostrando: doses vencidas");
            tabelaDoses.setPlaceholder(new Label("Nenhuma dose vencida."));
        } else {
            lblFiltro.setText("Mostrando: próximas doses");
            tabelaDoses.setPlaceholder(new Label("Nenhuma dose prevista para os próximos dias."));
        }
        carregar();
    }

    // Busca na API a lista do que está sendo mostrado e preenche a tabela certa
    private void carregar() {
        lblMensagem.setText("");
        String modoAtual = modo;
        new Thread(() -> {
            try {
                if (modoAtual.equals(CATALOGO)) {
                    String json = ApiService.get("/vacinas");
                    Vacina[] vacinas = ApiService.getMapper().readValue(json, Vacina[].class);
                    Platform.runLater(() -> tabelaCatalogo.getItems().setAll(vacinas));
                } else {
                    String caminho = modoAtual.equals(VENCIDAS) ? "/aplicacoes/vencidas" : "/aplicacoes/proximas-doses";
                    String json = ApiService.get(caminho);
                    ProximaDose[] doses = ApiService.getMapper().readValue(json, ProximaDose[].class);
                    Platform.runLater(() -> tabelaDoses.getItems().setAll(doses));
                }
            } catch (Exception e) {
                Platform.runLater(() -> lblMensagem.setText(e.getMessage()));
            }
        }).start();
    }

    // Transforma VENCIDA / PROXIMA / EM_DIA em texto para a tela
    private String textoSituacao(ProximaDose dose) {
        String situacao = dose.getSituacao();
        if (situacao == null) {
            return "";
        }
        if (situacao.equals("VENCIDA")) {
            return "Vencida";
        }
        if (situacao.equals("PROXIMA")) {
            return "Próxima (" + dose.getDiasRestantes() + " dias)";
        }
        if (situacao.equals("EM_DIA")) {
            return "Em dia";
        }
        return situacao;
    }

    // Abre o formulário de vacina. vacina = null significa novo cadastro
    private void abrirFormularioVacina(Vacina vacina) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/vacina-form.fxml"));
            Stage janela = criarJanela(loader, vacina == null ? "Nova vacina" : "Editar vacina");

            VacinaFormController form = loader.getController();
            form.setVacina(vacina);

            janela.showAndWait();
            carregar(); // recarrega a lista depois de fechar
        } catch (Exception e) {
            lblMensagem.setText("Não foi possível abrir o formulário.");
        }
    }

    // Cria o pop-up com o tamanho padrão dos formulários
    private Stage criarJanela(FXMLLoader loader, String titulo) throws Exception {
        Stage janela = new Stage();
        janela.setTitle(titulo);
        janela.initModality(Modality.APPLICATION_MODAL); // trava a tela de trás até fechar
        janela.setScene(Tema.criarCena(loader.load(), LARGURA_FORM, ALTURA_FORM));
        return janela;
    }
}