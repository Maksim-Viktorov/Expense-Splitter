package group19.getrich.Models;

import java.util.List;

public class ReceiptParseResult {
    private String expenseName;
    private double total;
    private String currency;
    private static class Item{
        private String name;
        private int quantity;
        private double unitPrice;
        private double itemTotal;

        public String getName(){
            return name;
        }
        public void setName(String name){
            this.name = name;
        }

        public int getQuantity(){
            return quantity;
        }

        public void setQuantity(int quantity){
            this.quantity = quantity;
        }

        public double getUnitPrice(){
            return unitPrice;
        }

        public void setUnitPrice(double unitPrice){
            this.unitPrice = unitPrice;
        }

        public double getItemTotal(){
            return itemTotal;
        }

        public void setItemTotal(double itemTotal){
            this.itemTotal = itemTotal;
        }
    }

    public String getExpenseName(){
        return expenseName;
    }

    public void setExpenseName(String expenseName){
        this.expenseName = expenseName;
    }

    public double getTotal(){
        return total;
    }

    public void setTotal(double total){
        this.total = total;
    }

    public String getCurrency(){
        return currency;
    }

    public void setCurrency(String currency){
        this.currency = currency;
    }

    private List<Item> items;

    public List<Item> getItems(){
        return items;
    }

    public void setItems(List<Item> items){
        this.items = items;
    }
}
