import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
public class Client{
     public static void main(String[] args) {
       if (args.length < 1) {
       System.out.println("Usage: java Client n");
       return;
       }

         int n = Integer.parseInt(args[0]);
         try {
               String name = "FrontEnd";
               Registry registry = LocateRegistry.getRegistry("localhost");
               Auction server = (Auction) registry.lookup(name);
  
                int walterID = server.register("WalterWhite@hotmail.com");
                System.out.println("walterID: " + walterID);

                int gusID = server.register("GusFringe@gmail.com");
                System.out.println("Gus ID: " + gusID);

                AuctionSaleItem bluePepsi = new AuctionSaleItem();
                bluePepsi.name = "Blue Pepsi";
                bluePepsi.description = "A serving of blue coloured pepsi";
                bluePepsi.reservePrice = 15;

                AuctionSaleItem cokeZero = new AuctionSaleItem();
                cokeZero.name = "Coke Zero";
                cokeZero.description = "A serving of coke zero";
                cokeZero.reservePrice = 20;

                AuctionSaleItem friedChicken = new AuctionSaleItem();
                friedChicken.name = "Fried Chicken";
                friedChicken.description = "A meal consisting of fried chicken and gravy";
                friedChicken.reservePrice = 35;

                int bluePepsiID = server.newAuction(walterID, bluePepsi);
                System.out.println("Blue pepsi ID: " + bluePepsiID);

                int cokeZeroID = server.newAuction(walterID, cokeZero);
                System.out.println("coke zero id: " + cokeZeroID);

                int friedChickenID = server.newAuction(gusID, friedChicken);
                System.out.println("Fried chicken id: " + friedChickenID);

                AuctionItem[] auctionItemArray = server.listItems();
                for(AuctionItem nextItem : auctionItemArray)
                {
                  System.err.println(nextItem.description);
                }

                boolean cokeZeroBid = server.bid(gusID, cokeZeroID, 50);
                AuctionResult cokeResult = server.closeAuction(walterID, cokeZeroID);
                System.out.println("winning email: " + cokeResult.winningEmail + " Winning bid: " + cokeResult.winningPrice);
                
              }
              catch (Exception e) {
               System.err.println("Exception:");
               e.printStackTrace();
               }
      }
}