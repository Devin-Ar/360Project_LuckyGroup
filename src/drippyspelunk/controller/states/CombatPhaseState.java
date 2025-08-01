//package drippyspelunk.controller.states;
//
//import drippyspelunk.controller.input.IController;
//import drippyspelunk.view.combat.CombatGUI;
//
//import javax.swing.*;
//
///**
// * Represents the combat phase state in the game. This state is responsible for displaying
// * the combat user interface and handling logic related to the combat screen.
// *
// * @author David Norman
// * @version 1.0
// */
//public class CombatPhaseState implements IState {
//
//    // The scaling factor used to size the GUI components.
//    private final int myGuiScale;
//
//    // The combat GUI component displayed during this state.
//    private CombatGUI myCombatGUI;
//
//    /**
//     * Constructs a new CombatPhaseState with the given GUI scale.
//     *
//     * @param theGuiScale the scale factor used to size the GUI
//     */
//    public CombatPhaseState(int theGuiScale) {
//        myGuiScale = theGuiScale;
//    }
//
//    /**
//     * Initializes the combat GUI for this state. This method should be called once
//     * when the state is first created.
//     */
//    @Override
//    public void init() {
//        myCombatGUI = new CombatGUI(myGuiScale);
//        System.out.println("Combat GUI initialized.");
//    }
//
//    /**
//     * Activates the combat state. This typically occurs when the game transition to the combat screen.
//     * Triggers a repaint of the combat GUI.
//     */
//    @Override
//    public void activate() {
//        System.out.println("CombatPhaseState activated.");
//        SwingUtilities.invokeLater(() -> myCombatGUI.repaint());
//    }
//
//    /**
//     * Disposes of the state, allowing cleanup if needed. Currently only logs a message.
//     */
//    @Override
//    public void dispose() {
//        System.out.println("CombatPhaseState disposed.");
//    }
//
//    /**
//     * Updates the state. This method is called regularly by the game loop.
//     *
//     * @param currentTime the current system time in milliseconds
//     */
//    @Override
//    public void update(long currentTime) {
//        // Optional: Add combat update logic here (e.g., animations, cooldowns)
//        // System.out.println("Combat screen updating...");
//    }
//
//    /**
//     * Renders the state. Currently unused since rendering is handled by Swing.
//     *
//     * @param currentTime the current system time in milliseconds
//     */
//    @Override
//    public void render(long currentTime) {
//        // Rendering handled by Swing; no logic here for now
//    }
//
//    /**
//     * Returns the input controller for this state.
//     * Currently, returns null as combat input is handled by GUI buttons.
//     *
//     * @return the input controller, or null if none
//     */
//    @Override
//    public IController getController() {
//        return null; // No custom controller for GUI-based input
//    }
//
//    /**
//     * Returns the GUI component representing the combat screen.
//     * This component is rendered by the game framework when the state is active.
//     *
//     * @return the combat GUI component
//     */
//    @Override
//    public JComponent getSceneUI() {
//        System.out.println("CombatPhaseState.getSceneUI called, myCombatGUI = " + myCombatGUI);
//        return myCombatGUI;
//    }
//}