import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;


public class FrontEnd implements Auction{
    public static int primaryID;

    public FrontEnd() {
        super();
    }
  
    public AuctionItem getSpec(int itemID) {
        while (true){
            try{
                Registry registry = LocateRegistry.getRegistry("localhost");
                ReplicaInterface primaryReplica = (ReplicaInterface) registry.lookup("p" + String.valueOf(primaryID));
                AuctionItem auctionItemReturn = primaryReplica.getSpec(itemID);
                return auctionItemReturn;
            }catch (Exception e)
            {
                setNewPrimary();
            }
        }
    }

    public int register(String email) 
    {
        while (true){
            try{
                Registry registry = LocateRegistry.getRegistry("localhost");
                ReplicaInterface primaryReplica = (ReplicaInterface) registry.lookup("p" + String.valueOf(primaryID));
                int emailID = primaryReplica.register(email);
                return emailID;
            }catch (Exception e)
            {
                setNewPrimary();
            }
        }
    }
    
    public int newAuction(int userID, AuctionSaleItem item) 
    {
        while (true){
            try{
                Registry registry = LocateRegistry.getRegistry("localhost");
                ReplicaInterface primaryReplica = (ReplicaInterface) registry.lookup("p" + String.valueOf(primaryID));
                int AuctionID = primaryReplica.newAuction(userID, item);
                return AuctionID;
            }catch (Exception e)
            {
                setNewPrimary();
            }
        }
    }

    public AuctionItem[] listItems() 
    {
        while (true){
            try{
                Registry registry = LocateRegistry.getRegistry("localhost");
                ReplicaInterface primaryReplica = (ReplicaInterface) registry.lookup("p" + String.valueOf(primaryID));
                primaryReplica.listItems();
            }catch (Exception e)
            {
                setNewPrimary();
            }
        }
    }

    public AuctionResult closeAuction(int userID, int itemID) 
    {
        while (true){
            try{
                Registry registry = LocateRegistry.getRegistry("localhost");
                ReplicaInterface primaryReplica = (ReplicaInterface) registry.lookup("p" + String.valueOf(primaryID));
                AuctionResult resultOfAuction = primaryReplica.closeAuction(userID, itemID);
                return resultOfAuction;
            }catch (Exception e)
            {
                setNewPrimary();
            }
        }
    }

    public boolean bid(int userID, int itemID, int price)
    {
        while (true){
            try{
                Registry registry = LocateRegistry.getRegistry("localhost");
                ReplicaInterface primaryReplica = (ReplicaInterface) registry.lookup("p" + String.valueOf(primaryID));
                boolean bidResult = primaryReplica.bid(userID, itemID, price);
                return bidResult;
            }catch (Exception e)
            {
                setNewPrimary();
            }
        }
    } 

    public int getPrimaryReplicaID()
    {
        while (true){
            try{
                Registry registry = LocateRegistry.getRegistry("localhost");
                ReplicaInterface primaryReplica = (ReplicaInterface) registry.lookup("p" + String.valueOf(primaryID));
                int primaryReplicaID = primaryReplica.getPrimaryReplicaID();
                return primaryReplicaID;
            }catch (Exception e)
            {
                setNewPrimary();
            }
        }
    }

    public void setNewPrimary()
    {
        try{
            Registry registry = LocateRegistry.getRegistry("localhost");
            String[] objectsOnRegistry = registry.list();
            for(String s:objectsOnRegistry)
            {
                if(!"FrontEnd".equals(s))
                {
                    try{
                        ReplicaInterface newPrimary = (ReplicaInterface) registry.lookup(s);
                        newPrimary.pingCheck();
                        primaryID = Integer.valueOf(s);
                        newPrimary.setPrimary();
                        return;
                    }catch(RemoteException e)
                    {
                        registry.unbind(s);
                    }
                    
                }
            }
        }catch(Exception e)
        {
            System.out.println(e);
        }
    }
  
    public static void main(String[] args) {
        try {
         FrontEnd f = new FrontEnd();
         String name = "FrontEnd";
         Auction stub = (Auction) UnicastRemoteObject.exportObject(f, 0);
         Registry registry = LocateRegistry.getRegistry();
         registry.rebind(name, stub);
         System.out.println("FrontEnd ready");
        } catch (Exception e) {
         System.err.println("Exception:");
         e.printStackTrace();
        }
      }
  }

