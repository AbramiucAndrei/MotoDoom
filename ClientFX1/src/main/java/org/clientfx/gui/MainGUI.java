package org.clientfx.gui;

import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import org.model.Participant;
import org.model.Race;
import org.model.Team;
import org.services.ContestException;
import org.services.ObserverInterface;
import org.services.ServiceInterface;

import java.util.List;
import java.util.Map;

public class MainGUI implements ObserverInterface {

    @FXML
    private VBox vboxMain;
    @FXML
    private TableView<Participant> tableTeams;
    @FXML
    private TableColumn<Participant,String> columnName;
    @FXML
    private TableColumn<Participant,String> columnCapacity;
    @FXML
    private ChoiceBox<Team> dropTeams;

    @FXML
    private ChoiceBox<Race> dropAvalibleRaces;
    @FXML
    private TextField textCNP;
    @FXML
    private TextField textNume;
    @FXML
    private ChoiceBox<Team> dropAvalibleTeams;
    @FXML
    private Button btnRegister;


    private ServiceInterface server;

    public MainGUI(ServiceInterface server) {
        this.server = server;
    }

    @FXML
    public void initialize() throws ContestException {
        setRaces();
        setTeams();
        setRegisterPage();
    }

    @Override
    public void adminLoggedIn(String adminUsername) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Admin logged in: " + adminUsername);
            alert.show();
        });
    }

    @Override
    public void newParticipantRegistered(String participantName) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "New participant registered: " + participantName);
            alert.showAndWait();

            setRaces();
            //setTeamMembers();
        });
    }

    @FXML
    private void registerNewParticipant() {
        String cnp = textCNP.getText();
        String name = textNume.getText();
        Integer raceId = dropAvalibleRaces.getValue().getId();
        Integer teamId = dropAvalibleTeams.getValue().getId();

        try {
            Integer participantId = server.registerParticipant(cnp, name, raceId, teamId);
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                        String.format("Participant with id:%d has been saved successfully!", participantId));
                alert.showAndWait();
            });
        } catch (Exception e) {
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Participant save failed!");
                alert.showAndWait();
            });
        }
    }

    private void setTeamMembers()  {

        Team selectedTeam = dropTeams.getSelectionModel().getSelectedItem();

        if (selectedTeam != null) {

            Platform.runLater(() -> {
                List<Participant> teamMembers = null;
                try {
                    teamMembers = server.getTeamMembers(selectedTeam);
                } catch (ContestException e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Error at setting team members: "+e.getMessage());
                    alert.show();
                    return;
                }
                tableTeams.setItems(FXCollections.observableArrayList(teamMembers));
                columnName.setCellValueFactory(cellData ->
                        new SimpleStringProperty(cellData.getValue().getName()));
                columnCapacity.setCellValueFactory(cellData ->
                {
                    try {
                        return new SimpleStringProperty(server.getRaceCapacity(cellData.getValue().getRaceId()));
                    } catch (ContestException e) {
                        Alert alert = new Alert(Alert.AlertType.ERROR, "Error at setting team members: "+e.getMessage());
                        alert.show();
                        return null;
                    }
                });
                tableTeams.getColumns().setAll(columnName, columnCapacity);
            });
        } else {
            Platform.runLater(() -> tableTeams.setItems(FXCollections.observableArrayList()));
        }
    }

    private void setRaces() {
        try {
            Map<String, List<Race>> races = server.getRacesByCapacity();

            Platform.runLater(() -> {
                vboxMain.getChildren().clear();
                for (var entry : races.entrySet()) {
                    String capacity = entry.getKey();
                    List<Race> raceList = entry.getValue();

                    Label capacityLabel = new Label("Capacity: " + capacity);
                    vboxMain.getChildren().add(capacityLabel);

                    TableView<Race> raceTable = new TableView<>();
                    ObservableList<Race> raceObservableList = FXCollections.observableArrayList(raceList);
                    raceTable.setItems(raceObservableList);

                    TableColumn<Race, String> raceName = new TableColumn<>("Race Name");
                    raceName.setCellValueFactory(celldata -> new SimpleStringProperty(celldata.getValue().getRaceName()));

                    TableColumn<Race, Integer> columnNumberOfParticipants = new TableColumn<>("Number of participants");
                    columnNumberOfParticipants.setCellValueFactory(celldata ->
                    {
                        try {
                            return new SimpleIntegerProperty(server.getNumberOfRaceParticipants(celldata.getValue())).asObject();
                        } catch (ContestException e) {
                            throw new RuntimeException(e);
                        }
                    });

                    raceTable.getColumns().addAll(raceName, columnNumberOfParticipants);
                    vboxMain.getChildren().add(raceTable);
                }
            });
        } catch (ContestException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Error at setting races: "+e.getMessage());
            alert.show();
        }
    }

    private void setRegisterPage() throws ContestException {
        List<Race> raceList = server.getAllRaces();
        Platform.runLater(() -> {
            dropAvalibleRaces.setItems(FXCollections.observableArrayList(raceList));
            dropAvalibleRaces.setConverter(new StringConverter<Race>() {
                @Override
                public String toString(Race race) {
                    return race != null ? String.format("%s : %s", race.getRaceName(), race.getEngineCapacity()) : null;
                }

                @Override
                public Race fromString(String raceString) {
                    for (var race : raceList) {
                        if (race.getRaceName().equals(raceString.split(" ")[0])) {
                            return race;
                        }
                    }
                    return null;
                }
            });
        });

        List<Team> teamsList = server.getAllTeams();
        teamsList.add(0, new Team(-1, "FARA ECHIPA"));
        Platform.runLater(() -> {
            dropAvalibleTeams.setItems(FXCollections.observableArrayList(teamsList));
            dropAvalibleTeams.setConverter(new StringConverter<Team>() {
                @Override
                public String toString(Team team) {
                    return team != null ? team.getTeamName() : null;
                }

                @Override
                public Team fromString(String teamName) {
                    for (Team team : teamsList) {
                        if (team.getTeamName().equals(teamName)) {
                            return team;
                        }
                    }
                    return null;
                }
            });
        });
    }

    private void setTeams() throws ContestException {
        List<Team> allTeams = server.getAllTeams();
        StringConverter<Team> stringConverter = new StringConverter<Team>() {
            @Override
            public String toString(Team team) {
                return team != null ? team.getTeamName() : "null";
            }

            @Override
            public Team fromString(String s) {
                try {
                    return server.getTeamByName(s);
                } catch (ContestException e) {
                    throw new RuntimeException(e);
                }
            }
        };

        Platform.runLater(() -> {
            dropTeams.setConverter(stringConverter);
            dropTeams.setItems(FXCollections.observableArrayList(allTeams));
            dropTeams.setOnAction(actionEvent -> {
                setTeamMembers();
            });
        });
    }

}