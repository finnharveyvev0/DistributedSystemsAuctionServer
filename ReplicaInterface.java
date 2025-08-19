import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;

public interface ReplicaInterface extends Remote {
    public int register(String email) throws RemoteException;
    
    public AuctionItem getSpec(int itemID) throws RemoteException;

    public int newAuction(int userID, AuctionSaleItem item) throws RemoteException;

    public AuctionItem[] listItems() throws RemoteException;

    public AuctionResult closeAuction(int userID, int itemID) throws RemoteException;

    public boolean bid(int userID, int itemID, int price) throws RemoteException;

    public int getPrimaryReplicaID() throws RemoteException;

    public int pingCheck() throws RemoteException;

    public void setPrimary() throws RemoteException;

    public HashMap<Integer,AuctionItem> getAuctionItemMap() throws RemoteException;

    public HashMap<Integer,String> getRegisteredUsers() throws RemoteException;

    public HashMap<String, Integer> getUserIDCheck() throws RemoteException;

    public HashMap<Integer, ArrayList<AuctionItem>> getActiveAuctions() throws RemoteException;

    public HashMap<Integer, String> getCurrentBidWinners() throws RemoteException;

    public int getCurrentAuctionID() throws RemoteException;
    }