package model;

// enum for service purpose / department
public enum ServicePurpose
{
    BANKING("Banking"),
    HOSPITAL("Hospital"),
    GOVERNMENT("Government Office"),
    INSURANCE("Insurance"),
    TELECOM("Telecom"),
    GENERAL("General");

    private final String label;

    ServicePurpose(String label)
    {
        this.label = label;
    }

    public String getLabel()
    {
        return label;
    }
}
