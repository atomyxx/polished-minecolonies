package dev.afana.minecoloniesbeauty.recipes;

/** A drop never guesses between recipes or auto-applies a recipe rejected by its transfer handler. */
public final class TeachingDecision {
    public enum Action { NO_RECIPE, TRANSFER, CHOOSE }
    public static Action decide(int recipeCount, boolean singleRecipeCanTransfer, boolean forceChoice) {
        if (recipeCount <= 0) return Action.NO_RECIPE;
        if (recipeCount == 1 && singleRecipeCanTransfer && !forceChoice) return Action.TRANSFER;
        return Action.CHOOSE;
    }
    private TeachingDecision() { }
}
