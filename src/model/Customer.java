package model;

// simple class to represent a customer
public class Customer
{
    private String name;
    private String phone;

    public Customer()
    {
        this.name  = "Walk-in";
        this.phone = "N/A";
    }

    public Customer(String name)
    {
        this.name  = name;
        this.phone = "N/A";
    }

    public Customer(String name, String phone)
    {
        this.name  = name;
        this.phone = phone;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getPhone()
    {
        return phone;
    }

    public void setPhone(String phone)
    {
        this.phone = phone;
    }

    @Override
    public String toString()
    {
        return name + " (" + phone + ")";
    }
}
