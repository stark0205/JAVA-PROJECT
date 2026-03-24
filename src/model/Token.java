package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// represents a service token given to a customer
public class Token
{
    private static int counter = 100;

    private final String id;
    private final TokenType type;
    private final ServicePurpose purpose;
    private final LocalDateTime time;
    private final String name;

    public Token(TokenType type, String name)
    {
        this(type, name, ServicePurpose.GENERAL);
    }

    public Token(TokenType type, String name, ServicePurpose purpose)
    {
        this.id      = "T-" + (++counter);
        this.type    = type;
        this.purpose = purpose;
        this.name    = name;
        this.time    = LocalDateTime.now();
    }

    public String getId()
    {
        return id;
    }

    public TokenType getType()
    {
        return type;
    }

    public ServicePurpose getPurpose()
    {
        return purpose;
    }

    public LocalDateTime getTime()
    {
        return time;
    }

    public String getName()
    {
        return name;
    }

    public String getTimeStr()
    {
        return time.format(DateTimeFormatter.ofPattern("hh:mm:ss a"));
    }

    public boolean isEmergency()
    {
        return type == TokenType.EMERGENCY;
    }

    @Override
    public String toString()
    {
        return id + " [" + type.getLabel() + "] " + purpose.getLabel() + " - " + name;
    }
}
