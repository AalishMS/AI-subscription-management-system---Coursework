public abstract class AIModel implements java.io.Serializable {

    // basic details every plan shares
    private String modelName;
    private double price;
    private int parameterCount;
    private int contextWindow;

    public AIModel(String modelName, double price, int parameterCount, int contextWindow) {
        this.modelName = modelName;
        this.price = price;
        this.parameterCount = parameterCount;
        this.contextWindow = contextWindow;
    }

    public String getModelName() {
        return modelName;
    }

    public double getPrice() {
        return price;
    }

    public int getParameterCount() {
        return parameterCount;
    }

    public int getContextWindow() {
        return contextWindow;
    }

    public int calculateTotalToken(String promptText, int expectedOutputTokens) {
        // keep bad output values out early, so later logic stays clean
        if (expectedOutputTokens <= 0) {
            throw new IllegalArgumentException("Expected output tokens must be greater than 0.");
        }

        // split by any spaces/tabs/new lines to get rough input token count
        String[] words = promptText.trim().split("\\s+");
        int inputTokens = words.length;
        int totalTokens = inputTokens + expectedOutputTokens;

        // important guard:
        // if total goes above the model context window, the prompt should not be accepted.
        // throwing here lets PersonalPlan/ProPlan decide how to show this nicely to users.
        if (totalTokens > contextWindow) {
            throw new IllegalArgumentException("Total tokens (" + totalTokens + ") exceeds context window limit (" + contextWindow + ")");
        }

        return totalTokens;
    }

public abstract String display();
}
