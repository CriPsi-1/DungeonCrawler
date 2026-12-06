package io.github.CriPsi1.dungeonCrawler.render;

import com.badlogic.gdx.utils.ScreenUtils;
import io.github.CriPsi1.dungeonCrawler.world.GameMap;
import io.github.CriPsi1.dungeonCrawler.player.Player;
import io.github.CriPsi1.dungeonCrawler.enemy.Enemy;
import io.github.CriPsi1.dungeonCrawler.GameState;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.List;


public class GameRenderer {
    private ShapeRenderer shapeRenderer;
    public GameRenderer ()
    {
        this.shapeRenderer = new ShapeRenderer();
    }

    public void render(GameMap gameMap, Player player, List<Enemy> enemies, Enemy selectedTarget, GameState gameState) {
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        // create the map and tiles
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < gameMap.getRows(); i++)
        {
            for (int j = 0; j < gameMap.getColumns(); j++)
            {
                int temp = gameMap.getTile(i,j);
                if (temp == 1)
                {
                    shapeRenderer.setColor(0.5f,0.5f,0.5f,1);
                }
                else {
                    shapeRenderer.setColor(0f,0f,0f,1f);
                }
                float x = j * gameMap.getTileSize();
                float y = i * gameMap.getTileSize();
                shapeRenderer.rect(x,y,gameMap.getTileSize(), gameMap.getTileSize());
            }
        }
        // player render
        if (player.isAlive()){
            shapeRenderer.setColor(1f, 0f, 0f, 1f);
            shapeRenderer.rect(player.getVisualX(), player.getVisualY(), player.getSize(), player.getSize());}
        for (Enemy enemy: enemies)
        {
            // enemy render
            if (enemy.isAlive()){
                shapeRenderer.setColor(0f,0f,1f,1f);
                shapeRenderer.rect(enemy.getVisualX(), enemy.getVisualY(), enemy.getSize(), enemy.getSize());
            }
        }
        shapeRenderer.end();

        if (gameState == GameState.COMBAT)
        {
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            for (int i = 0; i < gameMap.getRows(); i++)
            {
                for (int j = 0; j < gameMap.getColumns(); j++)
                {
                    int temp = gameMap.getTile(i,j);
                    if (temp == 0)
                    {
                        shapeRenderer.setColor(0.73f,0.73f,0.73f,1);
                        float x = j * gameMap.getTileSize();
                        float y = i * gameMap.getTileSize();
                        shapeRenderer.rect(x,y,gameMap.getTileSize(), gameMap.getTileSize());
                    }
                }
            }
            if (selectedTarget != null && selectedTarget.isAlive()) // create border for target
            {
                shapeRenderer.setColor(1,1,0,1);
                shapeRenderer.rect(selectedTarget.getVisualX(), selectedTarget.getVisualY(), selectedTarget.getSize(), selectedTarget.getSize());
            }
            shapeRenderer.end();
        }
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}
