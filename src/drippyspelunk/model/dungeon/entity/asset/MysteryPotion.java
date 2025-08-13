package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

import java.util.Random;

/**
 * A potion that applies a random effect, which can be beneficial or harmful.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @author Mark Malyshev
 * @version 1.2
 */
public class MysteryPotion extends Potion {
    private static final Random myRandom = new Random();

    public MysteryPotion(int theX, int theY, int theWidth, int theHeight) {
        super(theX, theY, theWidth, theHeight, "A potion with a random, unknown effect.");
    }

    @Override
    public String getName() {
        return "mystery_potion";
    }

    @Override
    public void applyEffect(Player theTarget) {
        int effectChoice = myRandom.nextInt(7);
        switch (effectChoice) {
            case 0 -> {
                System.out.println("Mystery Potion: Healing");
                new HealthPotion(0, 0, 0, 0, 50).applyEffect(theTarget);
            }
            case 1 -> {
                System.out.println("Mystery Potion: Poison");
                new PoisonPotion(0, 0, 0, 0, 25).applyEffect(theTarget);
            }
            case 2 -> {
                System.out.println("Mystery Potion: Speed Boost");
                new SpeedPotion(0, 0, 0, 0, 60, 1.5).applyEffect(theTarget);
            }
            case 3 -> {
                System.out.println("Mystery Potion: Slowness");
                theTarget.setSlowed(true, 60);
            }
            case 4 -> {
                System.out.println("Mystery Potion: Instant Death... Don't eat stuff off the floor");
                theTarget.takeDamage(theTarget.getHealth());
            }
            case 5 -> {
                System.out.println("Mystery Potion: Vision Boost");
                new VisionPotion(0, 0, 0, 0, 60, 1.5).applyEffect(theTarget);
            }
            case 6 -> {
                System.out.println("Mystery Potion: Blindness");
                theTarget.setBlinded(true, 60);
            }
        }
    }
}