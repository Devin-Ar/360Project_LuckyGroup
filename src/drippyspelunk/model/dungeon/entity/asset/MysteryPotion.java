package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

import java.util.Random;

/**
 * A potion that applies a random effect, which can be beneficial or harmful.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class MysteryPotion extends Potion {
    private static final Random RANDOM = new Random();

    public MysteryPotion(int theX, int theY, int theWidth, int theHeight) {
        super(theX, theY, theWidth, theHeight, "A potion with a random, unknown effect.");
    }

    @Override
    public void applyEffect(Player target) {
        int effectChoice = RANDOM.nextInt(5);
        switch (effectChoice) {
            case 0 -> {
                System.out.println("Mystery Potion: Healing");
                new HealthPotion(0, 0, 0, 0, 50).applyEffect(target);
            }
            case 1 -> {
                System.out.println("Mystery Potion: Poison");
                new PoisonPotion(0, 0, 0, 0, 25).applyEffect(target);
            }
            case 2 -> {
                System.out.println("Mystery Potion: Speed Boost");
                new SpeedPotion(0, 0, 0, 0, 60, 1.5).applyEffect(target);
            }
            case 3 -> {
                System.out.println("Mystery Potion: Slowness");
                target.setSlowed(true, 60);
            }
            case 4 -> {
                System.out.println("Mystery Potion: Instant Death... Don't eat stuff off the floor");
                target.takeDamage(target.getHealth());
            }
        }
    }
}