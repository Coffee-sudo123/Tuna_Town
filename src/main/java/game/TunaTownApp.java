package game;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.input.UserAction;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

/** FXGL scene and controls for Tuna Town. */
public class TunaTownApp extends GameApplication {

    private static final int WINDOW_WIDTH = 1040;
    private static final int WINDOW_HEIGHT = 680;
    private static final int OCEAN_WIDTH = 590;
    private static final double SURFACE_Y = 135.0;
    private static final double PIXELS_PER_METER = 4.2;
    private static final double BOAT_X = OCEAN_WIDTH / 2.0 + 20;

    private GameState state;

    private Rectangle waterRect;
    private Rectangle skyRect;
    private Rectangle pierRect;
    private Rectangle shackRed;
    private Rectangle shackYellow;
    private Rectangle boatHull;
    private Line fishingLine;
    private Circle hookCircle;
    private Circle yankRing;
    private Label yankLabel;
    private Label depthLabel;
    private Rectangle frenzyFill;
    private Label frenzyLabel;

    private Label coinsLabel;
    private Label subStatsLabel;
    private Button depthBtn;
    private Button sinkerBtn;
    private Button reelBtn;
    private Button hookBtn;
    private Button marketBtn;
    private Button lureBtn;
    private Button yankBtn;
    private Button frenzyBtn;
    private Button crabPotBtn;
    private Button autoWinchBtn;
    private Button prestigeBtn;

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setTitle("Tuna Town");
        settings.setVersion("0.1");
        settings.setWidth(WINDOW_WIDTH);
        settings.setHeight(WINDOW_HEIGHT);
    }

    @Override
    protected void initGame() {
        state = new GameState();
        createOceanScene();

        FXGL.getGameTimer().runAtInterval(() -> {
            double payout = state.collectCrabPotPayout();
            if (payout > 0) {
                showPopup("Crab Pots: +$" + GameState.format(payout), 60, 125, Color.web("#FFE86E"));
            }
        }, Duration.seconds(3));
    }

    @Override
    protected void initInput() {
        var input = FXGL.getInput();
        input.addAction(new UserAction("Turbo Winch / Power Yank") {
            @Override
            protected void onActionBegin() {
                if (input.getMouseXUI() <= OCEAN_WIDTH) {
                    state.holdingMouse = true;
                }
            }

            @Override
            protected void onActionEnd() {
                if (!state.holdingMouse) {
                    return;
                }

                state.holdingMouse = false;
                if (state.attemptPowerYank()) {
                    showPopup(
                        "POWER YANK! " + String.format("%.1fx", state.getPowerYankMult()),
                        210,
                        320,
                        Color.web("#6EFFA0")
                    );
                }
            }
        }, MouseButton.PRIMARY);
    }

    @Override
    protected void initUI() {
        Pane shopPane = new Pane();
        shopPane.setPrefSize(WINDOW_WIDTH - OCEAN_WIDTH, WINDOW_HEIGHT);
        shopPane.setTranslateX(OCEAN_WIDTH);
        shopPane.setBackground(new Background(new BackgroundFill(
            Color.web("#161A22"), CornerRadii.EMPTY, Insets.EMPTY
        )));

        coinsLabel = styledLabel(Color.web("#FFD746"), FontWeight.BOLD, 24);
        coinsLabel.setTranslateX(16);
        coinsLabel.setTranslateY(14);

        subStatsLabel = styledLabel(Color.web("#B4D7F0"), FontWeight.NORMAL, 12);
        subStatsLabel.setTranslateX(16);
        subStatsLabel.setTranslateY(46);

        depthBtn = createUpgradeButton();
        sinkerBtn = createUpgradeButton();
        reelBtn = createUpgradeButton();
        hookBtn = createUpgradeButton();
        marketBtn = createUpgradeButton();
        lureBtn = createUpgradeButton();
        yankBtn = createUpgradeButton();
        frenzyBtn = createUpgradeButton();
        crabPotBtn = createUpgradeButton();
        autoWinchBtn = createUpgradeButton();
        prestigeBtn = createUpgradeButton();
        wireUpgradeActions();

        Tab rodTab = createTab("Rod & Boat", depthBtn, sinkerBtn, reelBtn, hookBtn);
        Tab marketTab = createTab("Tuna Market", marketBtn, lureBtn, yankBtn, frenzyBtn);
        Tab townTab = createTab("Town & Prestige", crabPotBtn, autoWinchBtn, prestigeBtn);

        TabPane tabPane = new TabPane(rodTab, marketTab, townTab);
        tabPane.setPrefSize(420, 575);
        tabPane.setTranslateX(15);
        tabPane.setTranslateY(78);

        shopPane.getChildren().addAll(coinsLabel, subStatsLabel, tabPane);
        FXGL.getGameScene().addUINode(shopPane);
        refreshShopUI();
    }

    @Override
    protected void onUpdate(double tpf) {
        boolean frenzyWasActive = state.isFrenzyActive();
        state.update(tpf);

        if (state.deliveredThisUpdate) {
            String message = "+$" + GameState.format(state.lastDeliveryCoins)
                + " (" + state.lastDeliveryBestCatchName + ")";
            if (state.lastDeliveryScrap > 0) {
                message += " +" + state.lastDeliveryScrap + " Scrap";
            }
            showPopup(message, 190, 115, Color.web("#FFE86E"));
        }
        if (!frenzyWasActive && state.isFrenzyActive()) {
            showPopup("TUNA FRENZY! 3x VALUE!", 185, 220, Color.web("#6EFFA0"));
        }

        updateOceanVisuals();
        refreshShopUI();
    }

    private void createOceanScene() {
        waterRect = new Rectangle(OCEAN_WIDTH, WINDOW_HEIGHT);
        skyRect = new Rectangle(OCEAN_WIDTH, SURFACE_Y, Color.web("#9BDCEB"));
        pierRect = new Rectangle(145, 16, Color.web("#734B28"));
        shackRed = new Rectangle(46, 40, Color.web("#D75546"));
        shackYellow = new Rectangle(42, 30, Color.web("#F0C850"));

        boatHull = new Rectangle(90, 26, Color.web("#965F2D"));
        boatHull.setArcWidth(12);
        boatHull.setArcHeight(12);

        fishingLine = new Line();
        fishingLine.setStrokeWidth(2.5);
        fishingLine.setStroke(Color.WHITE);
        hookCircle = new Circle(6, Color.LIGHTGRAY);

        yankRing = new Circle(35, Color.TRANSPARENT);
        yankRing.setStroke(Color.web("#5AFF91"));
        yankRing.setStrokeWidth(3);
        yankRing.setVisible(false);
        yankLabel = styledLabel(Color.web("#5AFF91"), FontWeight.BOLD, 12);
        yankLabel.setText("RELEASE!");
        yankLabel.setVisible(false);

        Rectangle frenzyBackground = new Rectangle(220, 20, Color.rgb(0, 0, 0, 0.45));
        frenzyBackground.setArcWidth(10);
        frenzyBackground.setArcHeight(10);
        frenzyBackground.setTranslateX(15);
        frenzyBackground.setTranslateY(14);

        frenzyFill = new Rectangle(0, 20, Color.web("#3CD2FF"));
        frenzyFill.setArcWidth(10);
        frenzyFill.setArcHeight(10);
        frenzyFill.setTranslateX(15);
        frenzyFill.setTranslateY(14);

        frenzyLabel = styledLabel(Color.WHITE, FontWeight.BOLD, 11);
        frenzyLabel.setTranslateX(24);
        frenzyLabel.setTranslateY(17);

        depthLabel = styledLabel(Color.WHITE, FontWeight.BOLD, 13);
        depthLabel.setTranslateX(15);
        depthLabel.setTranslateY(WINDOW_HEIGHT - 44);

        Label hintLabel = styledLabel(Color.web("#D2EBFF"), FontWeight.BOLD, 12);
        hintLabel.setText("HOLD Click: Turbo Winch (2.5x) | RELEASE in ring: Power Yank!");
        hintLabel.setTranslateX(15);
        hintLabel.setTranslateY(WINDOW_HEIGHT - 24);

        FXGL.getGameScene().addUINodes(
            waterRect, skyRect, pierRect, shackRed, shackYellow, boatHull,
            fishingLine, hookCircle, yankRing, yankLabel,
            frenzyBackground, frenzyFill, frenzyLabel, depthLabel, hintLabel
        );
    }

    private void updateOceanVisuals() {
        double hookWorldY = SURFACE_Y + state.currentDepth * PIXELS_PER_METER;
        double cameraY = Math.max(0, hookWorldY - WINDOW_HEIGHT * 0.55);
        double depthRatio = Math.min(1.0, state.currentDepth / 500.0);
        Color topColor = state.isFrenzyActive()
            ? Color.web("#FFAF2D")
            : blend(Color.web("#00AFD7"), Color.web("#08122D"), depthRatio);
        Color bottomColor = blend(Color.web("#0C508C"), Color.web("#030612"), depthRatio);
        waterRect.setFill(new LinearGradient(
            0, 0, 0, 1, true, CycleMethod.NO_CYCLE, new Stop(0, topColor), new Stop(1, bottomColor)
        ));

        double screenSurfaceY = SURFACE_Y - cameraY;
        boolean showSurface = screenSurfaceY > -60;
        skyRect.setVisible(showSurface);
        pierRect.setVisible(showSurface);
        shackRed.setVisible(showSurface);
        shackYellow.setVisible(showSurface);
        boatHull.setVisible(showSurface);

        if (showSurface) {
            skyRect.setHeight(Math.max(0, screenSurfaceY));
            pierRect.setTranslateX(0);
            pierRect.setTranslateY(screenSurfaceY - 12);
            shackRed.setTranslateX(18);
            shackRed.setTranslateY(screenSurfaceY - 52);
            shackYellow.setTranslateX(72);
            shackYellow.setTranslateY(screenSurfaceY - 42);
            boatHull.setTranslateX(BOAT_X - 45);
            boatHull.setTranslateY(screenSurfaceY - 22);
        }

        double hookScreenY = hookWorldY - cameraY;
        fishingLine.setStartX(BOAT_X);
        fishingLine.setStartY(Math.max(0, screenSurfaceY - 10));
        fishingLine.setEndX(BOAT_X);
        fishingLine.setEndY(hookScreenY);
        fishingLine.setStroke(state.holdingMouse ? Color.web("#FFA500") : Color.WHITE);
        hookCircle.setCenterX(BOAT_X);
        hookCircle.setCenterY(hookScreenY);

        if (state.phase == GameState.Phase.BITE_WINDOW) {
            double ratio = state.biteTimer / GameState.BITE_WINDOW_SECONDS;
            double radius = 14 + ratio * 56;
            yankRing.setRadius(radius);
            yankRing.setCenterX(BOAT_X);
            yankRing.setCenterY(hookScreenY);
            yankRing.setVisible(true);
            yankLabel.setTranslateX(BOAT_X - 28);
            yankLabel.setTranslateY(hookScreenY - radius - 18);
            yankLabel.setVisible(true);
        } else {
            yankRing.setVisible(false);
            yankLabel.setVisible(false);
        }

        double frenzyRatio = state.isFrenzyActive()
            ? state.frenzyTimeLeft / GameState.FRENZY_DURATION_SECONDS
            : state.frenzyCharge / 100.0;
        frenzyFill.setWidth(Math.max(0, Math.min(220, 220 * frenzyRatio)));
        frenzyFill.setFill(state.isFrenzyActive() ? Color.web("#FFBE28") : Color.web("#3CD2FF"));
        frenzyLabel.setText(state.isFrenzyActive()
            ? String.format("TUNA FRENZY! %.1fs", state.frenzyTimeLeft)
            : String.format("Tuna Frenzy: %.0f%%", state.frenzyCharge));
        depthLabel.setText(String.format("Depth: %.1fm / %.0fm", state.currentDepth, state.getMaxDepth()));
    }

    private Tab createTab(String title, Button... buttons) {
        VBox content = new VBox(8, buttons);
        content.setPadding(new Insets(12));
        Tab tab = new Tab(title, content);
        tab.setClosable(false);
        return tab;
    }

    private Label styledLabel(Color color, FontWeight weight, double size) {
        Label label = new Label();
        label.setTextFill(color);
        label.setFont(Font.font("System", weight, size));
        return label;
    }

    private Button createUpgradeButton() {
        Button button = new Button();
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(68);
        button.setFont(Font.font("System", FontWeight.BOLD, 12));
        button.setStyle("-fx-background-color: #2A3242; -fx-text-fill: white; -fx-alignment: CENTER_LEFT;");
        return button;
    }

    private void wireUpgradeActions() {
        depthBtn.setOnAction(event -> buyCoinUpgrade(state.getDepthCost(), () -> state.depthLvl++));
        sinkerBtn.setOnAction(event -> buyCoinUpgrade(state.getSinkerCost(), () -> state.sinkerLvl++));
        reelBtn.setOnAction(event -> buyCoinUpgrade(state.getReelCost(), () -> state.reelLvl++));
        hookBtn.setOnAction(event -> buyCoinUpgrade(state.getHookCost(), () -> state.hookLvl++));
        marketBtn.setOnAction(event -> buyCoinUpgrade(state.getMarketCost(), () -> state.marketLvl++));
        lureBtn.setOnAction(event -> buyCoinUpgrade(state.getLureCost(), () -> state.lureLvl++));
        yankBtn.setOnAction(event -> buyCoinUpgrade(state.getYankCost(), () -> state.yankLvl++));
        frenzyBtn.setOnAction(event -> buyCoinUpgrade(state.getFrenzyCost(), () -> state.frenzyBoostLvl++));
        crabPotBtn.setOnAction(event -> buyScrapUpgrade(state.getCrabPotCost(), () -> state.crabPotLvl++));
        autoWinchBtn.setOnAction(event -> buyScrapUpgrade(state.getAutoWinchCost(), () -> state.autoWinchLvl++));
        prestigeBtn.setOnAction(event -> state.prestigeReset());
    }

    private void buyCoinUpgrade(double cost, Runnable upgrade) {
        if (state.coins >= cost) {
            state.coins -= cost;
            upgrade.run();
        }
    }

    private void buyScrapUpgrade(int cost, Runnable upgrade) {
        if (state.scrap >= cost) {
            state.scrap -= cost;
            upgrade.run();
        }
    }

    private void refreshShopUI() {
        coinsLabel.setText("Tuna Coins: $" + GameState.format(state.coins));
        subStatsLabel.setText(String.format("Scrap: %d  |  Golden Tokens: %d (+%d%%)  |  Hooks: %d",
            state.scrap, state.goldenTokens, state.goldenTokens * 25, state.getHookCapacity()));

        updateCoinButton(depthBtn, "Reinforced Spool (+20m Depth)", state.depthLvl, state.getDepthCost());
        updateCoinButton(sinkerBtn, "Lead Sinker (+9m/s Drop)", state.sinkerLvl, state.getSinkerCost());
        updateCoinButton(reelBtn, "Turbo Reel (+8m/s Reel)", state.reelLvl, state.getReelCost());
        updateCoinButton(hookBtn, "Multi-Hook Rig (+1 Fish/Drop)", state.hookLvl, state.getHookCost());
        updateCoinButton(marketBtn, "Tuna Market (+18% Fish Price)", state.marketLvl, state.getMarketCost());
        updateCoinButton(lureBtn, "Golden Lure (+2.5% Golden Chance)", state.lureLvl, state.getLureCost());
        updateCoinButton(yankBtn, "Power Yank Tuner (+0.35x Yank)", state.yankLvl, state.getYankCost());
        updateCoinButton(frenzyBtn, "Frenzy Bell (+15% Frenzy Charge)", state.frenzyBoostLvl, state.getFrenzyCost());
        updateScrapButton(crabPotBtn, "Town Crab Pots (Passive $/3s)", state.crabPotLvl, state.getCrabPotCost());
        updateScrapButton(autoWinchBtn, "Auto-Winch (+40% Idle Speed)", state.autoWinchLvl, state.getAutoWinchCost());

        int pendingTokens = state.getPendingTokens();
        prestigeBtn.setText(String.format("Expand Tuna Town (Prestige)\nReset for +%d Golden Tokens", pendingTokens));
        prestigeBtn.setDisable(pendingTokens <= 0);
    }

    private void updateCoinButton(Button button, String title, int level, double cost) {
        button.setText(String.format("%s [Lv.%d]\nCost: $%s", title, level, GameState.format(cost)));
        button.setDisable(state.coins < cost);
    }

    private void updateScrapButton(Button button, String title, int level, int cost) {
        button.setText(String.format("%s [Lv.%d]\nCost: %d Scrap", title, level, cost));
        button.setDisable(state.scrap < cost);
    }

    private void showPopup(String text, double x, double y, Color color) {
        Label popup = styledLabel(color, FontWeight.BOLD, 15);
        popup.setText(text);
        popup.setTranslateX(x);
        popup.setTranslateY(y);
        FXGL.getGameScene().addUINode(popup);

        FadeTransition fade = new FadeTransition(Duration.seconds(0.85), popup);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        TranslateTransition lift = new TranslateTransition(Duration.seconds(0.85), popup);
        lift.setByY(-40);
        ParallelTransition animation = new ParallelTransition(fade, lift);
        animation.setOnFinished(event -> FXGL.getGameScene().removeUINode(popup));
        animation.play();
    }

    private Color blend(Color first, Color second, double amount) {
        return Color.color(
            first.getRed() + (second.getRed() - first.getRed()) * amount,
            first.getGreen() + (second.getGreen() - first.getGreen()) * amount,
            first.getBlue() + (second.getBlue() - first.getBlue()) * amount
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}
