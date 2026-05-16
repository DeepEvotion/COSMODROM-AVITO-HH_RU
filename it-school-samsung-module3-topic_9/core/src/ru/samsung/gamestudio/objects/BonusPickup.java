package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import ru.samsung.gamestudio.GameResources;

/**
 * Бонус без физики: энергетическая ячейка, ускоряет стрельбу на время.
 */
public class BonusPickup {

    private static Texture texture;

    public final float x;
    public float y;
    private final float wobblePhase;
    private float animTime;

    private boolean collected;

    public static final int SIZE = 40;
    private static final float FALL_PIXELS_PER_SEC = 220f;
    private static final float PICKUP_RADIUS = 72f;

    public BonusPickup(float x, float y) {
        this.x = x;
        this.y = y;
        this.wobblePhase = MathUtils.random(MathUtils.PI2);
        if (texture == null) {
            texture = new Texture(Gdx.files.internal(GameResources.BULLET_IMG_PATH));
        }
    }

    public void update(float delta) {
        y -= FALL_PIXELS_PER_SEC * delta;
        animTime += delta;
    }

    public boolean isOffScreen() {
        return y + SIZE / 2f < 0;
    }

    public boolean tryCollect(ShipObject ship) {
        if (collected) {
            return false;
        }
        float dx = ship.getX() - x;
        float dy = ship.getY() - y;
        if (dx * dx + dy * dy <= PICKUP_RADIUS * PICKUP_RADIUS) {
            collected = true;
            return true;
        }
        return false;
    }

    public boolean isCollected() {
        return collected;
    }

    public void draw(SpriteBatch batch) {
        if (collected) {
            return;
        }
        float wobble = MathUtils.sin(wobblePhase + animTime * 3.2f) * 6f;
        Color c = batch.getColor();
        batch.setColor(0.45f, 0.95f, 1f, 1f);
        batch.draw(texture, x - SIZE / 2f + wobble, y - SIZE / 2f, SIZE, SIZE);
        batch.setColor(c);
    }
}
