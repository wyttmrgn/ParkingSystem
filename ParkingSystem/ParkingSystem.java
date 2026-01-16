/**
   Date: 3/22/2024
   Course: CSCI2073-62713
   Description: The ParkingSystem class represents a parking system in a city.
   It has a 7 car parking lot and a 5 car waiting lot. It can process arrivals
   and departures. 
   On my honor, I have neither given nor received unauthorized help while
   completing this assignment.
   Name and CWID: Wyatt Morgan 30154533
*/


// Importing Packages
import java.util.*;
import java.io.File;
import java.io.FileNotFoundException;

/**
   The ParkingSystem class represents a parking and waiting line in a busy metropolitan city.
   The parking system can hold 7 cars in the parking lot and 5 in the waiting line. The system
   has the ability to process arrivals, departures, and the ability to move cars in and out of
   the line so a customer who is blocked in can leave as well as restoring the line to the original
   order. This class can also move a car from the waiting line into the parking lot if there is room.
*/

public class ParkingSystem
{
   /**
      Variable for the parkingLot
   */
   private StackInt<String> parkingLot;
   
   /**
      Variable for the tempStack. This is used to move cars around in the parking lot.
   */
   private StackInt<String> tempStack;
   
   /**
      Variable for waitingLine
   */
   private Queue<String> waitingLine;
   
   /**
      Variable for tempQueue. This is used to move cars around in the waiting line.
   */
   private Queue<String> tempQueue;
   
   /** 
      Constructor to initialize the ParkingSystem components.
   */

   public ParkingSystem()
   {
      parkingLot = new LinkedStack<>();
      tempStack = new LinkedStack<>();
      waitingLine = new LinkedList<>();
      tempQueue = new LinkedList<>();
   }
   
   /**
      Method to check how many cars are in the parking lot.
      @return How many cars are in the parking lot.
   */ 

   public int carsInLot()
   {
      int temp = 0;
      
      while(!parkingLot.empty())
      {
         tempStack.push(parkingLot.pop());
         temp += 1;
      }
      
      while(!tempStack.empty())
         parkingLot.push(tempStack.pop());
      
      return temp;
   }
   
   /**
      Method to check if a car is in the parking lot
      @param plateNum The plate number of the car
      @return If the car is in the parking lot or not
   */ 

   public boolean inParkingLot(String plateNum)
   {
      String tempCar;
      boolean flag = false;
      
      while(!parkingLot.empty())
      {
         tempCar = tempStack.push(parkingLot.pop());
         if(tempCar.equals(plateNum))
            flag = true;
      }
      
      while(!tempStack.empty())
         parkingLot.push(tempStack.pop());
      
      return flag;
   
   }
   
   /**
      Method to check if a car is in the waiting line
      @param plateNum The plate number of the car
      @return If the car is in the waiting line or not
   */ 
   
   public boolean inWaitingLine(String plateNum)
   {
      String tempCar;
      boolean flag = false;
      
      while(!waitingLine.isEmpty())
      {
         tempCar = waitingLine.remove();
         if(tempCar.equals(plateNum))
            flag = true;
         tempQueue.add(tempCar);
      }
      
      while(!tempQueue.isEmpty())
         waitingLine.add(tempQueue.remove());
      
      return flag;
   
   }
   
   /**
      Method to process a car's arrival
      @param plateNum The plate number of the car
      @return If the car is either added to the parking lot, waiting line, or neither
   */ 

   public String carArrival(String plateNum)
   {
      if(inParkingLot(plateNum))
         return plateNum + " NOT ADDED TO PARKING SYSTEM";
      else if(inWaitingLine(plateNum))
         return plateNum + " NOT ADDED TO PARKING SYSTEM";
      else if(carsInLot() == 7 && waitingLine.size() == 5)
         return plateNum + " NOT ADDED TO PARKING SYSTEM";
      else if(carsInLot() == 7 && waitingLine.size() < 5)
      {
         waitingLine.add(plateNum);
         return plateNum + " ADDED TO WAITING LINE";
      }
      else
      {
         parkingLot.push(plateNum);
         return plateNum + " ADDED TO PARKING LOT";
      }
   }
   
   /**
      Method to process a car's departure. After departure, if a car is in the 
      waiting line and if room is avaiable in parking lot, car is added from waiting line
      to parking lot
      @param plateNum The plate number of the car
      @return If the car is either not found in parking lot, or removed after X amount of cars
   */ 

   public String carDeparture(String plateNum)
   {
      String tempCar;
      int counter = 0;
      
      if(carsInLot() == 0)
         return plateNum + " NOT FOUND IN PARKING LOT";
      else if(!inParkingLot(plateNum))
         return plateNum + " NOT FOUND IN PARKING LOT";
      else
      {
         while(!parkingLot.empty())
         {
            tempCar = parkingLot.pop();
            if(tempCar.equals(plateNum))
               break;
            
            tempStack.push(tempCar);
            counter += 1;
         }
         
         while(!tempStack.empty())
            parkingLot.push(tempStack.pop());
            
         if(carsInLot() < 7 && !waitingLine.isEmpty())
            parkingLot.push(waitingLine.remove());
            
         return plateNum + " REMOVED AFTER MOVING " + counter + " CARS OUT";
      }
   }
   
   /**
      Method to process the data in the file. If file not found, parking system is
      established and the system is empty.
      @param fileName The file name of the data being processed
      @return Displaying the actions of each car from the file
   */ 

   public String processData(String fileName)
   {
      File file = new File(fileName);
      String display = "";
   
      try(Scanner infile = new Scanner(file))
      {
         String action;
         String plate;
         
         while(infile.hasNext())
         {
            action = infile.next();
            plate = infile.nextLine().substring(1);
            
            if(action.length() == 1 && plate.length() == 6)
            {
               if(action.toLowerCase().equals("a"))
               {
                  display += carArrival(plate) + "\n";
               }
               
               else if(action.toLowerCase().equals("d"))
               {
                  display += carDeparture(plate) + "\n";
               }
               
               else
                  display += plate + " NOT ADDED TO PARKING SYSTEM \n";
            }
            else
               display += "CAR NOT VALILD \n";
            
                       
         }
      }
      catch(FileNotFoundException obj)
      {
         parkingLot = new LinkedStack<>();
      }
      
      return display;
   }
   
    /**
      toString() method to display the final results of the cars from the file 
      @return The amount of cars in the parking and waiting lots,
      as well as the order of each car from front to back 
   */

   public String toString()
   {
      String parkingLotCars = "";
      String waitingLineCars = "";
      
      while(!parkingLot.empty())
      {
         parkingLotCars += tempStack.push(parkingLot.pop()) + ", ";
      }
      
      while(!tempStack.empty())
         parkingLot.push(tempStack.pop());
      
      while(!waitingLine.isEmpty())
      {
         String tempCar = "";
         tempCar = waitingLine.remove();
         waitingLineCars += tempCar + ", ";
         tempQueue.add(tempCar);
      }
      
      while(!tempQueue.isEmpty())
         waitingLine.add(tempQueue.remove());
      
      if(waitingLineCars.length() == 0 && parkingLotCars.length() == 0)
      {
         return "PARKING LOT HAS  " + carsInLot() + " CAR(S):     EXIT --> [ ]\n" +
                "WAITING LINE HAS " + waitingLine.size() + " CAR(S):     FRONT --> [ ]";    
      }
      else if(waitingLineCars.length() == 0)
      {
         return "PARKING LOT HAS  " + carsInLot() + " CAR(S):     EXIT --> [ " + parkingLotCars.substring(0, parkingLotCars.length() - 2) + " ]\n" +
                 "WAITING LINE HAS " + waitingLine.size() + " CAR(S):     FRONT --> [ ]";    
      }
      
      return "PARKING LOT HAS  " + carsInLot() + " CAR(S):     EXIT --> [ " + parkingLotCars.substring(0, parkingLotCars.length() - 2) + " ]\n" +
             "WAITING LINE HAS " + waitingLine.size() + " CAR(S):     FRONT --> [ " + waitingLineCars.substring(0, waitingLineCars.length() - 2) + " ]";    
   
   }


}