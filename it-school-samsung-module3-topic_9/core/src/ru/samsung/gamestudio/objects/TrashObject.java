package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import ru.samsung.gamestudio.GameSettings;

import java.util.Random;

public class TrashObject extends GameObject {

    private static final int paddingHorizontal = 30;

    private int livesLeft;
    private final boolean heavy;

    public TrashObject(int width, int height, String texturePath, World world) {
        this(width, height, texturePath, world, false);
    }

    public TrashObject(int width, int height, String texturePath, World world, boolean heavy) {
        super(
                texturePath,
                width / 2 + paddingHorizontal + (new Random()).nextInt((GameSettings.SCREEN_WIDTH - 2 * paddingHorizontal - width)),
                GameSettings.SCREEN_HEIGHT + height / 2,
                width, height,
                GameSettings.TRASH_BIT,
                world
        );

        this.heavy = heavy;
        livesLeft = heavy ? 2 : 1;
        float vy = heavy ? GameSettings.TRASH_VELOCITY * 0.82f : GameSettings.TRASH_VELOCITY;
        body.setLinearVelocity(new Vector2(0, -vy));
    }

    public boolean isHeavy() {
        return heavy;
    }

    public int getScoreValue() {
        return heavy ? GameSettings.SCORE_HEAVY_TRASH : GameSettings.SCORE_NORMAL_TRASH;
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (heavy) {
            Color old = batch.getColor().cpy();
            batch.setColor(1f, 0.58f, 0.48f, 1f);
            super.draw(batch);
            batch.setColor(old);
        } else {
            super.draw(batch);
        }
    }

    public boolean isAlive() {
        return livesLeft > 0;
    }

    public boolean isInFrame() {
        return getY() + height / 2 > 0;
    }

    @Override
    public void hit() {
        livesLeft -= 1;
    }
}
