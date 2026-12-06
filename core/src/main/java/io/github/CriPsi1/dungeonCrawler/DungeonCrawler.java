// for start: .\gradlew.bat lwjgl3:run
package io.github.CriPsi1.dungeonCrawler;
import com.badlogic.gdx.Input;
import io.github.CriPsi1.dungeonCrawler.combatmanager.CombatManager;
import io.github.CriPsi1.dungeonCrawler.enemy.ai.BasicEnemyAI;
import io.github.CriPsi1.dungeonCrawler.entity.Entity;
import io.github.CriPsi1.dungeonCrawler.player.Player;
import io.github.CriPsi1.dungeonCrawler.world.GameMap;
import io.github.CriPsi1.dungeonCrawler.enemy.Enemy;
import io.github.CriPsi1.dungeonCrawler.render.GameRenderer;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;

import java.util.ArrayList;
import java.util.List;

public class DungeonCrawler extends ApplicationAdapter {
    private Player player;
    private GameMap gameMap;
    private GameState gameState = GameState.EXPLORATION;
    private List<Enemy> enemies;
    private CombatManager combatManager;
    private BasicEnemyAI basicEnemyAI;
    private Enemy selectedTarget;
    private GameRenderer gameRenderer;

    int[][] matrix = new int[5][8];
    int tileSize = 48;

    @Override
    public void create() {
        player = new Player("Player", 128f,128f,32f, 120, 20, 6, 3, 12, 6);
        gameMap = new GameMap(matrix, tileSize);
        combatManager = new CombatManager();
        basicEnemyAI = new BasicEnemyAI();
        enemies = new ArrayList<>();
        enemies.add(new Enemy("Goblin",96f,96f,16f,10,4,3,10,4));
        enemies.add(new Enemy("Hobgoblin",250f, 100f, 20f, 12, 4, 4, 12, 3));
        gameRenderer = new GameRenderer();
    }

    @Override
    public void render() {
        //take player update speed
        float delta = Gdx.graphics.getDeltaTime();

        // check if the player has in exploration or combat mod
        if (gameState == GameState.EXPLORATION) {
            player.explorationUpdate(delta, gameMap);
            List<Entity> participants = new ArrayList<>();
            participants.add(player);
            for (Enemy enemy : enemies)
            {
                participants.add(enemy);
            }
            if(participants.size() > 1)
            {
                gameState = GameState.COMBAT;
                combatManager.startCombat(participants);
                selectedTarget = null;
                for (Entity participant: participants)
                {
                    if(participant instanceof Enemy && participant.isAlive())
                    {
                        selectedTarget = (Enemy) participant;
                        break;
                    }
                }
            }
        }
        // COMBAT BLOCK
        if (gameState == GameState.COMBAT)
        {

            player.handleCombatInput(combatManager, gameMap);
            // player attack enemy
            if (Gdx.input.isKeyJustPressed(Input.Keys.F) && combatManager.getCurrentParticipant() == player && selectedTarget != null && selectedTarget.isAlive())
            {
                if (combatManager.entityAttack(player, selectedTarget, gameMap))
                {System.out.println(selectedTarget.getName() + " hp: " + selectedTarget.getCurrentHp());}
            }

            if (selectedTarget == null || !selectedTarget.isAlive())
            {
                selectedTarget = combatManager.getNextTarget(selectedTarget);
            }

            // target other enemy
            if (Gdx.input.isKeyJustPressed(Input.Keys.TAB))
                selectedTarget = combatManager.getNextTarget(selectedTarget);

            // skip turn
            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && combatManager.getCurrentParticipant() == player &&
                !combatManager.isCombatOver() && !player.isMoving())
            {
                combatManager.nextTurn();
                System.out.println(combatManager.getCurrentParticipant().getName() + " turn");
            }

            // start enemy turn
            if (combatManager.getCurrentParticipant() instanceof Enemy && !combatManager.isCombatOver())
            {
                basicEnemyAI.takeTurn(combatManager.getCurrentParticipant() ,player, combatManager, gameMap, delta);
            }

            // check if player is alive and swap gamestate to exploration mode
            if (combatManager.isCombatOver()) {
                if (player.isAlive())
                {
                    gameState = GameState.EXPLORATION;
                }
                else
                {
                    gameState = GameState.GAME_OVER;
                }
            }
        }
        player.updateVisualPosition(delta);
        for (Enemy enemy : enemies)
        {
            enemy.updateVisualPosition(delta);
        }
        gameRenderer.render(gameMap,player,enemies,selectedTarget,gameState);
    }

    @Override
    public void dispose() {
        gameRenderer.dispose();
    }
}
