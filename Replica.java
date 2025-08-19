import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap; 
import java.util.ArrayList;

public class Replica implements ReplicaInterface{
    //Hashmap for all the Auction Items
    public HashMap<Integer,AuctionItem> auctionItemMap = new HashMap<Integer,AuctionItem>();
    //Hashmap for users registering
    public HashMap<Integer,String> registeredUsers = new HashMap<Integer,String>();
    //Hashmap to get ID from user email
    public HashMap<String, Integer> userIDCheck = new HashMap<String, Integer>();
    //Hashmap for all Auction items a user has for auction
    public HashMap<Integer, ArrayList<AuctionItem>> activeAuctions = new HashMap<Integer, ArrayList<AuctionItem>>();
    //hashmap for all auction items, and the email of the highest bidder
    public HashMap<Integer, String> currentBidWinners = new HashMap<Integer, String>();
    //HASHMAP TO LINK ITEM ID TO USER ID
    //public static HashMap<Integer, Integer> auctionItemsUserID = new HashMap<Integer, Integer>();
    //Counter for new auction Ids
    public int currentAuctionID=100;
    //id for the replica
    public int replicaID;

    public Replica() {
        super();
     }
     
    @Override
    public AuctionItem getSpec(int itemID) {
        System.out.println("client request handled");
        if(auctionItemMap.get(itemID)!=null)
        {
            return auctionItemMap.get(itemID);
        }
        return(null);
     }
    @Override
    public int register(String email) 
    {
        if(registeredUsers.containsValue(email) == false)
        {
            int newUserID = (1 + registeredUsers.size());
            registeredUsers.put(newUserID,email);
            userIDCheck.put(email,newUserID);
            ArrayList<ReplicaInterface> onlineReplicas = getReplicaList();
            for(ReplicaInterface ri : onlineReplicas)
            {
                Replica r = (Replica) ri;
                r.registeredUsers = this.registeredUsers;
                r.userIDCheck = this.userIDCheck;
            }
            return(newUserID);
        }
        return (userIDCheck.get(email));
    }

    @Override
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
        ArrayList<ReplicaInterface> onlineReplicas = getReplicaList();
        for(ReplicaInterface ri : onlineReplicas)
        {
            Replica r = (Replica) ri;
            r.activeAuctions = this.activeAuctions;
            r.currentBidWinners = this.currentBidWinners;
            r.auctionItemMap = this.auctionItemMap;
            r.currentAuctionID = this.currentAuctionID;
        }
        return (auctionToBeCreated.itemID);
    }

    @Override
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

    @Override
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
                    ArrayList<ReplicaInterface> onlineReplicas = getReplicaList();
                    for(ReplicaInterface ri : onlineReplicas)
                    {
                        Replica r = (Replica) ri;
                        r.activeAuctions = this.activeAuctions;
                    }
                    AuctionResult auctionResult = new AuctionResult();
                    auctionResult.winningEmail = currentBidWinners.get(itemID);
                    auctionResult.winningPrice = nextItem.highestBid;
                    return auctionResult;
                }
            }
        }
        return null;
    }

    @Override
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
        ArrayList<ReplicaInterface> onlineReplicas = getReplicaList();
        for(ReplicaInterface ri : onlineReplicas)
        {
            Replica r = (Replica) ri;
            r.currentBidWinners = this.currentBidWinners;
        }
        return true;
    } 

    public ArrayList<ReplicaInterface> getReplicaList()
    {
        while (true){
            ArrayList<ReplicaInterface> replicaList = new ArrayList<>();
            try{
                Registry registry = LocateRegistry.getRegistry("localhost");
                String[] objectsOnRegistry = registry.list();
                for(String s:objectsOnRegistry)
                {
                    if(!"FrontEnd".equals(s) && !(String.valueOf(replicaID)).equals(s))
                    {
                        try{
                            ReplicaInterface currentReplica = (ReplicaInterface) registry.lookup(s);
                            currentReplica.pingCheck();
                            replicaList.add(currentReplica);
                        }catch(RemoteException e)
                        {
                            registry.unbind(s);
                        }
                        
                    }
                }
                return replicaList;
            }catch(Exception e)
            {
                System.out.println(e);
            }
        }
    }

    public void setPrimary()
    {
        String newName = ("p" + String.valueOf(replicaID));
        try
        {
            Registry registry = LocateRegistry.getRegistry();
            UnicastRemoteObject.unexportObject(this, true);
            ReplicaInterface stub = (ReplicaInterface) UnicastRemoteObject.exportObject(this, 0);
            registry.rebind(newName, stub);
        }catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    public void syncToPrimary()
    {
        try
        {
            Registry registry = LocateRegistry.getRegistry("localhost");
            String[] objectsOnRegistry = registry.list();
            for(String s:objectsOnRegistry)
            {
                if(s.startsWith("p"))
                {
                    ReplicaInterface primaryReplica = (ReplicaInterface) registry.lookup(s);
                    this.activeAuctions = primaryReplica.getActiveAuctions();
                    this.auctionItemMap = primaryReplica.getAuctionItemMap();
                    this.registeredUsers = primaryReplica.getRegisteredUsers();
                    this.userIDCheck = primaryReplica.getUserIDCheck();
                    this.currentBidWinners = primaryReplica.getCurrentBidWinners();
                    this.currentAuctionID = primaryReplica.getCurrentAuctionID();
                }
            }

        }catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    public void datasync()
    {
        ArrayList<ReplicaInterface> onlineReplicas = getReplicaList();
        for(ReplicaInterface ri : onlineReplicas)
        {
            Replica r = (Replica) ri;
            if(!this.auctionItemMap.equals(r.auctionItemMap))
            {
                r.auctionItemMap = this.auctionItemMap;
            }
            if(!this.registeredUsers.equals(r.registeredUsers))
            {
                r.registeredUsers = this.registeredUsers;
            }
            if(!this.userIDCheck.equals(r.userIDCheck))
            {
                r.userIDCheck = this.userIDCheck;
            }
            if(!this.activeAuctions.equals(r.activeAuctions))
            {
                r.activeAuctions = this.activeAuctions;
            }
            if(!this.currentBidWinners.equals(r.currentBidWinners))
            {
                r.currentBidWinners = this.currentBidWinners;
            }
            if(this.currentAuctionID!=r.currentAuctionID)
            {
                r.currentAuctionID = this.currentAuctionID;
            }
        }
    }

    @Override
    public HashMap<Integer,AuctionItem> getAuctionItemMap()
    {
        return this.auctionItemMap;
    }

    @Override
    public HashMap<Integer,String> getRegisteredUsers()
    {
        return this.registeredUsers;
    }

    @Override
    public HashMap<String, Integer> getUserIDCheck()
    {
        return this.userIDCheck;
    }

    @Override
    public HashMap<Integer, ArrayList<AuctionItem>> getActiveAuctions()
    {
        return this.activeAuctions;
    }

    @Override
    public HashMap<Integer, String> getCurrentBidWinners()
    {
        return this.currentBidWinners;
    }

    @Override
    public int getCurrentAuctionID()
    {
        return this.currentAuctionID;
    }

    @Override
    public int getPrimaryReplicaID()
    {
        return replicaID;
    }

    @Override
    public int pingCheck()
    {
        return 1;
    }

  
    public static void main(String[] args) {
        try {
            Replica r = new Replica();
            r.replicaID = Integer.valueOf(args[0]);
            String name = args[0];
            ReplicaInterface stub = (ReplicaInterface) UnicastRemoteObject.exportObject(r, 0);
            Registry registry = LocateRegistry.getRegistry();
            registry.rebind(name, stub);
            r.syncToPrimary();
            System.out.println("Replica ready");
           } catch (Exception e) {
            System.err.println("Exception:");
            e.printStackTrace();
           }
      }
  }
