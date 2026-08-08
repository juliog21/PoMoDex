package com.pokedex.kantopokedex;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;
import java.util.List;

public class HelloApplication extends Application {

    private Stage primaryStage;

    private Scene mainScene;
    private Scene searchScene;
    private Scene browseScene;
    private Scene favoritesScene;

    private PokeAPIService apiService = new PokeAPIService();
    private FavoritesManager favoritesManager = new FavoritesManager();


    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        Image pokeball = new Image(getClass().getResourceAsStream("/images/pokeball.png"));
        primaryStage.getIcons().add(pokeball); // for windows taskbar icon

        // for mac dock icon
        try {
            java.awt.Taskbar taskbar = java.awt.Taskbar.getTaskbar();
            java.awt.Image dockImage = javax.imageio.ImageIO.read(
                    getClass().getResourceAsStream("/images/pokeball.png")
            );
            taskbar.setIconImage(dockImage);
        } catch (Exception e) {
            System.out.println("Dock icon not supported: " + e.getMessage());
        } // end of cod for mac dock icon

        mainScene = createMainScene(pokeball);
        searchScene = createSearchScene();
        browseScene = createBrowseScene();
        favoritesScene = createFavoritesScene();

        // add style from style.css
        String css = getClass().getResource("/style.css").toExternalForm();
        mainScene.getStylesheets().add(css);
        searchScene.getStylesheets().add(css);
        browseScene.getStylesheets().add(css);
        favoritesScene.getStylesheets().add(css);

        primaryStage.setTitle("Kanto Pokédex");
        primaryStage.setScene(mainScene);
        primaryStage.show();
    }

    private void switchScene(Scene scene, String title) {
        primaryStage.setTitle(title);

        if (scene == favoritesScene) {
            favoritesScene = createFavoritesScene();
            String css = getClass().getResource("/style.css").toExternalForm();
            favoritesScene.getStylesheets().add(css);
            primaryStage.setScene(favoritesScene);
        } else {
            primaryStage.setScene(scene);
        }
    }

    // ---------------- MAIN ----------------
    private Scene createMainScene(Image pokeball) {

        Label title = new Label("Welcome Trainer!");
        title.setFont(new Font(20));

        ImageView view = new ImageView(pokeball);
        view.setFitWidth(150);
        view.setFitHeight(150);

        Button searchBtn = new Button("Search");
        Button browseBtn = new Button("Browse");
        Button favBtn = new Button("Favorites");
        Button exitBtn = new Button("Exit");

        searchBtn.setOnAction(e -> switchScene(searchScene, "Search"));
        browseBtn.setOnAction(e -> switchScene(browseScene, "Browse"));
        favBtn.setOnAction(e -> switchScene(favoritesScene, "Favorites"));
        exitBtn.setOnAction(e -> primaryStage.close());

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));
        grid.add(searchBtn, 0, 0);
        grid.add(browseBtn, 1, 0);
        grid.add(favBtn, 0, 1);
        grid.add(exitBtn, 1, 1);

        searchBtn.setPrefSize(120, 60);
        browseBtn.setPrefSize(120, 60);
        favBtn.setPrefSize(120, 60);
        exitBtn.setPrefSize(120, 60);

        VBox layout = new VBox(20, title, view, grid);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));

        return new Scene(layout, 400, 500);
    }

    // ---------------- SEARCH ----------------
    private Scene createSearchScene() {

        Label title = new Label("Search Pokémon");
        title.getStyleClass().add("title");

        TextField input = new TextField();
        input.setPromptText("Name or Pokédex number...");
        HBox.setHgrow(input, Priority.ALWAYS);

        Button searchBtn = new Button("Search");

        HBox inputRow = new HBox(10, input, searchBtn);
        inputRow.setAlignment(Pos.CENTER);
        inputRow.setPadding(new Insets(0, 20, 0, 20));

        Label statusLabel = new Label("");

        ImageView spriteView = new ImageView();
        spriteView.setFitWidth(96);
        spriteView.setFitHeight(96);
        spriteView.setVisible(false);

        Button backBtn = new Button("Back");
        backBtn.setOnAction(e -> switchScene(mainScene, "Kanto Pokédex"));

        VBox layout = new VBox(20, title, inputRow, statusLabel, spriteView, backBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));

        int[] randomIds = {25, 39, 52, 54, 79, 113, 132, 143, 4, 7, 1, 94, 130, 149};

        searchBtn.setOnAction(e -> {
            String query = input.getText().trim();

            if (query.isEmpty()) {
                statusLabel.setText("Please enter a name or number.");
                return;
            }

            statusLabel.setText("Analyzing...");
            spriteView.setVisible(true);
            searchBtn.setDisable(true);
            input.setDisable(true);

            // add sprite cycle before going to details page
            Thread animThread = new Thread(() -> {
                int cycles = 16;
                for (int i = 0; i < cycles; i++) {
                    int spriteId = randomIds[i % randomIds.length];
                    String spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/"
                            + spriteId + ".png";
                    Image img = new Image(spriteUrl, true);
                    javafx.application.Platform.runLater(() -> spriteView.setImage(img));
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                    }
                }

                DetailedPokemon pokemon = apiService.fetchPokemon(query);

                javafx.application.Platform.runLater(() -> {
                    spriteView.setVisible(false);
                    searchBtn.setDisable(false);
                    input.setDisable(false);

                    if (pokemon == null) {
                        statusLabel.setText("Not found. Only Kanto Pokémon (1-151) are supported.");
                    } else {
                        statusLabel.setText("");
                        input.clear();
                        primaryStage.setTitle("Details");
                        primaryStage.setScene(createDetailScene(pokemon, searchScene));
                    }
                });
            });
            animThread.setDaemon(true);
            animThread.start();
        });

        return new Scene(layout, 400, 500);
    }

    // ---------------- BROWSE ----------------
    private Scene createBrowseScene() {

        Label title = new Label("Browse Pokémon");
        title.getStyleClass().add("title");

        ListView<String> listView = new ListView<>();

        Button backBtn = new Button("Back");

        Thread loaderThread = new Thread(() -> {
            List<String> names = apiService.fetchKantoPokemonNames();
            javafx.application.Platform.runLater(() -> listView.getItems().addAll(names));
        });
        loaderThread.setDaemon(true);
        loaderThread.start();

        listView.setOnMouseClicked(e -> {
            String selected = listView.getSelectionModel().getSelectedItem();
            if (selected == null) return;

            Thread fetchThread = new Thread(() -> {
                DetailedPokemon pokemon = apiService.fetchPokemon(selected);
                javafx.application.Platform.runLater(() -> {
                    if (pokemon != null) {
                        primaryStage.setTitle("Details");
                        primaryStage.setScene(createDetailScene(pokemon, browseScene));
                    }
                });
            });
            fetchThread.setDaemon(true);
            fetchThread.start();
        });

        backBtn.setOnAction(e -> switchScene(mainScene, "Kanto Pokédex"));

        VBox layout = new VBox(10, title, listView, backBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(15));

        return new Scene(layout, 400, 500);
    }

    // ---------------- FAVORITES ----------------
    private Scene createFavoritesScene() {

        Label title = new Label("Favorites");
        title.getStyleClass().add("title");

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        List<DetailedPokemon> favorites = favoritesManager.getFavorites();

        if (favorites.isEmpty()) {
            Label emptyLabel = new Label("No favorite Pokémon selected yet.");
            emptyLabel.setAlignment(Pos.CENTER);
            grid.add(emptyLabel, 0, 0, 3, 1);
        } else {
            int row = 0;
            int col = 0;

            for (int i = 0; i < 12; i++) {
                if (i < favorites.size()) {
                    DetailedPokemon p = favorites.get(i);

                    ImageView sprite = new ImageView();
                    sprite.setFitWidth(80);
                    sprite.setFitHeight(80);

                    if (p.getSpriteUrl() != null) {
                        Image img = new Image(p.getSpriteUrl(), true);
                        sprite.setImage(img);
                    }

                    Label name = new Label(p.getName());
                    name.setAlignment(Pos.CENTER);

                    VBox cell = new VBox(5, sprite, name);
                    cell.getStyleClass().add("fav-cell");

                    cell.setOnMouseClicked(e -> {
                        primaryStage.setTitle("Details");
                        primaryStage.setScene(createDetailScene(p, favoritesScene));
                    });

                    grid.add(cell, col, row);
                } else {
                    VBox empty = new VBox();
                    empty.getStyleClass().add("fav-empty-slot");
                    grid.add(empty, col, row);
                }

                col++;
                if (col == 3) {
                    col = 0;
                    row++;
                }
            }
        }

        Label removeLabel = new Label("Remove Pokémon:");
        TextField removeInput = new TextField();
        removeInput.setPromptText("Name or Pokédex number...");
        HBox.setHgrow(removeInput, Priority.ALWAYS);

        Button removeBtn = new Button("Remove");
        Label removeStatus = new Label("");

        HBox removeRow = new HBox(10, removeInput, removeBtn);
        removeRow.setAlignment(Pos.CENTER);
        removeRow.setPadding(new Insets(0, 20, 0, 20));

        removeBtn.setOnAction(e -> {
            String query = removeInput.getText().trim().toLowerCase();

            if (query.isEmpty()) {
                removeStatus.setText("Enter a name or number.");
                return;
            }

            boolean removed = favoritesManager.removeFavorite(query);

            if (removed) {
                removeStatus.setText("Removed successfully.");
                favoritesScene = createFavoritesScene();
                String css = getClass().getResource("/style.css").toExternalForm();
                favoritesScene.getStylesheets().add(css);
                primaryStage.setScene(favoritesScene);
            } else {
                removeStatus.setText("Pokémon not found in favorites.");
            }
        });

        Button backBtn = new Button("Back");
        backBtn.setOnAction(e -> switchScene(mainScene, "Kanto Pokédex"));

        VBox layout = new VBox(15, title, grid, removeLabel, removeRow, removeStatus, backBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));

        Scene scene = new Scene(layout, 400, 700);
        String css = getClass().getResource("/style.css").toExternalForm();
        scene.getStylesheets().add(css);
        return scene;
    }

    // ---------------- DETAILS ----------------
    private Scene createDetailScene(DetailedPokemon pokemon, Scene previousScene) {

        // --- TOP PANEL ---
        Label idLabel = new Label("#" + String.format("%03d", pokemon.getId()));
        idLabel.getStyleClass().add("detail-id-label");

        Label nameLabel = new Label(pokemon.getName());
        nameLabel.getStyleClass().add("detail-name-label");

        HBox typeBadges = new HBox(6);
        typeBadges.setAlignment(Pos.CENTER_LEFT);
        for (String t : pokemon.getType().split("/")) {
            Label badge = new Label(t);
            badge.getStyleClass().addAll("type-badge", "type-" + t.toLowerCase());
            typeBadges.getChildren().add(badge);
        }

        VBox nameBox = new VBox(4, idLabel, nameLabel, typeBadges);
        nameBox.getStyleClass().add("detail-name-box");

        // --- SOUND BUTTON ---
        String cryUrl = apiService.fetchPokemonSoundUrl(pokemon.getName());

        Button soundBtn = new Button("Play Cry");
        soundBtn.getStyleClass().add("detail-sound-button");

        soundBtn.setOnAction( e -> {
            try {
                Media media = new Media(cryUrl);
                MediaPlayer player = new MediaPlayer(media);

                player.setOnError(() -> {
                    System.out.println("Media error: " + player.getError());
                    soundBtn.setText("Sound Error");
                });

                player.setOnReady(() -> {
                    player.play();
                    soundBtn.setDisable(true);
                    soundBtn.setText("Playing...");
                });

                player.setOnEndOfMedia(() -> {
                    javafx.application.Platform.runLater(() -> {
                        soundBtn.setDisable(false);
                        soundBtn.setText("Play Cry");
                    });
                });
            } catch (Exception ex) {
                soundBtn.setText("Sound Unavailable");
                System.out.println("Sound Error: " + ex.getMessage());
            }
        });

        ImageView sprite = new ImageView();
        sprite.setFitWidth(130);
        sprite.setFitHeight(130);
        if (pokemon.getSpriteUrl() != null) {
            Image image = new Image(pokemon.getSpriteUrl(), true);
            sprite.setImage(image);
        }

        HBox header = new HBox();
        header.getChildren().addAll(nameBox, sprite);
        HBox.setHgrow(nameBox, Priority.ALWAYS);
        header.setAlignment(Pos.CENTER);
        header.getStyleClass().add("detail-header");

        // --- STAT ROWS ---
        VBox statsBox = new VBox(0);
        statsBox.getStyleClass().add("detail-stats-box");
        statsBox.getChildren().addAll(
                createSoundRow(soundBtn),
                createDivider(),
                createStatRow("Height", pokemon.getHeight() + " ft"),
                createDivider(),
                createStatRow("Weight", pokemon.getWeight() + " lbs")
        );

        // --- DESCRIPTION BOX ---
        Label descTitle = new Label("Pokédex Entry");
        descTitle.getStyleClass().add("detail-desc-title");

        Label descLabel = new Label(pokemon.getDescription());
        descLabel.getStyleClass().add("detail-desc-label");
        descLabel.setMaxWidth(300);

        VBox descBox = new VBox(6, descTitle, descLabel);
        descBox.getStyleClass().add("detail-desc-box");

        // --- BUTTONS ---
        Button addFav = new Button("★  Add to Favorites");
        addFav.getStyleClass().add("detail-add-button");

        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("detail-back-button");

        addFav.setOnAction(e -> {
            favoritesManager.addFavorite(pokemon);
            addFav.setText("★  Added!");
            addFav.setDisable(true);
        });

        backBtn.setOnAction(e -> {
            primaryStage.setTitle("Kanto Pokédex");
            primaryStage.setScene(previousScene);
        });

        HBox buttonRow = new HBox(15, backBtn, addFav);
        buttonRow.getStyleClass().add("detail-button-row");

        // --- FULL LAYOUT ---
        VBox layout = new VBox(0, header, statsBox, descBox, buttonRow);
        layout.getStyleClass().add("detail-root");

        String css = getClass().getResource("/style.css").toExternalForm();
        Scene scene = new Scene(layout, 400, 500);
        scene.getStylesheets().add(css);

        return scene;
    }

    // --- Helper: stat row ---
    private HBox createStatRow(String label, String value) {
        Label key = new Label(label);
        key.getStyleClass().add("stat-key");

        Label val = new Label(value);
        val.getStyleClass().add("stat-value");

        HBox row = new HBox(20, key, val);
        row.getStyleClass().add("stat-row");
        return row;
    }

    // --- Helper: divider ---
    private javafx.scene.shape.Line createDivider() {
        javafx.scene.shape.Line line = new javafx.scene.shape.Line(0, 0, 360, 0);
        line.setStyle("-fx-stroke: #EEEEEE;");
        return line;
    }

    // --- Helper: sound row ---
    private HBox createSoundRow(Button soundBtn) {
        Label key = new Label("Cry");
        key.getStyleClass().add("stat-key");

        soundBtn.getStyleClass().clear();
        soundBtn.getStyleClass().add("detail-sound-inline-button");

        HBox row = new HBox(20, key, soundBtn);
        row.getStyleClass().add("stat-row");
        return row;
    }

    public static void main(String[] args) {
        System.setProperty("apple.awt.application.name", "Kanto Pokédex");
        launch();
    }
}