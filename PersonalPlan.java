public class PersonalPlan extends AIModel {

    // monthly token balance for personal users
    private int availableTokens;

    public PersonalPlan(String modelName, double price, int parameterCount,
                        int contextWindow, int availableTokens) {
        super(modelName, price, parameterCount, contextWindow);
        this.availableTokens = availableTokens;
    }

    public int getAvailableTokens() {
        return availableTokens;
    }

    public String purchaseTokens(int additionalTokens) {
        // keep this strict so balance never changes with invalid values
        if (additionalTokens <= 0) {
            return "Error: You must enter a positive value to purchase tokens. "
                 + "Consider upgrading to Pro Plan for unlimited access.";
        }
        availableTokens += additionalTokens;
        return additionalTokens + " tokens have been added to your quota.\n"
             + "Available Tokens: " + availableTokens;
    }

    public String enterPrompt(String promptText, int expectedOutputTokens) {
        // simple user-side check before token math
        if (promptText == null || promptText.trim().isEmpty()) {
            return "Error: Prompt text cannot be empty.";
        }

        try {
            // this call does two big jobs for us:
            // 1) estimates total tokens (input + expected output)
            // 2) blocks prompts that are bigger than context window
            int totalTokens = calculateTotalToken(promptText, expectedOutputTokens);

            // personal plans are quota based, so we must have enough balance first
            if (availableTokens < totalTokens) {
                return "Error: Insufficient tokens. Available: " + availableTokens 
                     + ", Required: " + totalTokens 
                     + ". Please purchase more tokens or upgrade to Pro Plan.";
            }

            // deduct only after all checks pass
            availableTokens -= totalTokens;

            return "Prompt Submitted Successfully!\n"
                 + "Prompt Text: " + promptText + "\n"
                 + "Input Tokens: " + (promptText.trim().split("\\s+").length) + "\n"
                 + "Expected Output Tokens: " + expectedOutputTokens + "\n"
                 + "Total Token Usage: " + totalTokens + "\n"
                 + "Remaining Available Tokens: " + availableTokens;

        } catch (IllegalArgumentException e) {
            // turns thrown validation errors into a readable message for GUI
            return "Error: " + e.getMessage();
        }
    }

    @Override
    public String display() {
        return "Model Name: " + getModelName() + "\n"
             + "Price: NPR " + getPrice() + " per 1 Lakh tokens\n"
             + "Parameter Count: " + getParameterCount() + " billion\n"
             + "Context Window: " + getContextWindow() + " tokens\n"
             + "Plan Type: Personal Plan\n"
             + "Available Tokens: " + availableTokens;
    }
}
