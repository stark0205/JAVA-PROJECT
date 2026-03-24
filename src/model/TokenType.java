package model;

// enum for token type
public enum TokenType
{
    REGULAR("Regular"),
    EMERGENCY("Emergency");

    private final String label;

    TokenType(String label)
    {
        this.label = label;
    }

    public String getLabel()
    {
        return label;
    }
}
