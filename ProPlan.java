import java.util.ArrayList;

public class ProPlan extends AIModel {

    // how many more teammates can still be added
    private int teamSlots;
    // names currently inside this pro team
    private ArrayList<String> teamMembers;

    public ProPlan(String modelName, double price, int parameterCount, int contextWindow, int teamSlots) {
        super(modelName, price, parameterCount, contextWindow);
        this.teamSlots = teamSlots;
        this.teamMembers = new ArrayList<String>();
    }

    public int getTeamSlots() {
        return teamSlots;
    }

    public ArrayList<String> getTeamMembers() {
        return teamMembers;
    }

    public String addTeamMember(String memberName) {
        // only add if we still have open seats
        if (teamSlots > 0) {
            teamMembers.add(memberName);
            teamSlots--;
            return "Team member '" + memberName + "' has been added successfully.\n"
                 + "Available team slots: " + teamSlots;
        } else {
            return "Error: No available team slots remaining.\n"
                 + "Please remove a team member or upgrade your plan.";
        }
    }

    public String removeTeamMember(String memberName) {
        // remove only if the exact name exists
        if (teamMembers.contains(memberName)) {
            teamMembers.remove(memberName);
            teamSlots++;
            return "Team member '" + memberName + "' has been removed successfully.\n"
                 + "Available team slots: " + teamSlots;
        } else {
            return "Error: Team member '" + memberName + "' was not found in the plan.";
        }
    }

    public String enterPrompt(String promptText, int expectedOutputTokens) {
        // same prompt quality check as personal plan
        if (promptText == null || promptText.trim().isEmpty()) {
            return "Error: Prompt text cannot be empty.";
        }

        try {
            // still validate against context window, even if pro is unlimited
            int totalTokens = calculateTotalToken(promptText, expectedOutputTokens);

            return "Prompt Submitted Successfully (Pro Plan - Unlimited)!\n"
                 + "Prompt Text: " + promptText + "\n"
                 + "Input Tokens: " + (promptText.trim().split("\\s+").length) + "\n"
                 + "Expected Output Tokens: " + expectedOutputTokens + "\n"
                 + "Total Token Usage: " + totalTokens + "\n"
                 + "Note: Pro Plan has unlimited prompts - no tokens deducted.";

        } catch (IllegalArgumentException e) {
            // invalid prompt size/output request lands here
            return "Error: " + e.getMessage();
        }
    }

    @Override
    public String display() {
        String details = "Model Name: " + getModelName() + "\n"
                       + "Price: NPR " + getPrice() + " per 1 Lakh tokens\n"
                       + "Parameter Count: " + getParameterCount() + " billion\n"
                       + "Context Window: " + getContextWindow() + " tokens\n"
                       + "Plan Type: Pro Plan\n"
                       + "Available Team Slots: " + teamSlots + "\n"
                       + "Team Members: ";
        if (teamMembers.isEmpty()) {
            details += "None";
        } else {
            details += String.join(", ", teamMembers);
        }
        return details;
    }
}
