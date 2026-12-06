package io.github.CriPsi1.dungeonCrawler.combatmanager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import io.github.CriPsi1.dungeonCrawler.enemy.Enemy;
import io.github.CriPsi1.dungeonCrawler.entity.Entity;
import io.github.CriPsi1.dungeonCrawler.player.Player;
import io.github.CriPsi1.dungeonCrawler.world.GameMap;

import java.util.List;
import java.util.ArrayList;

public class CombatManager {
    private List<Entity> participants = new ArrayList<>();
    private int currentTurnIndex;
    // create list for fight
    public void startCombat(List<Entity> participants)
    {
        this.participants = new ArrayList<>(participants);
        currentTurnIndex = 0;
    }


    // get current turn participant
    public Entity getCurrentParticipant()
    {
        return participants.get(currentTurnIndex);
    }

    // next turn of fight
    public void nextTurn()
    {
        if (isCombatOver())
            return;
        do {
            currentTurnIndex+=1;
            if (currentTurnIndex == participants.size()) // restore to first entity if last finished his turn
            {
                currentTurnIndex = 0;
            }
        }
        while (!getCurrentParticipant().isAlive());

        getCurrentParticipant().recoverPoints(); //recover action points for current turn
        getCurrentParticipant().restoreMovement(); //recover all movement point for current turn
        System.out.println("Current points: " + getCurrentParticipant().getCurrentPoints()); // get information in terminal
        System.out.println("Current movement: " + getCurrentParticipant().getRemainingMovement());
        System.out.println();
    }

    // attack function
    public boolean entityAttack (Entity attacker, Entity target, GameMap gameMap)
    {
        if (attacker.isMoving()) // check if entity moving
            return false;
        int cost = 2; // cost of basic attack
        int attackRange = Math.abs(gameMap.getRowAt(target.getCenterY()) - gameMap.getRowAt(attacker.getCenterY())) +
            Math.abs(gameMap.getColumnAt(target.getCenterX()) - gameMap.getColumnAt(attacker.getCenterX()));
        if (!target.isAlive() || !attacker.isAlive() || attacker != getCurrentParticipant() || attacker == target || attackRange != 1)
        {
            return false; //check if is possibility to attack entity
        }
        if (!attacker.tryToSpendActionPoints(cost))
        {
            System.out.println("Not enough points");
            return false;
        }
        int attack = Dice.roll(20)+attacker.getAttackBonus(); // random attack
        if (attack < target.getDefense())
        {
            System.out.println("Enemy dodge attack");
            System.out.println();
            return true;
        }
        int dmg = Dice.roll(6); // random dmg
        target.takeDmg(dmg);
        System.out.println("Target take " + dmg + " damage");
        System.out.println();
        return true;
    }


    // check if the combat has over
    public boolean isCombatOver(){
        boolean hasAlivePlayers = false;
        boolean hasAliveEnemy = false;

        for (int i = 0; i < participants.size(); i++)
        {
            if (!participants.get(i).isAlive())
            {
                continue;
            }
            if (participants.get(i) instanceof Player)
            {
                hasAlivePlayers = true;
            }
            else if (participants.get(i) instanceof Enemy)
            {
                hasAliveEnemy = true;
            }
        }
        return !hasAliveEnemy || !hasAlivePlayers;
    }

    // check if cell for movement is occupied
    public boolean isCellOccupied(int row, int column, Entity movingEntity, GameMap gameMap)
    {
        for (int i = 0; i < participants.size(); i++)
        {
            if (participants.get(i) == movingEntity || !participants.get(i).isAlive())
            {
                continue;
            }
            if (gameMap.getColumnAt(participants.get(i).getCenterX()) == column &&
                gameMap.getRowAt(participants.get(i).getCenterY()) == row)
            {
                return true;
            }
        }
        return false;
    }

    public boolean tryMove (Entity entity, int row, int column, GameMap gameMap)
    {
        if (!entity.isAlive() || entity != getCurrentParticipant() || isCombatOver())
        {
            return false;
        }
        int currentColumn = gameMap.getColumnAt(entity.getCenterX());
        int currentRow = gameMap.getRowAt(entity.getCenterY());

        if (Math.abs(row - currentRow)+Math.abs(column - currentColumn) != 1 || gameMap.isWall(row, column) || isCellOccupied(row, column, entity, gameMap))
        {
            return false;
        }
        if (!entity.tryToSpendMovement(1))
        {
            return false;
        }
        entity.placeAtCell(row, column, gameMap.getTileSize());
        return true;
    }

    public Enemy getNextTarget(Enemy selectedTarget)
    {
        List<Enemy> target = new ArrayList<>();

        for (Entity targets : participants)
        {
            if (targets instanceof Enemy && targets.isAlive())
            {
                target.add((Enemy) targets);
            }
        }
        if (target.isEmpty())
            return null;
        int currentTarget = target.indexOf(selectedTarget);
        int nextIndex = (currentTarget + 1) % target.size();
        return target.get(nextIndex);
    }
}
