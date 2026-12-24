import java.util.Scanner;
import java.util.Queue;
import java.util.ArrayDeque;
import java.util.HashMap;

class PriceLevel {
    int price;
    Queue<Order> orders = new ArrayDeque<>();
}

class Company {
    String name;
    String symbol;

    PriceLevel[] buyOrders = new PriceLevel[1000];
    PriceLevel[] sellOrders = new PriceLevel[1000];
    
    HashMap<Integer, Integer> buyOrderArrayIndex = new HashMap<>();
    HashMap<Integer, Integer> sellOrderArrayIndex = new HashMap<>();
    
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
    boolean isActive;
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
    static HashMap<String, Company> companies = new HashMap<>();
    static HashMap<Integer, Order> allOrders = new HashMap<>();
    
    public static void displayMenu() {
        System.out.println("Please pick a number to select an option:");
        System.out.println("1. Add order\n2. Add Company\n3. Remove Order\n4. Display Order Book\n5. Match\n6. Exit Limit Order Book");
    }
    
    public static void matchOrders()
    {
        
        if (companies.isEmpty())
        {
            System.out.println("No companies registered.");
            return;
        }
    
        System.out.println("Pick a company to match orders for:");
        String key;
    
        while (true)
        {
            key = input.next().toUpperCase();
    
            if (key.length() == 4 && companies.containsKey(key))
                break;
    
            System.out.println("Invalid company abbreviation.");
        }
    
        Company company = companies.get(key);
    
        int matchChoice;
    
        while (true)
        {
            System.out.println("Do you want to:");
            System.out.println("1 - Do a single match");
            System.out.println("2 - Match until no more are available");
    
            matchChoice = input.nextInt();
    
            if (matchChoice == 1 || matchChoice == 2)
                break;
    
            System.out.println("Invalid Input.");
        }
    
        // Clean cancelled orders and establish valid best prices
        updateHighestBid(company);
        updateLowestAsk(company);
    
        while (true)
        {
            // Check whether both sides have orders
            if (company.highestBid == -1 ||
                company.lowestAsk == Integer.MAX_VALUE)
            {
                System.out.println("No more available matches.");
                break;
            }
    
            // Check whether the prices are compatible
            if (company.highestBid < company.lowestAsk)
            {
                System.out.println("No compatible orders.");
                break;
            }
    
            // Access the respective queues
            Queue<Order> buyQueue =
                company.buyOrders[company.highestBid].orders;
    
            Queue<Order> sellQueue =
                company.sellOrders[company.lowestAsk].orders;
    
            // Access the first orders
            Order buyer = buyQueue.peek();
            Order seller = sellQueue.peek();
    
            // Determine matched quantity
            int matchedQuantity =
                Math.min(buyer.quantity, seller.quantity);
    
            buyer.quantity -= matchedQuantity;
            seller.quantity -= matchedQuantity;
    
            System.out.println(
                "Matched " + matchedQuantity + " shares" +
                " | Buyer ID: " + buyer.id +
                " | Seller ID: " + seller.id
            );
    
            // Remove fulfilled buy order
            if (buyer.quantity == 0)
            {
                buyer.isActive = false;
                buyQueue.poll();
                allOrders.remove(buyer.id);
            }
    
            // Remove fulfilled sell order
            if (seller.quantity == 0)
            {
                seller.isActive = false;
                sellQueue.poll();
                allOrders.remove(seller.id);
            }
    
            // Recalculate best available prices
            updateHighestBid(company);
            updateLowestAsk(company);
    
            // Exit after one match if requested
            if (matchChoice == 1)
            {
                int repeat;
            
                while (true)
                {
                    System.out.println(
                        "Do you want to match another pair of orders? (1-Yes)(2-No)"
                    );
            
                    repeat = input.nextInt();
            
                    if (repeat == 1 || repeat == 2)
                        break;
            
                    System.out.println("Invalid input.");
                }
            
                if (repeat == 2)
                    break;
            }
        }
    }
    public static void updateHighestBid(Company company)
    {
        for (int i = company.highestBid; i >= 0; i--)
        {
            if (company.buyOrders[i] != null)
            {
                Queue<Order> queue = company.buyOrders[i].orders;
    
                // Remove cancelled orders
                while (!queue.isEmpty() && !queue.peek().isActive)
                {
                    Order cancelled = queue.poll();
                    allOrders.remove(cancelled.id);
                }
    
                // Remove empty price level
                if (queue.isEmpty())
                {
                    company.buyOrders[i] = null;
                    company.uniqueBuyOrderCount--;
                }
                else
                {
                    company.highestBid = i;
                    return;
                }
            }
        }
    
        company.highestBid = -1;
    }
    
    public static void updateLowestAsk(Company company)
    {
        for (int i = company.lowestAsk;
             i < company.sellOrders.length; i++)
        {
            if (company.sellOrders[i] != null)
            {
                Queue<Order> queue = company.sellOrders[i].orders;
    
                // Remove cancelled orders
                while (!queue.isEmpty() && !queue.peek().isActive)
                {
                    Order cancelled = queue.poll();
                    allOrders.remove(cancelled.id);
                }
    
                // Remove empty price level
                if (queue.isEmpty())
                {
                    company.sellOrders[i] = null;
                    company.uniqueSellOrderCount--;
                }
                else
                {
                    company.lowestAsk = i;
                    return;
                }
            }
        }
    
        // No remaining active sell orders
        company.lowestAsk = Integer.MAX_VALUE;
    }
    
    public static void displayBook()
    {
        if (companies.isEmpty())
        {
            System.out.println("No companies registered.");
            return;
        }
    
        System.out.println("AVAILABLE COMPANIES:");
    
        for (String symbol : companies.keySet())
        {
            Company company = companies.get(symbol);
    
            System.out.print(company.name + " - " + symbol + "    ");
        }
    
        System.out.println();
    
        System.out.println(
            "Please enter the company symbol (4 letter abbreviation):"
        );
    
        String key;
    
        while (true)
        {
            key = input.next().toUpperCase();
    
            if (key.length() == 4 && companies.containsKey(key))
                break;
    
            System.out.println("Invalid company symbol. Try again.");
        }
    
        Company company = companies.get(key);
    
        System.out.println("\nBUY ORDERS:");
    
        for (int i = company.highestBid; i >= 0; i--)
        {
            if (company.buyOrders[i] != null)
            {
                for (Order order : company.buyOrders[i].orders)
                {
                    if (order.isActive)
                    {
                        System.out.println(
                            "ID: " + order.id +
                            " | Price: $" + order.price +
                            " | Quantity: " + order.quantity
                        );
                    }
                }
            }
        }
    
        System.out.println("\nSELL ORDERS:");
    
        for (int i = company.lowestAsk;
             i < company.sellOrders.length; i++)
        {
            if (company.sellOrders[i] != null)
            {
                for (Order order : company.sellOrders[i].orders)
                {
                    if (order.isActive)
                    {
                        System.out.println(
                            "ID: " + order.id +
                            " | Price: $" + order.price +
                            " | Quantity: " + order.quantity
                        );
                    }
                }
            }
        }
    
        input.nextLine();
    
        System.out.println("\nPress ENTER to return to the main menu...");
        input.nextLine();
    }
    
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
        
        System.out.println("Company added successfully");
        
    }
 
    public static void addOrder()
    {
        Order order = new Order();
    
        System.out.println("ADD ORDER FUNCTION:");
    
        // Retrieve company
        System.out.println("Please enter the company abbreviation:");
        order.companyKey = input.next().toUpperCase();
    
        Company company = companies.get(order.companyKey);
    
        if (company == null)
        {
            System.out.println("Company not found.");
            return;
        }
    
        // Retrieve and validate order ID
        System.out.println("Please enter the order id:");
        order.id = input.nextInt();
    
        if (allOrders.containsKey(order.id))
        {
            System.out.println("Order ID already exists.");
            return;
        }
    
        // Retrieve and validate price
        System.out.println("Please enter the order price:");
    
        while (true)
        {
            order.price = input.nextInt();
    
            if (order.price > 0 &&
                order.price < company.buyOrders.length)
            {
                break;
            }
            else
            {
                System.out.println("Invalid price. Enter a price from 1 to "
                    + (company.buyOrders.length - 1) + ".");
            }
        }
    
        // Retrieve and validate quantity
        System.out.println("Please enter the order quantity:");
    
        while (true)
        {
            order.quantity = input.nextInt();
    
            if (order.quantity > 0)
                break;
            else
                System.out.println("Quantity must be greater than zero.");
        }
    
        // Determine order type
        System.out.println("Are you buying or selling?");
        System.out.println("1. Buy\n0. Sell");
    
        int choice;
    
        while (true)
        {
            choice = input.nextInt();
    
            if (choice == 1 || choice == 0)
                break;
            else
                System.out.println("Input invalid. Please enter 1 or 0.");
        }
    
        order.isBuying = (choice == 1);
        order.isActive = true;
    
        // Buy order insertion
        if (order.isBuying)
        {
            if (company.buyOrders[order.price] == null)
            {
                company.buyOrders[order.price] = new PriceLevel();
                company.buyOrders[order.price].price = order.price;
                company.uniqueBuyOrderCount++;
            }
    
            company.buyOrders[order.price].orders.add(order);
    
            company.highestBid = Math.max(
                company.highestBid, order.price
            );
        }
    
        // Sell order insertion
        else
        {
            if (company.sellOrders[order.price] == null)
            {
                company.sellOrders[order.price] = new PriceLevel();
                company.sellOrders[order.price].price = order.price;
                company.uniqueSellOrderCount++;
            }
    
            company.sellOrders[order.price].orders.add(order);
    
            company.lowestAsk = Math.min(
                company.lowestAsk, order.price
            );
        }
    
        // Register order reference for cancellation
        allOrders.put(order.id, order);
    
        System.out.println("Order added successfully.");
    }
    
    public static void removeOrder() {
        
        int choice;
        int orderIDcheck;
        
        System.out.println("REMOVE ORDER FUNCTION:");
        System.out.println("Is the order a buy order or a sell order? (1-Buy) (2-Sell)");
        
        while(true)
        {
            choice = input.nextInt();
            
            if (choice == 1 || choice == 2)
                break;
            else
                System.out.println("Input invalid. Please enter only 1 or 2.");
        }
        
        System.out.println("Please enter the order id:");
        
        orderIDcheck = input.nextInt();
        Order order = allOrders.get(orderIDcheck);
        
        if (order==null)
        {
            System.out.println("Order not Found.");
            return;
        }
        if (!order.isActive)
        {
            System.out.println("Order is already inactive.");
            return;
        }
        
        order.isActive = false;
        
        System.out.println("Order cancelled successfully");
        
    }
    
	public static void main(String[] args) {
	    
	    boolean running = true;
	    String moveOn;
	    
	    System.out.println("Welcome the the Limit order book. You will be able to buy and sell shares for any company available in the market.\n\nPress ENTER to continue...");
	    moveOn = input.nextLine();
	    
	    while (running)
	    {
            
	        displayMenu();
	        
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
    	            break;
    	        case ADD_COMPANY:
    	            addCompany();
    	            break;
    	        case REMOVE:
    	            removeOrder();
    	            break;
    	        case DISPLAY:
    	            displayBook();
    	            break;
    	        case MATCH:
    	            matchOrders();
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