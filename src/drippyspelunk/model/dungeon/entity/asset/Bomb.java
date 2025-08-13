package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

/**
 * A Bomb object within the dungeon.
 * Currently just exists as a placeholder.
 *
 * @author Devin Arroyo
 * @version 1.1
 */
public class Bomb extends Consumable {

    public Bomb(int theX, int theY, int theWidth, int theHeight) {
        super(theX, theY, theWidth, theHeight);
    }

    @Override
    public void applyEffect(final Player thePlayer) {
    }
    @Override
    public String getName() {
        return "bomb_consumable";
    }

}