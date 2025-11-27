package group19.getrich.Models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ReceiptParseResult {

    @JsonProperty("expense_name")
    private String expenseName;

    @JsonProperty("total")
    private double total;

    @JsonProperty("currency")
    private String currency;

    @JsonProperty("line_items")
    private List<LineItem> items;

    public static class LineItem{
        @JsonProperty("name")
        private String name;

        @JsonProperty("unit_price")
        private double unitPrice;

        @JsonProperty("line_total")
        private double itemTotal;

        public String getName(){
            return name;
        }
        public void setName(String name){
            this.name = name;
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


    public List<LineItem> getItems(){
        return items;
    }

    public void setItems(List<LineItem> items){
        this.items = items;
    }
}
