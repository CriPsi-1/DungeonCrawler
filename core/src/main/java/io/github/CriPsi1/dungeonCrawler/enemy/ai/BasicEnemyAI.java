package io.github.CriPsi1.dungeonCrawler.enemy.ai;
import io.github.CriPsi1.dungeonCrawler.combatmanager.CombatManager;
import io.github.CriPsi1.dungeonCrawler.entity.Entity;
import io.github.CriPsi1.dungeonCrawler.world.GameMap;

import javax.xml.stream.events.EntityReference;

public class BasicEnemyAI {
    float actionTime;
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

    public void takeTurn(Entity entity, Entity target, CombatManager combatManager,GameMap gameMap, float delta)
    {
        if (combatManager.getCurrentParticipant() != entity || !entity.isAlive() || combatManager.isCombatOver())
        {
            return;
        }
        if (entity.isMoving())
            return;
        actionTime += delta;
        if (actionTime < 0.4f)
            return;
        actionTime = 0;
        if (entity.getRemainingMovement() > 0 && !combatManager.isCombatOver())
        {
            if (tryMoveTowards(entity, target, gameMap, combatManager))
                return;
        }
        combatManager.entityAttack(entity, target, gameMap);

        if (!combatManager.isCombatOver())
        {
            combatManager.nextTurn();
            System.out.println(combatManager.getCurrentParticipant().getName() + " turn.");
        }
    }
}
