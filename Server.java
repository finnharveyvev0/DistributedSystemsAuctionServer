import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap; 
import java.util.ArrayList;

public class Server implements Auction{
    //Hashmap for all the Auction Items, do I need this still?
    public static HashMap<Integer,AuctionItem> auctionItemMap = new HashMap<Integer,AuctionItem>();
    //Hashmap for users registering
    public static HashMap<Integer,String> registeredUsers = new HashMap<Integer,String>();
    //Hashmap to get ID from user email
    public static HashMap<String, Integer> userIDCheck = new HashMap<String, Integer>();
    //Hashmap for all Auction items a user has for auction
    public static HashMap<Integer, ArrayList<AuctionItem>> activeAuctions = new HashMap<Integer, ArrayList<AuctionItem>>();
    //hashmap for all auction items, and the email of the highest bidder
    public static HashMap<Integer, String> currentBidWinners = new HashMap<Integer, String>();
    //HASHMAP TO LINK ITEM ID TO USER ID
    //public static HashMap<Integer, Integer> auctionItemsUserID = new HashMap<Integer, Integer>();
    //Counter for new auction Ids
    public static int currentAuctionID=100;

    public Server() {
        super();
     }
  
    public AuctionItem getSpec(int itemID) {
        System.out.println("client request handled");
        if(auctionItemMap.get(itemID)!=null)
        {
            return auctionItemMap.get(itemID);
        }
        return(null);
     }
    public int register(String email) 
    {
        if(registeredUsers.containsValue(email) == false)
        {
            int newUserID = (1 + registeredUsers.size());
            registeredUsers.put(newUserID,email);
            userIDCheck.put(email,newUserID);
            return(newUserID);
        }
        return (userIDCheck.get(email));
    }
    
    public int newAuction(int userID, AuctionSaleItem item) 
    {
        AuctionItem auctionToBeCreated = new AuctionItem();
        auctionToBeCreated.itemID = currentAuctionID;
        auctionToBeCreated.name = item.name;
        auctionToBeCreated.description = item.description;
        auctionToBeCreated.highestBid = item.reservePrice;
        //Check if list already exists
        ArrayList<AuctionItem> listToUpdate = activeAuctions.get(userID);
        //If list doesnt exist makes it
        if(listToUpdate == null)
        {
            listToUpdate = new ArrayList<AuctionItem>();
        }
        //Adds item to list then overwrites old list 
        listToUpdate.add(auctionToBeCreated);
        activeAuctions.put(userID,listToUpdate);
        //Adds item and its ID to map of all items on auction AND to list of itemIDs on auction to userID
        auctionItemMap.put(currentAuctionID,auctionToBeCreated);
        //auctionItemsUserID.put(currentAuctionID,userID);
        //Adds item to current bids and lists the seller as the current highest bidder
        currentBidWinners.put(currentAuctionID, registeredUsers.get(userID));
        currentAuctionID++;
        return (auctionToBeCreated.itemID);
    }

    public AuctionItem[] listItems() 
    {
        AuctionItem[] listOfItems = new AuctionItem[auctionItemMap.size()];
        int index = 0;
        for(AuctionItem nextItem : auctionItemMap.values())
        {
            listOfItems[index] = nextItem;
            index++;
        }
        return listOfItems;
    }

    public AuctionResult closeAuction(int userID, int itemID) 
    {
        ArrayList<AuctionItem> listOfAuctions = activeAuctions.get(userID);
        //Check if list exists, if it does enter nest
        if(listOfAuctions!= null)
        {
            for(AuctionItem nextItem : listOfAuctions)
            {
                if(nextItem.itemID == itemID)
                {
                    listOfAuctions.remove(nextItem);
                    activeAuctions.put(userID, listOfAuctions);
                    AuctionResult auctionResult = new AuctionResult();
                    auctionResult.winningEmail = currentBidWinners.get(itemID);
                    auctionResult.winningPrice = nextItem.highestBid;
                    //auctionItemsUserID.remove(itemID);
                    return auctionResult;
                }
            }
        }
        return null;
    }

    public boolean bid(int userID, int itemID, int price)
    {
        AuctionItem itemToBidOn = auctionItemMap.get(itemID);
        if(itemToBidOn == null)
        {
            return false;
        }
        if(itemToBidOn.highestBid>price)
        {
            return false;
        }
        itemToBidOn.highestBid = price;
        currentBidWinners.put(itemID, registeredUsers.get(userID));
        return true;
    } 

    public int getPrimaryReplicaID()
    {
        return -1;
    }

  
    public static void main(String[] args) {
        try {
         Server s = new Server();
         String name = "Auction";
         Auction stub = (Auction) UnicastRemoteObject.exportObject(s, 0);
         Registry registry = LocateRegistry.getRegistry();
         registry.rebind(name, stub);
         System.out.println("Server ready");
        } catch (Exception e) {
         System.err.println("Exception:");
         e.printStackTrace();
        }
      }
  }
