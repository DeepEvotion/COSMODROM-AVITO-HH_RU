package ru.samsung.gamestudio.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import ru.samsung.gamestudio.*;
import ru.samsung.gamestudio.components.*;
import ru.samsung.gamestudio.managers.ContactManager;
import ru.samsung.gamestudio.objects.BonusPickup;
import ru.samsung.gamestudio.objects.BulletObject;
import ru.samsung.gamestudio.objects.ShipObject;
import ru.samsung.gamestudio.objects.TrashObject;

import java.util.ArrayList;
import java.util.Iterator;

public class GameScreen extends ScreenAdapter {

    MyGdxGame myGdxGame;
    GameSession gameSession;
    ShipObject shipObject;

    ArrayList<TrashObject> trashArray;
    ArrayList<BulletObject> bulletArray;
    ArrayList<BonusPickup> bonusPickups;

    ContactManager contactManager;

    int score;
    float cameraShakeTime;

    // PLAY state UI
    MovingBackgroundView backgroundView;
    ImageView topBlackoutView;
    LiveView liveView;
    TextView scoreTextView;
    ButtonView pauseButton;

    // PAUSED state UI
    ImageView fullBlackoutView;
    TextView pauseTextView;
    ButtonView homeButton;
    ButtonView continueButton;

    public GameScreen(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;
        gameSession = new GameSession();

        contactManager = new ContactManager(myGdxGame.world);

        trashArray = new ArrayList<>();
        bulletArray = new ArrayList<>();
        bonusPickups = new ArrayList<>();

        shipObject = new ShipObject(
                GameSettings.SCREEN_WIDTH / 2, 150,
                GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT,
                GameResources.SHIP_IMG_PATH,
                myGdxGame.world
        );


        backgroundView = new MovingBackgroundView(GameResources.BACKGROUND_IMG_PATH);
        topBlackoutView = new ImageView(0, 1180, GameResources.BLACKOUT_TOP_IMG_PATH);
        liveView = new LiveView(305, 1215);
        scoreTextView = new TextView(myGdxGame.commonWhiteFont, 50, 1215);
        pauseButton = new ButtonView(
                605, 1200,
                46, 54,
                GameResources.PAUSE_IMG_PATH
        );

        fullBlackoutView = new ImageView(0, 0, GameResources.BLACKOUT_FULL_IMG_PATH);
        pauseTextView = new TextView(myGdxGame.largeWhiteFont, 282, 842, "Pause");
        homeButton = new ButtonView(
                138, 695,
                200, 70,
                myGdxGame.commonBlackFont,
                GameResources.BUTTON_SHORT_BG_IMG_PATH,
                "Home"
        );
        continueButton = new ButtonView(
                393, 695,
                200, 70,
                myGdxGame.commonBlackFont,
                GameResources.BUTTON_SHORT_BG_IMG_PATH,
                "Continue"
        );

    }

    @Override
    public void show() {
        restartGame();
    }

    @Override
    public void render(float delta) {

        handleInput();

        if (gameSession.state == GameState.PLAYING) {
            int shipLivesBeforeStep = shipObject.getLiveLeft();

            if (gameSession.shouldSpawnTrash()) {
                boolean heavy = MathUtils.random() < 0.24f;
                TrashObject trashObject = new TrashObject(
                        GameSettings.TRASH_WIDTH, GameSettings.TRASH_HEIGHT,
                        GameResources.TRASH_IMG_PATH,
                        myGdxGame.world,
                        heavy
                );
                trashArray.add(trashObject);

                if (bonusPickups.size() < 2 && MathUtils.random() < 0.1f) {
                    int pad = 50;
                    float px = pad + MathUtils.random(GameSettings.SCREEN_WIDTH - 2 * pad);
                    bonusPickups.add(new BonusPickup(px, GameSettings.SCREEN_HEIGHT + 50));
                }
            }

            if (shipObject.needToShoot()) {
                BulletObject laserBullet = new BulletObject(
                        shipObject.getX(), shipObject.getY() + shipObject.height / 2,
                        GameSettings.BULLET_WIDTH, GameSettings.BULLET_HEIGHT,
                        GameResources.BULLET_IMG_PATH,
                        myGdxGame.world
                );
                bulletArray.add(laserBullet);
                if (myGdxGame.audioManager.isSoundOn) myGdxGame.audioManager.shootSound.play();
            }

            if (!shipObject.isAlive()) {
                System.out.println("Game over!");
            }

            updateTrash();
            updateBullets();
            myGdxGame.stepWorld();

            if (shipObject.getLiveLeft() < shipLivesBeforeStep) {
                cameraShakeTime = 0.34f;
            }

            updateBonusPickups(delta);
            updateCameraShake(delta);

            int scrollBoost = (int) (gameSession.getElapsedPlayingTimeMs() / 38000L);
            backgroundView.setScrollSpeed(2 + scrollBoost);
            backgroundView.move();
            scoreTextView.setText("Score: " + score);
            liveView.setLeftLives(shipObject.getLiveLeft());
        }

        draw();
    }

    private void handleInput() {
        if (Gdx.input.isTouched()) {
            myGdxGame.touch = myGdxGame.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));

            switch (gameSession.state) {
                case PLAYING:
                    if (pauseButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        gameSession.pauseGame();
                    }
                    shipObject.move(myGdxGame.touch);
                    break;

                case PAUSED:
                    if (continueButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        gameSession.resumeGame();
                    }
                    if (homeButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        myGdxGame.setScreen(myGdxGame.menuScreen);
                    }
                    break;
            }

        }
    }

    private void draw() {

        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        ScreenUtils.clear(Color.CLEAR);

        myGdxGame.batch.begin();
        backgroundView.draw(myGdxGame.batch);
        for (TrashObject trash : trashArray) trash.draw(myGdxGame.batch);
        for (BonusPickup pickup : bonusPickups) pickup.draw(myGdxGame.batch);
        shipObject.draw(myGdxGame.batch);
        for (BulletObject bullet : bulletArray) bullet.draw(myGdxGame.batch);
        topBlackoutView.draw(myGdxGame.batch);
        scoreTextView.draw(myGdxGame.batch);
        liveView.draw(myGdxGame.batch);
        pauseButton.draw(myGdxGame.batch);

        if (gameSession.state == GameState.PAUSED) {
            fullBlackoutView.draw(myGdxGame.batch);
            pauseTextView.draw(myGdxGame.batch);
            homeButton.draw(myGdxGame.batch);
            continueButton.draw(myGdxGame.batch);
        }

        myGdxGame.batch.end();

    }

    private void updateTrash() {
        for (int i = 0; i < trashArray.size(); i++) {
            TrashObject t = trashArray.get(i);
            boolean hasToBeDestroyed = !t.isAlive() || !t.isInFrame();

            if (hasToBeDestroyed) {
                if (!t.isAlive()) {
                    if (myGdxGame.audioManager.isSoundOn) {
                        myGdxGame.audioManager.explosionSound.play(0.2f);
                    }
                    score += t.getScoreValue();
                }
                myGdxGame.world.destroyBody(t.body);
                trashArray.remove(i--);
            }
        }
    }

    private void updateBonusPickups(float delta) {
        Iterator<BonusPickup> it = bonusPickups.iterator();
        while (it.hasNext()) {
            BonusPickup p = it.next();
            p.update(delta);
            if (p.tryCollect(shipObject)) {
                score += GameSettings.SCORE_ENERGY_PICKUP;
                shipObject.activateRapidFire(GameSettings.RAPID_FIRE_DURATION_MS);
                if (myGdxGame.audioManager.isSoundOn) {
                    myGdxGame.audioManager.shootSound.play(0.32f);
                }
                it.remove();
            } else if (p.isOffScreen()) {
                it.remove();
            }
        }
    }

    private void updateCameraShake(float delta) {
        if (cameraShakeTime > 0f) {
            cameraShakeTime -= delta;
            float magnitude = 11f * MathUtils.clamp(cameraShakeTime / 0.34f, 0f, 1f);
            float ox = (MathUtils.random() - 0.5f) * 2f * magnitude;
            float oy = (MathUtils.random() - 0.5f) * 2f * magnitude;
            myGdxGame.camera.position.set(
                    GameSettings.SCREEN_WIDTH / 2f + ox,
                    GameSettings.SCREEN_HEIGHT / 2f + oy,
                    0f
            );
        } else {
            cameraShakeTime = 0f;
            myGdxGame.camera.position.set(
                    GameSettings.SCREEN_WIDTH / 2f,
                    GameSettings.SCREEN_HEIGHT / 2f,
                    0f
            );
        }
    }

    private void updateBullets() {
        for (int i = 0; i < bulletArray.size(); i++) {
            if (bulletArray.get(i).hasToBeDestroyed()) {
                myGdxGame.world.destroyBody(bulletArray.get(i).body);
                bulletArray.remove(i--);
            }
        }
    }

    private void restartGame() {

        for (int i = 0; i < trashArray.size(); i++) {
            myGdxGame.world.destroyBody(trashArray.get(i).body);
            trashArray.remove(i--);
        }

        if (shipObject != null) {
            myGdxGame.world.destroyBody(shipObject.body);
        }

        shipObject = new ShipObject(
                GameSettings.SCREEN_WIDTH / 2, 150,
                GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT,
                GameResources.SHIP_IMG_PATH,
                myGdxGame.world
        );

        bulletArray.clear();
        bonusPickups.clear();
        score = 0;
        cameraShakeTime = 0f;
        myGdxGame.camera.position.set(
                GameSettings.SCREEN_WIDTH / 2f,
                GameSettings.SCREEN_HEIGHT / 2f,
                0f
        );
        backgroundView.setScrollSpeed(2);
        gameSession.startGame();
    }

}
