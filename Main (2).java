/******************************************************************************

                            Online Java Compiler.
                Code, Compile, Run and Debug java program online.
Write your code in this editor and press "Run" button to execute it.

*******************************************************************************/
import java.util.Scanner;
import java.util.Queue;
import java.util.ArrayDeque;
import java.util.HashMap;

class PriceLevel {
    Queue<Order> orders = new ArrayDeque<>();
}

class Company {
    String name;
    String symbol;

    PriceLevel[] buyOrders = new PriceLevel[1000];
    PriceLevel[] sellOrders = new PriceLevel[1000];
    
    int uniqueBuyOrderCount=0;
    int uniqueSellOrderCount=0;

    int highestBid = -1;
    int lowestAsk = Integer.MAX_VALUE;
}

class Order {
    int id;
    int price;
    int quantity;
    boolean isBuying;
    String companyKey; 
}

enum Menu {
    ADD_ORDER,
    ADD_COMPANY,
    REMOVE,
    DISPLAY,
    MATCH,
    EXIT,
}

public class Main
{
    static Scanner input = new Scanner(System.in);
    static final int MAX_PEOPLE = 1000;
    static HashMap<String, Company> companies = new HashMap<>();
    
    public static void addCompany() {
        Company company = new Company();
        
        System.out.println("Please enter a 4 character company abbreviation/symbol:");
        
        while(true){
            company.symbol = input.next().toUpperCase();
            if (company.symbol.length()==4)
            {
                if (companies.containsKey(company.symbol))
                    {
                        System.out.println("Company already exists.");
                        return;
                    }
                else
                    break;
            }
            else
                System.out.println("Input invalid.\n\nPlease enter a 4 character company abbreviation/symbol");
        }
        
        companies.put(company.symbol, company);
        
        input.nextLine();
        
        System.out.println("Please enter the company name:");
        company.name = input.nextLine();
        
    }
 
public static void addOrder() 
{  
        
        Order order = new Order();
        
        System.out.println("ADD ORDER FUNCTION:");
        
            System.out.println("Please enter the company abbreviation for the stocks you will be buying/selling:");
            order.companyKey = input.next().toUpperCase();
            System.out.println("Please enter the order id:");
            order.id = input.nextInt();
            System.out.println("Please enter the order price:");
            order.price = input.nextInt();
            System.out.println("Please enter the order quantity:");
            order.quantity = input.nextInt();
            System.out.println("Are you buying or selling an order? (Press 1 to buy or 0 to sell:");
            
            int choice;
            while(true)
            {
                choice = input.nextInt();
                
                if (choice == 1 || choice == 0)
                    break;
                else
                    System.out.println("Input invalid. Please only select (1) for buying or (0) for selling");
            }
            
            order.isBuying = (choice == 1);
            
            if (order.isBuying)
            {
                Company company = companies.get(order.companyKey);

                if (company == null)
                {
                    System.out.println("Company not found.");
                    return;
                }
                
                if (company.buyOrders[order.price] == null)
                {
                    company.buyOrders[order.price] = new PriceLevel();
                    company.uniqueBuyOrderCount++;
                }
                
                company.buyOrders[order.price].orders.add(order);
                company.highestBid = Math.max(company.highestBid, order.price);
            }
            else{
                
                Company company = companies.get(order.companyKey);
                
                if (company == null)
                {
                    System.out.println("Company not found.");
                    return;
                }
                if (company.sellOrders[order.price] == null)
                {
                    company.sellOrders[order.price] = new PriceLevel();
                    company.uniqueSellOrderCount++;
                }
            }
        
    }
    
	public static void main(String[] args) {
	    
	    int personCount = 0;
	    boolean running = true;
	    String moveOn;
	    
	    System.out.println("Welcome the the Limit order book. You will be able to buy and sell shares for any company available in the market.\n\nPress ENTER to continue...");
	    moveOn = input.nextLine();
	    
	    while (running)
	    {
	        int selection = input.nextInt();
	        
	        if (selection < 1 || selection > Menu.values().length)
	        {
	            System.out.println("Input invalid");
	            continue;
	        }
	        
            Menu choice = Menu.values()[selection-1];
    	    switch (choice)
    	    {
    	        case ADD_ORDER:
    	            addOrder();
    	            System.out.println("Order added successfully");
    	            break;
    	        case ADD_COMPANY:
    	            addCompany();
    	            System.out.println("Company added successfully");
    	            break;
    	        case REMOVE:
    	            System.out.println("Remove function coming soon");
    	            break;
    	        case DISPLAY:
    	            System.out.println("Display function coming soon");
    	            break;
    	        case MATCH:
    	            System.out.println("Match function coming soon");
    	            break;
    	        case EXIT:
    	            System.out.println("Order book exited.");
    	            running = false;
    	            break;
    	        default:
    	            System.out.println("Input invalid.");
    	    }
	    }
	    
		
	}
}