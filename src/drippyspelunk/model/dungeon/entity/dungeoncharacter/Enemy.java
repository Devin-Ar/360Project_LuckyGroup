    package drippyspelunk.model.dungeon.entity.dungeoncharacter;

    import drippyspelunk.model.dungeon.entity.GameObject;

    /**
     * Dungeon Enemies object.
     *
     * @author Devin Arroyo
     * @version 1.0
     */
    public class Enemy extends GameObject {

        private final String myName;

        public Enemy(int theX, int theY, int theWidth, int theHeight, String theName) {
            super(theX, theY, theWidth, theHeight);

            myName = theName;
        }

        public String getName() {
            return myName;
        }


        @Override
        public void update() {

        }
    }