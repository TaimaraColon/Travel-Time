package main;

import java.io.BufferedReader;

import java.io.FileReader;
import java.io.IOException;

import data_structures.ArrayList;
import data_structures.HashSet;
import interfaces.List;
import interfaces.Map;
import interfaces.Set;
import interfaces.Stack;
import data_structures.HashTableSC;
import data_structures.LinkedStack;
import data_structures.SimpleHashFunction;

/**
 * This is the TrainStationManager class
 * 
 * @author Taimara Colón
 */
public class TrainStationManager {
	
	private Map<String, List<Station>> stations = new HashTableSC<String,List<Station>>(1, new SimpleHashFunction<>());
	private Map<String, Station> currShortestDistance = new HashTableSC<String,Station>(1, new SimpleHashFunction<>());
	private Map<String, Integer> count = new HashTableSC<String,Integer>(1, new SimpleHashFunction<>());
	
	/**
	 * Constructs the stations using the inputFile
	 * 
	 * @param station_file file with all the stations
	 */
	public TrainStationManager(String station_file) {
		stations = new HashTableSC<>(1, new SimpleHashFunction<>());
        try {
            BufferedReader stationsReader = new BufferedReader(new FileReader("inputFiles/" + station_file));
            String stationData;
            stationsReader.readLine(); //skip the first line

            while ((stationData = stationsReader.readLine()) != null) {
                String[] parts = stationData.split(",");
                String srcCity = parts[0];
                String destCity = parts[1];
                int distance = Integer.parseInt(parts[2]);

                if (!stations.containsKey(srcCity)) {
                    stations.put(srcCity, new ArrayList<>());
                }
                	stations.get(srcCity).add(new Station(destCity, distance));
                
                if (!stations.containsKey(destCity)) {
                    stations.put(destCity, new ArrayList<>());
                }
                	stations.get(destCity).add(new Station(srcCity, distance));
                
                
            }
            stationsReader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        findShortestDistance();
	}
	
	/**
	 * Method that finds the shortest distance from Westside to every other station
	 */
	private void findShortestDistance() {
		
		Stack<Station> toVisit = new LinkedStack<>();
		Set<Station> visited = new HashSet<Station>();
		
		if(stations.isEmpty()) return;
	
		for (String station : stations.getKeys()) {
			currShortestDistance.put(station, new Station("Westside", Integer.MAX_VALUE));
			count.put(station, 0);	
        }
		currShortestDistance.put("Westside", new Station("Westside", 0));
		
		toVisit.push(new Station("Westside",0));
		
	    while (!toVisit.isEmpty()) {
	        Station current = toVisit.pop();

	        if (!visited.add(current)) {
	            continue;
	        }
	        
	        List<Station> neighbors = stations.get(current.getCityName());

            for (Station neighbor : neighbors) {
            	
                int A = currShortestDistance.get(neighbor.getCityName()).getDistance(); //shortest distance of neighbor
                int B = currShortestDistance.get(current.getCityName()).getDistance(); //shortest distance of current station
                int C = neighbor.getDistance(); //distance between current station and neighbor

                if (A > B+C) {
                    currShortestDistance.put(neighbor.getCityName(), new Station(current.getCityName(), B+C));  
                    count.put(neighbor.getCityName(), count.get(current.getCityName())+1);
                    sortStack(new Station(neighbor.getCityName(), B + C), toVisit);
                }
                else {
                	continue;
                }
           
                if(!visited.isMember(neighbor)) {
                	toVisit.push(neighbor);
                }
            }
	    }	
	}
	
	/**
	 * Method that keeps the stack sorted.
	 * 
	 * @param station the station being added
	 * @param stackToSort the stack that is being sorted
	 */
	public void sortStack(Station station, Stack<Station> stackToSort) {
		Stack<Station> temp = new LinkedStack<>();
		while(!stackToSort.isEmpty() && station.getDistance() > stackToSort.top().getDistance()) {
			temp.push(stackToSort.pop());
		}
		stackToSort.push(station);
		while(!temp.isEmpty()) {
			stackToSort.push(temp.pop());
		}
	}
	
	/**
	 * Method that calculates the total time for travel. It takes 2.5 minutes per kilometer and 
	 * it takes 15 minutes for each station between Westside and the destination.
	 * 
	 * @return a map containing the city name as key and the total time the travel takes as value.
	 */
	public Map<String, Double> getTravelTimes() {
		double c = 0;
		
		Map<String, Double> travelTimes = new HashTableSC<String, Double>(1, new SimpleHashFunction<>());
		
		for(String city : getShortestRoutes().getKeys()) {
		
			//means we're at Westside so nothing is added
			if(count.get(city) == 0) {
				c = 0;
			}
			//add 15 per edge on the other stations
			if(count.get(city) > 0) {
				c = count.get(city)-1;	
			}
			
			Station station = getShortestRoutes().get(city);
			double totalTime = station.getDistance() * 2.5 + 15 * c;
	        travelTimes.put(city, totalTime);
		} 
  
	    return travelTimes;
	}
	
	/**
	 * Method that returns the map containing the cities and 
	 * a list of all the stations neighboring it.
	 * 
	 * @return stations
	 */
	public Map<String, List<Station>> getStations() {
		return stations;	
	}
	
	/**
	 * Method that sets the stations to the new parameter cities.
	 * 
	 * @param cities a map with the city name as key and neighboring cities as values
	 */
	public void setStations(Map<String, List<Station>> cities) {
		this.stations = cities;
	}
	
	/**
	 * Method that gets the shortest routes. 
	 * The key is the city the station is in, the value is the station that gives us the shortest distance.
	 * It calls the findShortestDistance() method to populate it for the first time.
	 * 
	 * @return a map containing the  shortest route for each station from a given starting position. 
	 */
	public Map<String, Station> getShortestRoutes() {

        return this.currShortestDistance;
	}
	
	/**
	 * Method that sets the shortest routes to the new parameter routes.
	 * 
	 * @param shortestRoutes a map containing the city name as key 
	 * and the station that gives us the shortest distance as value
	 */
	public void setShortestRoutes(Map<String, Station> shortestRoutes) {
		this.currShortestDistance = shortestRoutes;
	}
	
	/**
	 * BONUS EXERCISE THIS IS OPTIONAL
	 * Returns the path to the station given. 
	 * The format is as follows: Westside->stationA->.....stationZ->stationName
	 * Each station is connected by an arrow and the trace ends at the station given.
	 * 
	 * @param stationName - Name of the station whose route we want to trace
	 * @return (String) String representation of the path taken to reach stationName.
	 */
	public String traceRoute(String stationName) {
		
	    Stack<String> pathStack = new LinkedStack<>();
	    while (!stationName.equals("Westside")) {

	    	pathStack.push(stationName);
	        if (getShortestRoutes().get(stationName) == null) {
	        	break;
	        }
	        else {
	        	stationName = getShortestRoutes().get(stationName).getCityName(); //moves to the next
	        }
	        
	    }
	    pathStack.push("Westside"); // add starting point at the end

	    //reverses the path using a Stack
	    List<String> pathList = new ArrayList<>();
	    while (!pathStack.isEmpty()) {
	    	
	    	pathList.add(pathStack.pop());
	    }
	    
		//puts it in the format
	    String pathString = "";
	    for (int i = 0; i < pathList.size(); i++) {
	    	
	        pathString += pathList.get(i);
	        
	        if (i < pathList.size() - 1) { 
	            pathString += ("->");
	        }
	        
	    }
	    return pathString;

	}
	
	//METHODS CREATED FOR THE GUI IMPLEMENTATION//
	
	/**
	 * Method that establishes the departure times of each city.
	 * 
	 * @return a map containing the city of departure as key and the time as value
	 */
	public Map<String, String> getDepartureTime(){
		Map<String, String> departureTimes = new HashTableSC<String, String>(1, new SimpleHashFunction<>());
		
		for(String city : getShortestRoutes().getKeys()) {
			if(departureTimes.get(city)==null) {
				if(city.equals("Bugapest")) {
					
					departureTimes.put(city, "9:35am");
				}
				else if(city.equals("Dubay")) {
					departureTimes.put(city, "10:30am");
				}
				else if(city.equals("Berlint")) {
					departureTimes.put(city, "8:25pm");
				}
				else if(city.equals("Mosbull")) {
					departureTimes.put(city, "6:00pm");
				}
				else if(city.equals("Cayro")) {
					departureTimes.put(city, "6:40am");
				}
				else if(city.equals("Bostin")) {
					departureTimes.put(city, "10:25am");
				}
				else if(city.equals("Los Angelos")) {
					departureTimes.put(city, "12:30pm");
				}
				else if(city.equals("Dome")) {
					departureTimes.put(city, "1:30pm");
				}
				else if(city.equals( "Takyo")) {
					departureTimes.put(city, "3:35pm");
				}
				else if(city.equals("Unstabul")) {
					departureTimes.put(city, "4:45pm");
				}
				else if(city.equals("Chicargo")) {
					departureTimes.put(city, "7:25am");
				}
				else if(city.equals("Loondun")) {
					departureTimes.put(city, "2:00pm");
				}
			}
		}
		return departureTimes;
	}
	
	/**
	 * Method that gets the arrival time for each city.
	 * The method calcArrivalTimes is called in order to calculate the time of arrival.
	 * @return a map containing the name of the city and the arrival time.
	 */
	public Map<String, String> getArrivalTime(){
		Map<String, String> arrivalTimes = new HashTableSC<String, String>(1, new SimpleHashFunction<>());
		Map<String, Double> travelTimes = getTravelTimes();
		Map<String, String> departures = getDepartureTime();
		
		for (String city : travelTimes.getKeys()) {
	        String currDeparture = departures.get(city);
	        Double arrivalTime = travelTimes.get(city);
	        
	        if(city.equals("Westside")) {
	        	continue;
	        }
	        else {
	        	arrivalTimes.put(city, calcArrivalTimes(currDeparture, (int)Math.round(arrivalTime)));
	        }
		}

	    return arrivalTimes;
	}
	
	/**
	 * Method that calculates the arrival time for each station. 
	 * It makes sure to add the travel minutes to the current ones.
	 * If the minutes add up to hours, it updates the hours.
	 * It takes into account the change from am to pm.
	 * It keeps the minutes and hours in their range (60s and 24h)
	 * 
	 * @param departureTime time of departure in the format hh:mm am/pm
	 * @param travelMins the minutes it takes to get to the station
	 * @return time in "hours:minutes am/pm" format 
	 */
	public static String calcArrivalTimes(String departureTime, int travelMins) {
	
	    int hh = Integer.parseInt(departureTime.split(":")[0]);
	    int mm = Integer.parseInt(departureTime.split(":")[1].substring(0, 2));
	    String amOrPm = departureTime.substring(departureTime.length() - 2);
	    String format = "";
	    
	    if (hh == 12) { 
	    	hh = 0; 
	    } 
        if (amOrPm.equals("pm")) {
        	hh = hh + 12;
        }  

        mm += travelMins;  // add travel minutes to current minutes
        int addHours = mm / 60; // how many hours the minutes add up to
        hh += addHours; // update hours with new hours stemming from the minutes added
        mm %= 60; // keep minutes within 60s
        hh %= 24; // keep hours within 24hrs

        if (hh >= 12) {
            amOrPm = "pm";
        } 
        else {
            amOrPm = "am";
        }
        
        if (hh > 12) {
            hh = hh - 12; //noon
        }
        else if (hh == 0) {
            hh = 12; //means its 12
        } 
	    return format += hh + ":" + mm + amOrPm;
	 }

}