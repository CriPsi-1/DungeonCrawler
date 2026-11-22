package io.github.CriPsi1.dungeonCrawler.enemy.ai;
import io.github.CriPsi1.dungeonCrawler.combatmanager.CombatManager;
import io.github.CriPsi1.dungeonCrawler.entity.Entity;
import io.github.CriPsi1.dungeonCrawler.world.GameMap;

public class BasicEnemyAI {

    // entity move to player
    public boolean tryMoveTowards(Entity mover, Entity target, GameMap gameMap, CombatManager combatManager)
    {
        int moverRow = gameMap.getRowAt(mover.getCenterY());
        int moverColumn = gameMap.getColumnAt(mover.getCenterX());
        int targetRow = gameMap.getRowAt(target.getCenterY());
        int targetColumn = gameMap.getColumnAt(target.getCenterX());

        int distance = Math.abs(targetRow - moverRow) + Math.abs(targetColumn - moverColumn);
        if (distance <= 1)
        {
            return false;
        }

        if (targetRow > moverRow)
        {
            if (combatManager.tryMove(mover, moverRow + 1, moverColumn, gameMap))
                return true;
        }
        else if (targetRow < moverRow)
        {
            if (combatManager.tryMove(mover, moverRow - 1, moverColumn, gameMap))
                return true;
        }


        if (targetColumn > moverColumn)
        {
            if (combatManager.tryMove(mover, moverRow, moverColumn + 1, gameMap))
                return true;
        }
        else if (targetColumn < moverColumn)
        {
            if (combatManager.tryMove(mover, moverRow, moverColumn - 1, gameMap))
                return true;
        }
        return false;
    }
}
